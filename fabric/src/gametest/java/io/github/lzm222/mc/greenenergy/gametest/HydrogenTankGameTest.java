package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.block.entity.HydrogenTankBlockEntity;
import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluids;

/**
 * The hydrogen tank accepts only hydrogen, can be queried from a null side
 * (Jade), and persists its contents through NBT.
 */
public final class HydrogenTankGameTest {
    private static final FluidVariant WATER = FluidVariant.of(Fluids.WATER);

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "e_tank", timeoutTicks = 200)
    public void tankStoresOnlyHydrogenAndPersists(GameTestHelper helper) {
        BlockPos tankPos = new BlockPos(2, 2, 2);
        helper.setBlock(tankPos, ModBlocks.HYDROGEN_TANK);

        if (!(helper.getBlockEntity(tankPos) instanceof HydrogenTankBlockEntity tank)) {
            helper.fail("hydrogen tank block entity was not created");
            return;
        }

        // A null side is what Jade queries; it must expose the whole tank.
        TestSupport.fluidStorage(helper, tankPos, null);

        helper.assertTrue(
                TestSupport.fluidAmount(helper, tankPos, null, FluidVariant.of(ModFluids.hydrogen())) == 0L,
                "new tank should be empty"
        );
        helper.assertTrue(
                TestSupport.insertFluid(helper, tankPos, null, WATER, FluidConstants.BUCKET) == 0L,
                "tank must reject water"
        );

        long inserted = TestSupport.insertFluid(helper, tankPos, null, FluidVariant.of(ModFluids.hydrogen()), FluidConstants.BUCKET);
        helper.assertTrue(inserted == FluidConstants.BUCKET, "expected to insert one bucket of hydrogen, got " + inserted);
        helper.assertTrue(
                TestSupport.fluidAmount(helper, tankPos, null, FluidVariant.of(ModFluids.hydrogen())) == FluidConstants.BUCKET,
                "tank should hold one bucket after insertion"
        );

        long third = FluidConstants.BUCKET / 3;
        long extracted = TestSupport.extractFluid(helper, tankPos, null, FluidVariant.of(ModFluids.hydrogen()), third);
        helper.assertTrue(extracted == third, "expected to extract one third of a bucket, got " + extracted);

        long remaining = FluidConstants.BUCKET - third;
        helper.assertTrue(
                TestSupport.fluidAmount(helper, tankPos, null, FluidVariant.of(ModFluids.hydrogen())) == remaining,
                "tank amount after partial extraction is wrong, expected " + remaining
        );

        long accepted = TestSupport.insertFluid(
                helper,
                tankPos,
                null,
                FluidVariant.of(ModFluids.hydrogen()),
                HydrogenTankBlockEntity.CAPACITY
        );
        helper.assertTrue(
                accepted == HydrogenTankBlockEntity.CAPACITY - remaining,
                "tank should fill to its capacity, accepted " + accepted
        );
        helper.assertTrue(
                TestSupport.fluidAmount(helper, tankPos, null, FluidVariant.of(ModFluids.hydrogen()))
                        == HydrogenTankBlockEntity.CAPACITY,
                "tank should be full"
        );

        CompoundTag saved = tank.saveWithoutMetadata(helper.getLevel().registryAccess());
        TestSupport.extractFluid(helper, tankPos, null, FluidVariant.of(ModFluids.hydrogen()), HydrogenTankBlockEntity.CAPACITY);
        helper.assertTrue(
                TestSupport.fluidAmount(helper, tankPos, null, FluidVariant.of(ModFluids.hydrogen())) == 0L,
                "tank should be empty after draining"
        );

        tank.loadWithComponents(saved, helper.getLevel().registryAccess());
        helper.assertTrue(
                TestSupport.fluidAmount(helper, tankPos, null, FluidVariant.of(ModFluids.hydrogen()))
                        == HydrogenTankBlockEntity.CAPACITY,
                "tank contents should survive saving and loading"
        );
        helper.succeed();
    }

    public HydrogenTankGameTest() {
    }
}
