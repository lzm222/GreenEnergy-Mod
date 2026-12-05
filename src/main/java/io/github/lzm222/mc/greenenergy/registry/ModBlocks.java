package io.github.lzm222.mc.greenenergy.registry;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.block.SolarPanelBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static final Block SOLAR_PANEL = new SolarPanelBlock(BlockBehaviour.Properties.of()
            .strength(3.0F)
            .sound(SoundType.METAL));

    public static void register() {
        Registry.register(BuiltInRegistries.BLOCK, GreenEnergy.id("solar_panel"), SOLAR_PANEL);
    }

    private ModBlocks() {
    }
}
