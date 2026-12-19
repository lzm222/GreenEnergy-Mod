package io.github.lzm222.mc.greenenergy.fabric;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;

public final class GreenEnergyFabricClient implements ClientModInitializer {
    private static final int HYDROGEN_TINT = 0xFF8FE3FF;

    @Override
    public void onInitializeClient() {
        FluidRenderHandlerRegistry.INSTANCE.register(
                ModFluids.hydrogen(),
                new SimpleFluidRenderHandler(
                        GreenEnergy.id("block/hydrogen_still"),
                        GreenEnergy.id("block/hydrogen_flow"),
                        HYDROGEN_TINT
                )
        );
    }
}
