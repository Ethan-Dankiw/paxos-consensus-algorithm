package net.ethandankiw.nodes.client.algorithm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PaxosAlgorithm {

	public static final Logger logger = LoggerFactory.getLogger(PaxosAlgorithm.class);

	// Store the number of nodes present in the network
	private final int nodeCount;

	/**
	 * Public constructor that takes in the number of nodes in the PAXOS network
	 *
	 * @param nodeCount the number of nodes in the network
	 */
	public PaxosAlgorithm(int nodeCount) {
		this.nodeCount = nodeCount;
	}
}
