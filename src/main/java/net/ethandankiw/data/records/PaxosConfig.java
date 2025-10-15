package net.ethandankiw.data.records;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;

public record PaxosConfig(@NotNull UUID uuid, @NotNull String name, int nodeCount) {

}
