package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.block.entity.SolarArrayControllerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.SolarPanelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.LightLayer;

import java.util.function.BooleanSupplier;

/**
 * Shared helpers for the Green Energy game tests.
 */
public final class TestSupport {
    /** Number of ticks used for generation and transfer measurements. */
    public static final int MEASURE_TICKS = 20;

    public static void waitUntil(GameTestHelper helper, BooleanSupplier condition, int timeoutTicks, Runnable action) {
        waitUntil(helper, condition, 0, timeoutTicks, action);
    }

    private static void waitUntil(GameTestHelper helper, BooleanSupplier condition, int elapsed, int timeoutTicks, Runnable action) {
        if (condition.getAsBoolean()) {
            action.run();
            return;
        }

        if (elapsed >= timeoutTicks) {
            helper.fail("condition not met within " + timeoutTicks + " ticks");
            return;
        }

        helper.runAfterDelay(1, () -> waitUntil(helper, condition, elapsed + 1, timeoutTicks, action));
    }

    public static int skyLightAbove(GameTestHelper helper, BlockPos pos) {
        return helper.getLevel().getBrightness(LightLayer.SKY, helper.absolutePos(pos.above()));
    }

    public static long panelEnergy(GameTestHelper helper, BlockPos pos) {
        if (helper.getBlockEntity(pos) instanceof SolarPanelBlockEntity panel) {
            return panel.energyStorage.amount;
        }

        helper.fail("expected a solar panel at " + pos);
        return 0L;
    }

    public static boolean hasController(GameTestHelper helper, BlockPos pos) {
        var blockEntity = helper.getBlockEntity(pos);
        if (blockEntity == null) {
            helper.fail("expected a block entity at " + pos);
            return false;
        }

        return blockEntity.saveWithoutMetadata().contains("controller");
    }

    public static long controllerEnergy(GameTestHelper helper, BlockPos pos) {
        if (helper.getBlockEntity(pos) instanceof SolarArrayControllerBlockEntity controller) {
            return controller.getEnergyStorage().getAmount();
        }

        helper.fail("expected a solar array controller at " + pos);
        return 0L;
    }

    public static void measurePanelGeneration(GameTestHelper helper, BlockPos pos, long minDelta, long maxDelta, String label, Runnable next) {
        long before = panelEnergy(helper, pos);
        helper.runAfterDelay(MEASURE_TICKS, () -> {
            long delta = panelEnergy(helper, pos) - before;
            helper.assertTrue(
                    delta >= minDelta && delta <= maxDelta,
                    label + ": expected " + minDelta + ".." + maxDelta + " E over "
                            + MEASURE_TICKS + " ticks, got " + delta
            );
            next.run();
        });
    }

    public static void measureControllerGeneration(GameTestHelper helper, BlockPos pos, long minDelta, long maxDelta, String label, Runnable next) {
        long before = controllerEnergy(helper, pos);
        helper.runAfterDelay(MEASURE_TICKS, () -> {
            long delta = controllerEnergy(helper, pos) - before;
            helper.assertTrue(
                    delta >= minDelta && delta <= maxDelta,
                    label + ": expected " + minDelta + ".." + maxDelta + " E over "
                            + MEASURE_TICKS + " ticks, got " + delta
            );
            next.run();
        });
    }

    private TestSupport() {
    }
}
