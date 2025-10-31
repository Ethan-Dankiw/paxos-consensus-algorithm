package net.ethandankiw.data.records.paxos;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("ClassWithoutLogger")
public record PaxosLeader(@Nullable UUID leaderUuid, @NotNull AtomicLong proposalNumber) {

}