package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.block.entity.SolarPanelBlockEntity;
import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import team.reborn.energy.api.base.SimpleEnergyStorage;

/**
 * Exposing an {@code EnergyStorage} through {@code EnergyStorage.SIDED} does not
 * push energy by itself. A generator must actively move energy with
 * {@code EnergyStorage.SIDED.find(...)} and {@code EnergyStorageUtil.move(...)}.
 */
public final class SolarEnergyTransferGameTest {
    static {
        TestEnergySinks.register();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "a_transfer", timeoutTicks = 400)
    public void panelPushesStoredEnergyIntoNeighbour(GameTestHelper helper) {
        BlockPos panelPos = new BlockPos(2, 3, 2);
        BlockPos chestPos = new BlockPos(3, 3, 2);

        helper.setBlock(panelPos, ModBlocks.SOLAR_PANEL);
        helper.setBlock(chestPos, Blocks.CHEST);

        if (!(helper.getBlockEntity(panelPos) instanceof SolarPanelBlockEntity panel)) {
            helper.fail("solar panel block entity was not created");
            return;
        }

        panel.energyStorage.setAmountRaw(1_000L);

        SimpleEnergyStorage sink = TestEnergySinks.sinkAt(helper.absolutePos(chestPos));

        helper.runAfterDelay(40, () -> {
            helper.assertTrue(sink.amount >= 800L, "expected at least 800 E pushed into the sink, got " + sink.amount);
            helper.assertTrue(
                    panel.energyStorage.getAmount() <= 400L,
                    "panel should have drained, still holds " + panel.energyStorage.getAmount() + " E"
            );
            helper.succeed();
        });
    }

    public SolarEnergyTransferGameTest() {
    }
}
