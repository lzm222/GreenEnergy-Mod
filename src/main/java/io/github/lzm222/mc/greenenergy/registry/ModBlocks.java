package io.github.lzm222.mc.greenenergy.registry;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.block.SolarArrayControllerBlock;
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

    public static final Block SOLAR_ARRAY_CONTROLLER = new SolarArrayControllerBlock(BlockBehaviour.Properties.of()
            .strength(3.5F)
            .sound(SoundType.METAL));

    public static void register() {
        Registry.register(BuiltInRegistries.BLOCK, GreenEnergy.id("solar_panel"), SOLAR_PANEL);
        Registry.register(BuiltInRegistries.BLOCK, GreenEnergy.id("solar_array_controller"), SOLAR_ARRAY_CONTROLLER);
    }

    private ModBlocks() {
    }
}
