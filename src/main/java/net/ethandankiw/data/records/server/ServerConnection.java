package net.ethandankiw.data.records.server;

import java.net.Socket;
import java.security.PublicKey;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;

/**
 * Record to represent a server connection
 */
@SuppressWarnings("ClassWithoutLogger")
public record ServerConnection(@NotNull UUID uuid, @NotNull String displayName, @NotNull Socket serverConnection,
							   @NotNull PublicKey publicKey) {

}