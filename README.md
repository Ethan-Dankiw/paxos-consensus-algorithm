# Paxos leader election over sockets

A Java implementation of Paxos in which a group of processes ("council members") elect one of their number as leader. Members talk over TCP, find each other through a name server, and can be given simulated network delay and failure.

## What Paxos solves

Paxos lets a group of processes agree on a single value even when messages are slow or lost and some processes stop. A *proposer* first asks the others to promise to ignore older proposals (prepare/promise), then asks them to accept a value (accept/accepted). Any two majorities share a member, which is what stops two different values from both being chosen.

This implementation follows that two-phase shape but **does not keep all of Paxos's safety guarantees**. See [Known limitations](#known-limitations).

## Architecture

Every member is a proposer, acceptor and learner. The name server takes no part in voting: it exchanges keys with each member, assigns it a listening address, checks that it is alive, and sends everyone the member list.

```mermaid
flowchart LR
    NS["NameServer<br/>localhost:8080"]
    M1["CouncilMember M1<br/>:8000"]
    M2["CouncilMember M2<br/>:8001"]
    M3["CouncilMember M3<br/>:8002"]
    NS <-->|"keys, heartbeat,<br/>member list"| M1
    NS <--> M2
    NS <--> M3
    M1 <-->|Paxos| M2
    M2 <-->|Paxos| M3
    M1 <-->|Paxos| M3
```

| Package (under `net.ethandankiw`) | Contents                                                                             |
|-----------------------------------|--------------------------------------------------------------------------------------|
| `nodes.server`                    | name server: registration, heartbeat, address allocation                             |
| `nodes.client`                    | council member: terminal commands, listener, Paxos (`paxos.phase`, `paxos.handlers`) |
| `nodes.handshake`, `nodes.config` | public key exchange and config file loading                                          |
| `core`                            | messaging, signing and encryption, sockets, JSON parser, network simulator           |
| `data`                            | message types, records, enums, thread pools                                          |

Messages are JSON. Each uses its own TCP connection between members, while each member keeps one long-lived connection to the name server. After the key exchange, Paxos and member-list payload values are RSA encrypted (4096-bit keys), and Paxos and member-list payloads are signed with SHA256withRSA.

## Message flow

**Joining**

1. A member connects to the name server and they exchange public keys. The server assigns the member a UUID.
2. The server gives the member a free `host:port` from `network.config`.
3. On its next heartbeat tick (every 5 seconds) after a change, the server sends the member list to every member.

**Electing** (typing `ELECT=<uuid>` into any member)

| Step | Message                            | From → to                               | Effect                                               |
|------|------------------------------------|-----------------------------------------|------------------------------------------------------|
| 1    | `PAXOS_PREPARE`                    | proposer → other members                | carries proposal number N and the proposed leader    |
| 2    | `PAXOS_PROMISE` or `PAXOS_REJECT`  | acceptor → proposer                     | rejects if N is lower than the highest N it has seen |
| 3    | `PAXOS_ACCEPT`                     | proposer → other members                | sent once a quorum has promised                      |
| 4    | `PAXOS_ACCEPTED` or `PAXOS_REJECT` | acceptor → proposer                     | acceptor records N and the leader                    |
| 5    | `PAXOS_ANNOUNCE`                   | proposer → all members, itself included | each member records the new leader                   |

N is the current time in milliseconds, or the last elected N plus one if that is larger. The quorum is `members / 2 + 1`.

## Failure handling

What the code does:

| Situation                                                             | Behaviour                                                                                            |
|-----------------------------------------------------------------------|------------------------------------------------------------------------------------------------------|
| A member stops responding to heartbeats                               | The server removes it, frees its address and sends a new member list. Members recalculate the quorum |
| A proposal number is older than one already seen                      | The acceptor replies `PAXOS_REJECT`. The proposer logs it and does not retry                         |
| A promise or accepted reply is for an earlier round                   | Ignored                                                                                              |
| A second quorum reply arrives after the phase has advanced            | Phase 2 and the announcement each run once per round                                                 |
| An announcement is older than the known leader                        | Ignored                                                                                              |
| A bad signature, or a signature timestamp more than 1 second from now | The message is dropped                                                                               |
| A connection to another member fails                                  | Logged; that member is skipped                                                                       |
| Fewer members join than there are addresses                           | After 30 seconds with no new connection, the server stops registration **and heartbeats**            |

### Network profiles

`--profile` adds delay or failure inside a member's Paxos processing:

