package net.ethandankiw.data.records.client;

import java.net.Socket;
import java.security.PublicKey;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;

/**
 * Record to represent a client connection
 */
@SuppressWarnings("ClassWithoutLogger")
public record ClientConnection(@NotNull UUID uuid, @NotNull String name, @NotNull Socket socket,
							   @NotNull PublicKey publicKey) {

}