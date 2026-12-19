package io.github.lzm222.mc.greenenergy.neoforge;

import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidType;

final class NeoForgeFluids {
    private static FluidType hydrogenType;

    /** Creates the instances only; registration happens later in {@code RegisterEvent}. */
    static void create() {
        hydrogenType = new NeoForgeFluidType();
        Fluid hydrogen = new NeoForgeHydrogenFluid();
        Item bucket = new NeoForgeHydrogenBucketItem(
                hydrogen,
                new Item.Properties()
                        .craftRemainder(Items.BUCKET)
                        .stacksTo(1)
        );
        ModFluids.setHydrogen(hydrogen, bucket);
    }

    static FluidType hydrogenType() {
        if (hydrogenType == null) {
            throw new IllegalStateException("Hydrogen fluid type has not been registered yet");
        }
        return hydrogenType;
    }

    private NeoForgeFluids() {
    }
}
