#!/bin/bash
# run_tests.sh - Testing harness for Paxos consensus under various network conditions.

# --- Configuration ---
SERVER_CLASS="net.ethandankiw.nodes.server.NameServer"
CLIENT_CLASS="net.ethandankiw.nodes.client.CouncilMember"
# NOTE: Adjust CLASSPATH to match your compilation environment's target directory and required JARs.
# Assuming standard Maven structure and necessary dependencies in ~/.m2
CLASSPATH="./target/classes:$(find ~/.m2/repository -name "*.jar" | tr '\n' ':')"
LOG_DIR="test_logs"

# --- Global State ---
SERVER_PID=0
CLIENT_PIDS=()
CURRENT_SCENARIO=""

# --- Utility Functions: Process Management ---

# Function to launch the NameServer
start_server() {
    echo -e "\n--- Starting NameServer ---"

    mkdir -p "$LOG_DIR/$CURRENT_SCENARIO"

    java -cp "$CLASSPATH" "$SERVER_CLASS" > "$LOG_DIR/$CURRENT_SCENARIO/server.log" 2>&1 &
    SERVER_PID=$!
    echo "Server PID: $SERVER_PID"
    sleep 2 # Give server time to initialize
}

# Function to launch clients and capture their PIDs
launch_clients() {
    local member_profiles=("$@")

    CLIENT_PIDS=()
    local CURRENT_SCENARIO_DIR="$LOG_DIR/$CURRENT_SCENARIO"

    mkdir -p "$CURRENT_SCENARIO_DIR"
    echo -e "\n--- Launching ${#member_profiles[@]} Clients for Scenario $CURRENT_SCENARIO ---"

    for i in "${!member_profiles[@]}"; do
        MEMBER_ID=$((i + 1))
        NAME="M$MEMBER_ID"
        PROFILE="${member_profiles[$i]}"
        LOG_FILE="$CURRENT_SCENARIO_DIR/$NAME.log"

        java -Dfile.encoding=UTF-8 -cp "$CLASSPATH" "$CLIENT_CLASS" "$NAME" --profile "$PROFILE" > "$LOG_FILE" 2>&1 &

        CLIENT_PIDS+=($!)
        echo "Launched $NAME ($PROFILE) with PID: ${CLIENT_PIDS[-1]} logging to $LOG_FILE"
    done

    echo "Waiting for all clients to register and sync network config (approx 15 seconds)..."
    sleep 15
}

# Function to extract the assigned UUID of a client from its log file
get_client_uuid() {
    local MEMBER_ID="$1"
    local LOG_FILE="$LOG_DIR/$CURRENT_SCENARIO/M$MEMBER_ID.log"

    MEMBER_UUID=$(grep "Client has been assigned the UUID:" "$LOG_FILE" 2>/dev/null | tail -n 1 | sed -E 's/.*UUID: ([0-9a-fA-F-]{36}).*/\1/')

    if [[ -z "$MEMBER_UUID" ]]; then
        echo "ERROR: Failed to extract UUID for M$MEMBER_ID in $CURRENT_SCENARIO. Check $LOG_FILE" >&2
    fi
    echo "$MEMBER_UUID"
}

# Function to send the ELECT command to a running client process
send_elect_command() {
    local MEMBER_NAME="$1"
    local TARGET_UUID="$2"

    local CLIENT_PID=0
    for i in "${!CLIENT_PIDS[@]}"; do
        if [[ "M$((i + 1))" == "$MEMBER_NAME" ]]; then
            CLIENT_PID="${CLIENT_PIDS[$i]}"
            break
        fi
    done

    if [[ "$CLIENT_PID" == "0" ]]; then
        echo "ERROR: $MEMBER_NAME is not running or PID not found." >&2
        return
    fi

    COMMAND="ELECT=$TARGET_UUID"
    echo "--- Sending $COMMAND to $MEMBER_NAME (PID: $CLIENT_PID) ---"

    kill -s SIGINT "$CLIENT_PID" 2>/dev/null
    echo "$COMMAND" > "/proc/$CLIENT_PID/fd/0" 2>/dev/null

    sleep 1
}

