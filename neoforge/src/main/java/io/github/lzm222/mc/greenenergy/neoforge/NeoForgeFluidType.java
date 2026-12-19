package io.github.lzm222.mc.greenenergy.neoforge;

import net.neoforged.neoforge.fluids.FluidType;

final class NeoForgeFluidType extends FluidType {
    NeoForgeFluidType() {
        super(FluidType.Properties.create()
                .descriptionId("block.greenenergy.hydrogen")
                .density(-1)
                .viscosity(100)
                .temperature(300));
    }
}
