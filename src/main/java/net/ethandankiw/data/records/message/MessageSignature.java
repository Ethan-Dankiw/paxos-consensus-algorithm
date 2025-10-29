package net.ethandankiw.data.records.message;

import org.jetbrains.annotations.NotNull;

/**
 * Store the message payload signature and the unix timestamp it was signed
 *
 * @param signature the signed message payload signature
 * @param timestamp the unix timestamp the payload was signed
 */
@SuppressWarnings("ClassWithoutLogger")
public record MessageSignature(@NotNull String signature, @NotNull Long timestamp) {

}