package net.ethandankiw.data.records.paxos;

import java.net.Socket;
import java.security.PublicKey;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;

/**
 * Record to represent a server connection
 */
@SuppressWarnings("ClassWithoutLogger")
public record PaxosConnection(@NotNull UUID uuid, @NotNull Socket socket, @NotNull PublicKey publicKey) {

}