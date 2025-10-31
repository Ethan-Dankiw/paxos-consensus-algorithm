package net.ethandankiw.nodes.client.paxos.phase;

import java.net.Socket;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.data.messages.paxos.PaxosAnnounceMessage;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.paxos.PaxosLeader;
import net.ethandankiw.data.records.paxos.PaxosNetworkConfig;
import net.ethandankiw.data.threads.ThreadPool;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.PaxosAlgorithm;

public class PaxosLearnPhase {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosLearnPhase.class);


	/**
	 * Private constructor
	 */
	private PaxosLearnPhase() {
	}


	/**
	 * Sends a final announcement message to all other nodes. (Learner logic)
	 */
	public static void announceLeader(@NotNull PaxosLeader electedLeader) {
		// Get the config and thread pool
		PaxosNetworkConfig config = PaxosAlgorithm.getConfig();
		ThreadPool pool = PaxosAlgorithm.getThreadPool();

		// Get all nodes in the network (including self)
		if (config == null || pool == null)
			return;

		UUID localUuid = CouncilMember.configManager.getNetworkUuid();
		if (localUuid == null)
			return;

		List<ClientNetworkConfig> allNodes = config.configs();

		// Send announcement to all nodes (Learners)
		for (ClientNetworkConfig nodeConfig : allNodes) {
			// Create announcement message
			PaxosAnnounceMessage announce = new PaxosAnnounceMessage(localUuid, nodeConfig.uuid());

			// Get the proposal number and leader UUID for the elected leader
			UUID electedUuid = electedLeader.leaderUuid();
			long electedNumber = electedLeader.proposalNumber().get();

			// If the elected leader has no UUID
			if (electedUuid == null) {
				logger.error("Elected leader does not have a UUID");
				return;
			}

			announce.setProposedLeader(electedUuid);
			announce.setProposalNumber(electedNumber);

			// Send the message asynchronously via the thread pool
			pool.execute(() -> {
				// We don't expect a synchronous response for an announcement message.
				Socket client = ClientSocketUtils.createSocket(nodeConfig.host(), nodeConfig.port());
				if (client != null) {
					// Use the node's public key for encryption
					MessageSecurity.encryptPayload(announce, nodeConfig.publicKey());
					MessageHandler.sendMessage(announce, client);
					ClientSocketUtils.closeConnection(client);
					logger.info("Announced elected leader {} (N={}) to {}", electedLeader.leaderUuid(), electedLeader.proposalNumber()
																													 .get(), nodeConfig.uuid());
				}
			});
		}
	}
}
