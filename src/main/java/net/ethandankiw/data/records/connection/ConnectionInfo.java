package net.ethandankiw.data.records.connection;

import org.jetbrains.annotations.NotNull;

/**
 * Store the connection information of a host
 *
 * @param host the host address
 * @param port the port number
 */
@SuppressWarnings("ClassWithoutLogger")
public record ConnectionInfo(@NotNull String host, @NotNull Integer port) {

}