# Function to kill all background processes
cleanup() {
    echo -e "\n--- Cleaning up background processes for $CURRENT_SCENARIO ---"

    if [[ "$SERVER_PID" -ne 0 ]]; then
        kill -s SIGINT "$SERVER_PID" 2>/dev/null
    fi

    for PID in "${CLIENT_PIDS[@]}"; do
        if [[ "$PID" -ne 0 ]]; then
             kill -s SIGINT "$PID" 2>/dev/null
        fi
    done

    sleep 5

    if [[ "$SERVER_PID" -ne 0 ]]; then
        kill -9 "$SERVER_PID" 2>/dev/null
    fi

    for PID in "${CLIENT_PIDS[@]}"; do
        if [[ "$PID" -ne 0 ]]; then
             kill -9 "$PID" 2>/dev/null
        fi
    done

    CLIENT_PIDS=()
    SERVER_PID=0
    echo "Cleanup complete for $CURRENT_SCENARIO."
}

# Initial cleanup and log directory setup
cleanup
rm -rf "$LOG_DIR"
mkdir -p "$LOG_DIR"
echo "Log output will be written to: $LOG_DIR/"


# --- Scenario 1: The Ideal Network (Reliable) ---
run_scenario_1() {
    CURRENT_SCENARIO="test1"
    echo -e "\n\n======================================================="
    echo "               SCENARIO 1: IDEAL NETWORK               "
    echo "======================================================="

    PROFILES=(RELIABLE RELIABLE RELIABLE RELIABLE RELIABLE RELIABLE RELIABLE RELIABLE RELIABLE)

    start_server
    launch_clients "${PROFILES[@]}"

    M5_UUID=$(get_client_uuid 5)

    if [[ -z "$M5_UUID" ]]; then cleanup; return; fi

    send_elect_command "M4" "$M5_UUID"

    echo "Waiting 5 seconds for consensus..."
    sleep 5

    echo "--- Scenario 1 Results: Consensus should be reached quickly (Target: M5) ---"

    # FIX: Use find to iterate over the files to avoid the wildcard expansion error
    find "$LOG_DIR/$CURRENT_SCENARIO" -name 'M*.log' -exec grep "New Consensus Leader elected: $M5_UUID" {} \; | sort -u

    cleanup
}


# --- Scenario 2: Concurrent Proposals ---
run_scenario_2() {
    CURRENT_SCENARIO="test2"
    echo -e "\n\n======================================================="
    echo "             SCENARIO 2: CONCURRENT PROPOSALS          "
    echo "======================================================="

    PROFILES=(RELIABLE RELIABLE RELIABLE RELIABLE RELIABLE RELIABLE RELIABLE RELIABLE RELIABLE)

    start_server
    launch_clients "${PROFILES[@]}"

    M1_UUID=$(get_client_uuid 1)
    M8_UUID=$(get_client_uuid 8)

    if [[ -z "$M1_UUID" || -z "$M8_UUID" ]]; then cleanup; return; fi

    send_elect_command "M1" "$M1_UUID" &
    sleep 0.1
    send_elect_command "M8" "$M8_UUID" &

    echo "Waiting 10 seconds for conflict resolution and consensus..."
    sleep 10

    echo "--- Scenario 2 Results: Consensus should be on a single winner (M1 or M8) ---"

    # FIX: Use find to iterate over the files
    find "$LOG_DIR/$CURRENT_SCENARIO" -name 'M*.log' -exec grep "New Consensus Leader elected:" {} \; | sort | uniq -c

    cleanup
}