| Profile    | Behaviour                                                                                                        |
|------------|------------------------------------------------------------------------------------------------------------------|
| `reliable` | 10 ms delay                                                                                                      |
| `standard` | 50–249 ms delay                                                                                                  |
| `latent`   | 500–1999 ms delay                                                                                                |
| `failure`  | 5% chance to drop the operation; otherwise a 10% chance of a 500–4999 ms delay. The process itself does not exit |

## Build and run

You need JDK 24 and Maven. Run everything from the repository root, because the config files are read from `src/main/resources`.

```bash
mvn package -Dmaven.test.skip=true dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
```

Tests are skipped here because they do not currently compile (see [Tests](#tests)).

Start the name server:

```bash
java -cp "target/classes:$(cat target/classpath.txt)" net.ethandankiw.nodes.server.NameServer
```

Then start each member in its own terminal, within 30 seconds of the server and of each other:

```bash
java -cp "target/classes:$(cat target/classpath.txt)" net.ethandankiw.nodes.client.CouncilMember M1 --profile reliable
```

Each member logs `has been assigned the UUID: <uuid>`. To propose a leader, type this into any member:

```
ELECT=<that member's uuid>
```

`STOP` ends the member's command listener. Use Ctrl+C to exit the process.

### Configuration

| File (in `src/main/resources`) | Contents                                                                                                   |
|--------------------------------|------------------------------------------------------------------------------------------------------------|
| `server.config`                | name server address (`localhost:8080`)                                                                     |
| `network.config`               | one member address per line, at least two. **The number of lines is the maximum group size** (currently 3) |
| `simplelogger.properties`      | log level                                                                                                  |

To change the log level, set `org.slf4j.simpleLogger.defaultLogLevel` to `trace`, `debug`, `info`, `warn` or `error` in `simplelogger.properties`, then rebuild.

## Tests

```bash
mvn test
```

**Current result (23 December 2026, commit `922048d`, Java 24.0.2): the build fails at test compilation and no tests run.** 23 test files refer to code that has since changed or been removed.

To see how the rest behave, those 23 files were deleted from a throwaway copy and the suite was run once:

| Unique tests run | Passed | Failed or errored |
|------------------|--------|-------------------|
| 205              | 142    | 63                |

11 test suites also reported that they found no tests. The failures are mostly in the socket, stream and `CouncilMember`/`NameServer` tests.

No test covers the Paxos code.

### Continuous integration

`.github/workflows/maven.yml` runs `mvn -B package` with JDK 23. The project targets Java 24 and the tests do not compile, so this workflow cannot pass as written.

### Manual check

Run by hand on 23 December 2026 with a name server and three members:

| Scenario                  | Observed                                                            |
|---------------------------|---------------------------------------------------------------------|
| All `reliable`, elect M2  | Elected; the other two members learned the leader                   |
| Then kill M3 and elect M1 | Quorum stayed at 2 of the 2 survivors and **no leader was elected** |
| M1 `latent` proposes      | **No leader was elected**; M1 dropped promises as "too old"         |

`run_tests.sh` is meant to automate scenarios like these but **does not work yet**:

- it searches for a log line whose wording has changed, so it cannot find member UUIDs
- it cannot send `ELECT`, because its background members have no usable stdin
- it starts nine members, but `network.config` has room for three

## Known limitations

**Paxos safety**

- A proposer does not adopt a value that acceptors have already accepted. It always proposes its own, so a later round can replace an elected leader.
- A promise carries the accepted leader but not the number it was accepted under.
- Proposal numbers are not unique per proposer, and an acceptor accepts a number equal to the one it has promised.
- Acceptor state is held in memory only, so a restarted member forgets its promises.
- The quorum follows the current member list, so it shrinks as members are removed.

**Progress**

- The proposer does not count itself towards the quorum. It needs `members / 2 + 1` replies from the *others*, so a group of three cannot elect a leader with one member down.
- There is no retry or timeout for a round that stalls.
- A `latent` delay (and a slow `failure` one) before a reply is read can push it past the 1-second timestamp window, so the reply is rejected.

**Networking and security**

- A message is read with a single socket read into a 128 KB buffer, with no length framing.
- Only the payload is signed; type, sender, receiver and timestamp are not.
- Public keys are trusted on first contact, and heartbeat replies are not verified.

**Robustness**

- Shared Paxos and server state is mostly unsynchronised.
- The Paxos thread pool is sized from the first member list received and never resized.
- Typing `elect` without `=` stops the command listener.
- A member that rejoins after a crash gets a new UUID. Rejoining has not been tested.
