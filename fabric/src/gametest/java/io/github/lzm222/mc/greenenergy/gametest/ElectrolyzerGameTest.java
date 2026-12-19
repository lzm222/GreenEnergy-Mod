package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.block.ElectrolyzerBlock;
import io.github.lzm222.mc.greenenergy.block.entity.ElectrolyzerBlockEntity;
import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import team.reborn.energy.api.EnergyStorage;

/**
 * The electrolyzer turns one bucket of water plus its full energy buffer into
 * one bucket of hydrogen, and idles without water or energy.
 */
public final class ElectrolyzerGameTest {
    private static final FluidVariant WATER = FluidVariant.of(Fluids.WATER);

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "f_electrolyzer", timeoutTicks = 600)
    public void electrolyzerConvertsWaterAndEnergyToHydrogen(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos electrolyzerPos = new BlockPos(2, 2, 2);
        helper.setBlock(electrolyzerPos, ModBlocks.ELECTROLYZER);

        if (!(helper.getBlockEntity(electrolyzerPos) instanceof ElectrolyzerBlockEntity electrolyzer)) {
            helper.fail("electrolyzer block entity was not created");
            return;
        }

        BlockPos absPos = helper.absolutePos(electrolyzerPos);
        helper.assertTrue(
                FluidStorage.SIDED.find(level, absPos, null) != null,
                "electrolyzer must expose its fluid storage to a null side (Jade)"
        );
        helper.assertTrue(
                EnergyStorage.SIDED.find(level, absPos, null) != null,
                "electrolyzer must expose its energy storage to a null side (Jade)"
        );

        long waterInserted = TestSupport.insertFluid(helper, electrolyzerPos, null, WATER, FluidConstants.BUCKET);
        helper.assertTrue(
                waterInserted == FluidConstants.BUCKET,
                "electrolyzer should accept one bucket of water, got " + waterInserted
        );
        helper.assertTrue(
                TestSupport.insertFluid(helper, electrolyzerPos, null, FluidVariant.of(ModFluids.hydrogen()), FluidConstants.BUCKET) == 0L,
                "electrolyzer must not accept hydrogen input"
        );
        helper.assertTrue(
                TestSupport.extractFluid(helper, electrolyzerPos, null, WATER, FluidConstants.BUCKET) == 0L,
                "water input must not be extractable"
        );

        try (Transaction transaction = Transaction.openOuter()) {
            EnergyStorage energy = EnergyStorage.SIDED.find(level, absPos, null);
            long inserted = energy.insert(ElectrolyzerBlockEntity.ENERGY_CAPACITY, transaction);
            transaction.commit();
            helper.assertTrue(
                    inserted == ElectrolyzerBlockEntity.ENERGY_CAPACITY,
                    "expected to insert " + ElectrolyzerBlockEntity.ENERGY_CAPACITY + " E, got " + inserted
            );
        }

        BlockState state = level.getBlockState(absPos);
        int signal = ((ElectrolyzerBlock) state.getBlock()).getAnalogOutputSignal(state, level, absPos);
        helper.assertTrue(signal == 15, "full electrolyzer buffer should output comparator signal 15, got " + signal);

        helper.runAfterDelay(120, () -> {
            long waterLeft = TestSupport.fluidAmount(helper, electrolyzerPos, null, WATER);
            long hydrogen = TestSupport.fluidAmount(helper, electrolyzerPos, null, FluidVariant.of(ModFluids.hydrogen()));

            helper.assertTrue(waterLeft == 0L, "water should be fully consumed, left " + waterLeft);
            helper.assertTrue(
                    hydrogen == FluidConstants.BUCKET,
                    "expected one bucket of hydrogen, got " + hydrogen
            );
            helper.assertTrue(
                    electrolyzer.energyStorage.getAmount() == 0L,
                    "energy should be fully consumed, left " + electrolyzer.energyStorage.getAmount()
            );

            long extracted = TestSupport.extractFluid(
                    helper,
                    electrolyzerPos,
                    null,
                    FluidVariant.of(ModFluids.hydrogen()),
                    FluidConstants.BUCKET
            );
            helper.assertTrue(
                    extracted == FluidConstants.BUCKET,
                    "expected to extract one bucket of hydrogen, got " + extracted
            );

            electrolyzer.energyStorage.setAmountRaw(1_000L);
            helper.runAfterDelay(10, () -> {
                helper.assertTrue(
                        TestSupport.fluidAmount(helper, electrolyzerPos, null, FluidVariant.of(ModFluids.hydrogen())) == 0L,
                        "without water no hydrogen should be produced"
                );
                helper.assertTrue(
                        electrolyzer.energyStorage.getAmount() == 1_000L,
                        "energy must not be consumed without water, left " + electrolyzer.energyStorage.getAmount()
                );
                helper.succeed();
            });
        });
    }

    public ElectrolyzerGameTest() {
    }
}
