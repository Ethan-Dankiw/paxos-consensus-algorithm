package net.ethandankiw.data.enums;

/**
 * Represents simulated network behavior profiles for client–server interaction.
 *
 * <p>{@link #RELIABLE}: Respond to messages almost instantly</p>
 * <p>{@link #LATENT}: Experience significant, variable network delays. They may receive and respond to messages very late</p>
 * <p>{@link #FAILURE}: May crash or become permanently unresponsive at any point</p>
 * <p>{@link #STANDARD}: Experience moderate, variable network delays</p>
 */
public enum NetworkProfile {
	RELIABLE,
	LATENT,
	FAILURE,
	STANDARD
}