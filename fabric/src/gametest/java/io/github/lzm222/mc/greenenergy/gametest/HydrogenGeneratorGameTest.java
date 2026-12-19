package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.block.entity.ElectrolyzerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.HydrogenGeneratorBlockEntity;
import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.base.SimpleEnergyStorage;

/**
 * The hydrogen generator burns one bucket of hydrogen into 3000 E and pushes it
 * to an adjacent sink, which is less than the 4000 E the electrolyzer spent.
 */
public final class HydrogenGeneratorGameTest {
    private static final FluidVariant WATER = FluidVariant.of(Fluids.WATER);

    static {
        TestEnergySinks.register();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "g_generator", timeoutTicks = 600)
    public void generatorBurnsHydrogenAndPushesEnergy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos generatorPos = new BlockPos(2, 2, 2);
        BlockPos chestPos = new BlockPos(3, 2, 2);
        helper.setBlock(generatorPos, ModBlocks.HYDROGEN_GENERATOR);
        helper.setBlock(chestPos, Blocks.CHEST);

        if (!(helper.getBlockEntity(generatorPos) instanceof HydrogenGeneratorBlockEntity generator)) {
            helper.fail("hydrogen generator block entity was not created");
            return;
        }

        BlockPos absPos = helper.absolutePos(generatorPos);
        helper.assertTrue(
                FluidStorage.SIDED.find(level, absPos, null) != null,
                "hydrogen generator must expose its fluid storage to a null side (Jade)"
        );
        helper.assertTrue(
                EnergyStorage.SIDED.find(level, absPos, null) != null,
                "hydrogen generator must expose its energy storage to a null side (Jade)"
        );
        helper.assertTrue(
                HydrogenGeneratorBlockEntity.GENERATION_PER_BUCKET < ElectrolyzerBlockEntity.ENERGY_PER_BUCKET,
                "hydrogen loop must be lossy"
        );
        helper.assertTrue(
                TestSupport.insertFluid(helper, generatorPos, null, WATER, FluidConstants.BUCKET) == 0L,
                "hydrogen generator must reject water"
        );

        SimpleEnergyStorage sink = TestEnergySinks.sinkAt(helper.absolutePos(chestPos));

        helper.runAfterDelay(10, () -> {
            helper.assertTrue(
                    sink.amount == 0L,
                    "generator without hydrogen should not produce energy, sink got " + sink.amount
            );

            long inserted = TestSupport.insertFluid(
                    helper,
                    generatorPos,
                    null,
                    FluidVariant.of(ModFluids.hydrogen()),
                    FluidConstants.BUCKET
            );
            helper.assertTrue(
                    inserted == FluidConstants.BUCKET,
                    "generator should accept one bucket of hydrogen, got " + inserted
            );

            helper.runAfterDelay(120, () -> {
                long generated = HydrogenGeneratorBlockEntity.GENERATION_PER_BUCKET;
                helper.assertTrue(
                        sink.amount <= generated,
                        "generator pushed more than " + generated + " E: " + sink.amount
                );
                helper.assertTrue(
                        sink.amount >= 2_900L,
                        "expected about " + generated + " E pushed to the sink, got " + sink.amount
                );
                helper.assertTrue(
                        TestSupport.fluidAmount(helper, generatorPos, null, FluidVariant.of(ModFluids.hydrogen())) == 0L,
                        "hydrogen should be fully consumed"
                );
                helper.assertTrue(
                        generator.energyStorage.getAmount() <= HydrogenGeneratorBlockEntity.MAX_EXTRACT,
                        "generator buffer should have drained, holds " + generator.energyStorage.getAmount()
                );
                helper.succeed();
            });
        });
    }

    public HydrogenGeneratorGameTest() {
    }
}
