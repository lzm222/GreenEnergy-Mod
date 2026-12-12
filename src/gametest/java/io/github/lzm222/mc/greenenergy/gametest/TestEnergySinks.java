package io.github.lzm222.mc.greenenergy.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.base.SimpleEnergyStorage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Test-only energy sink. Every chest placed in a game test also exposes an
 * {@link EnergyStorage}, which lets tests observe pushed energy without adding a
 * real block to the mod.
 */
public final class TestEnergySinks {
    private static final long CAPACITY = 1_000_000L;
    private static final Map<BlockPos, SimpleEnergyStorage> SINKS = new ConcurrentHashMap<>();
    private static boolean registered;

    public static void register() {
        if (registered) {
            return;
        }

        registered = true;
        EnergyStorage.SIDED.registerForBlocks(
                (level, pos, state, blockEntity, direction) -> sinkAt(pos),
                Blocks.CHEST
        );
    }

    public static SimpleEnergyStorage sinkAt(BlockPos pos) {
        return SINKS.computeIfAbsent(pos.immutable(), key -> new SimpleEnergyStorage(CAPACITY, CAPACITY, 0L));
    }

    private TestEnergySinks() {
    }
}
