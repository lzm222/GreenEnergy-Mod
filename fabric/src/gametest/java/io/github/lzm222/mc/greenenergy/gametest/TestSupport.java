package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.block.entity.SolarArrayControllerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.SolarPanelBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.LightLayer;
import org.jetbrains.annotations.Nullable;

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
            return panel.energyStorage.getAmount();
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

        return blockEntity.saveWithoutMetadata(helper.getLevel().registryAccess()).contains("controller");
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

    public static Storage<FluidVariant> fluidStorage(GameTestHelper helper, BlockPos pos, @Nullable Direction side) {
        Storage<FluidVariant> storage = FluidStorage.SIDED.find(helper.getLevel(), helper.absolutePos(pos), side);
        if (storage == null) {
            helper.fail("expected a fluid storage at " + pos + " for side " + side);
        }
        return storage;
    }

    /** Sums everything stored for one variant; callers usually pass {@code side == null} like Jade does. */
    public static long fluidAmount(GameTestHelper helper, BlockPos pos, @Nullable Direction side, FluidVariant variant) {
        Storage<FluidVariant> storage = fluidStorage(helper, pos, side);
        if (storage == null) {
            return 0L;
        }

        long total = 0L;
        for (StorageView<FluidVariant> view : storage) {
            if (view.getResource().equals(variant)) {
                total += view.getAmount();
            }
        }
        return total;
    }

    public static long insertFluid(GameTestHelper helper, BlockPos pos, @Nullable Direction side, FluidVariant variant, long amount) {
        Storage<FluidVariant> storage = fluidStorage(helper, pos, side);
        if (storage == null) {
            return 0L;
        }

        try (Transaction transaction = Transaction.openOuter()) {
            long inserted = storage.insert(variant, amount, transaction);
            transaction.commit();
            return inserted;
        }
    }

    public static long extractFluid(GameTestHelper helper, BlockPos pos, @Nullable Direction side, FluidVariant variant, long amount) {
        Storage<FluidVariant> storage = fluidStorage(helper, pos, side);
        if (storage == null) {
            return 0L;
        }

        try (Transaction transaction = Transaction.openOuter()) {
            long extracted = storage.extract(variant, amount, transaction);
            transaction.commit();
            return extracted;
        }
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
