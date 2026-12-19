package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.EnergySignal;
import io.github.lzm222.mc.greenenergy.block.SolarArrayControllerBlock;
import io.github.lzm222.mc.greenenergy.block.SolarPanelBlock;
import io.github.lzm222.mc.greenenergy.block.entity.SolarArrayControllerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.SolarPanelBlockEntity;
import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Energy buffers expose their fill level as a vanilla comparator signal so that
 * redstone can react to stored energy without any optional display mod.
 */
public final class EnergyComparatorGameTest {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "d_readout", timeoutTicks = 600)
    public void comparatorSignalFollowsStoredEnergy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.setDayTime(1_000L);
        level.setWeatherParameters(100_000, 100_000, false, false);

        BlockPos panelPos = new BlockPos(2, 3, 2);
        BlockPos controllerPos = new BlockPos(6, 1, 6);

        helper.setBlock(panelPos, ModBlocks.SOLAR_PANEL);
        helper.setBlock(controllerPos, ModBlocks.SOLAR_ARRAY_CONTROLLER);

        if (!(helper.getBlockEntity(panelPos) instanceof SolarPanelBlockEntity panel)) {
            helper.fail("solar panel block entity was not created");
            return;
        }

        BlockPos absPanelPos = helper.absolutePos(panelPos);
        BlockPos absControllerPos = helper.absolutePos(controllerPos);

        BlockState panelState = level.getBlockState(absPanelPos);
        helper.assertTrue(
                ((SolarPanelBlock) panelState.getBlock()).hasAnalogOutputSignal(panelState),
                "solar panel must report that it has an analog output signal"
        );

        assertPanelSignal(helper, level, absPanelPos, 0L, 0);
        assertPanelSignal(helper, level, absPanelPos, 1L, 1);
        assertPanelSignal(helper, level, absPanelPos, 5_000L, 8);
        assertPanelSignal(helper, level, absPanelPos, 9_999L, 14);
        assertPanelSignal(helper, level, absPanelPos, SolarPanelBlockEntity.CAPACITY, 15);
        assertPanelSignal(helper, level, absPanelPos, 0L, 0);

        // A controller without any managed panels has no capacity and must stay quiet.
        BlockState controllerState = level.getBlockState(absControllerPos);
        helper.assertTrue(
                ((SolarArrayControllerBlock) controllerState.getBlock()).hasAnalogOutputSignal(controllerState),
                "solar array controller must report that it has an analog output signal"
        );
        int emptySignal = ((SolarArrayControllerBlock) controllerState.getBlock()).getAnalogOutputSignal(controllerState, level, absControllerPos);
        helper.assertTrue(emptySignal == 0, "empty array controller should output 0, got " + emptySignal);

        helper.setBlock(new BlockPos(5, 1, 6), ModBlocks.SOLAR_PANEL);
        helper.setBlock(new BlockPos(7, 1, 6), ModBlocks.SOLAR_PANEL);

        TestSupport.waitUntil(helper, () -> TestSupport.controllerEnergy(helper, controllerPos) > 0, 200, () -> {
            if (!(helper.getBlockEntity(controllerPos) instanceof SolarArrayControllerBlockEntity controller)) {
                helper.fail("solar array controller block entity was not created");
                return;
            }

            long stored = controller.getEnergyStorage().getAmount();
            long capacity = controller.getEnergyStorage().getCapacity();
            int expected = EnergySignal.comparatorSignal(stored, capacity);
            int actual = ((SolarArrayControllerBlock) controllerState.getBlock()).getAnalogOutputSignal(controllerState, level, absControllerPos);

            helper.assertTrue(capacity > 0, "array controller should have capacity once panels joined");
            helper.assertTrue(expected > 0, "array controller with stored energy should output a signal");
            helper.assertTrue(
                    actual == expected,
                    "array controller signal: expected " + expected + " for " + stored + "/" + capacity + " E, got " + actual
            );
            helper.succeed();
        });
    }

    private static void assertPanelSignal(GameTestHelper helper, ServerLevel level, BlockPos absPos, long stored, int expected) {
        if (!(level.getBlockEntity(absPos) instanceof SolarPanelBlockEntity panel)) {
            helper.fail("expected a solar panel at " + absPos);
            return;
        }

        panel.energyStorage.setAmountRaw(stored);
        BlockState state = level.getBlockState(absPos);
        int actual = ((SolarPanelBlock) state.getBlock()).getAnalogOutputSignal(state, level, absPos);

        helper.assertTrue(
                actual == expected,
                "panel signal at " + stored + " E: expected " + expected + ", got " + actual
        );
    }

    public EnergyComparatorGameTest() {
    }
}
