package net.ethandankiw.data.records;

import java.net.Socket;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;

/**
 * Record to represent a server connection
 */
@SuppressWarnings("ClassWithoutLogger")
public record ServerConnection(@NotNull UUID uuid, @NotNull String displayName, @NotNull String publicKey) {

}