# --- Scenario 3a: Standard Member Proposal (M4) ---
run_scenario_3a() {
    CURRENT_SCENARIO="test3a"
    echo -e "\n\n======================================================="
    echo "             SCENARIO 3a: STANDARD PROPOSAL            "
    echo "======================================================="

    PROFILES=(RELIABLE LATENT FAILURE STANDARD STANDARD STANDARD STANDARD STANDARD STANDARD)

    start_server
    launch_clients "${PROFILES[@]}"

    M4_UUID=$(get_client_uuid 4)

    if [[ -z "$M4_UUID" ]]; then cleanup; return; fi

    echo -e "\n--- Test 3a: M4 (Standard) proposes M4 ---"
    send_elect_command "M4" "$M4_UUID"
    echo "Waiting 15 seconds for consensus (includes latent/standard delays)..."
    sleep 15
    echo "--- Test 3a Results (Target: M4) ---"
    # FIX: Use find to iterate over the files
    find "$LOG_DIR/$CURRENT_SCENARIO" -name 'M*.log' -exec grep "New Consensus Leader elected: $M4_UUID" {} \; | sort -u

    cleanup
}

# --- Scenario 3b: Latent Member Proposal (M2) ---
run_scenario_3b() {
    CURRENT_SCENARIO="test3b"
    echo -e "\n\n======================================================="
    echo "              SCENARIO 3b: LATENT PROPOSAL             "
    echo "======================================================="

    PROFILES=(RELIABLE LATENT FAILURE STANDARD STANDARD STANDARD STANDARD STANDARD STANDARD)

    start_server
    launch_clients "${PROFILES[@]}"

    M2_UUID=$(get_client_uuid 2)

    if [[ -z "$M2_UUID" ]]; then cleanup; return; fi

    echo -e "\n--- Test 3b: M2 (Latent) proposes M2 ---"
    send_elect_command "M2" "$M2_UUID"
    echo "Waiting 20 seconds for consensus (high latency)..."
    sleep 20
    echo "--- Test 3b Results (Target: M2) ---"
    # FIX: Use find to iterate over the files
    find "$LOG_DIR/$CURRENT_SCENARIO" -name 'M*.log' -exec grep "New Consensus Leader elected: $M2_UUID" {} \; | sort -u

    cleanup
}

# --- Scenario 3c: Failing Member Crash and Recovery ---
run_scenario_3c() {
    CURRENT_SCENARIO="test3c"
    echo -e "\n\n======================================================="
    echo "             SCENARIO 3c: CRASH AND RECOVERY           "
    echo "======================================================="

    PROFILES=(RELIABLE LATENT FAILURE STANDARD STANDARD STANDARD STANDARD STANDARD STANDARD)

    start_server
    launch_clients "${PROFILES[@]}"

    M3_UUID=$(get_client_uuid 3)
    M5_UUID=$(get_client_uuid 5)

    if [[ -z "$M3_UUID" || -z "$M5_UUID" ]]; then cleanup; return; fi

    echo -e "\n--- Test 3c: M3 (Failure) Proposes and CRASHES ---"

    M3_PID="${CLIENT_PIDS[2]}" # M3 is index 2
    send_elect_command "M3" "$M3_UUID"

    echo "Waiting 5 seconds for M3 to send initial messages before crash..."
    sleep 5

    if kill -9 "$M3_PID" 2>/dev/null; then
        echo "M3 (PID $M3_PID) forcefully terminated (simulated crash)."
    fi
    CLIENT_PIDS[2]=0

    echo "Waiting 10 seconds for Heartbeat/Registration to detect M3 crash."
    sleep 10
    echo "M5 (Standard) initiates new proposal M5 to drive election forward."
    send_elect_command "M5" "$M5_UUID"

    echo "Waiting 20 seconds for consensus (system must not stall)..."
    sleep 20

    echo "--- Test 3c Results: Consensus must be reached (Target: M5) ---"
    # FIX: Use find to iterate over the files
    find "$LOG_DIR/$CURRENT_SCENARIO" -name 'M*.log' -exec grep "New Consensus Leader elected: $M5_UUID" {} \; | tail -n 1

    cleanup
}


# --- Main Execution Block ---
run_scenario_1
#run_scenario_2
#run_scenario_3a
#run_scenario_3b
#run_scenario_3c

echo -e "\n\nAll scenarios complete. Review logs in $LOG_DIR/ for detailed evidence."