package io.github.lzm222.mc.greenenergy.registry;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.block.ElectrolyzerBlock;
import io.github.lzm222.mc.greenenergy.block.HydrogenGeneratorBlock;
import io.github.lzm222.mc.greenenergy.block.HydrogenTankBlock;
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

    public static final Block HYDROGEN_TANK = new HydrogenTankBlock(BlockBehaviour.Properties.of()
            .strength(3.0F)
            .sound(SoundType.METAL));

    public static final Block ELECTROLYZER = new ElectrolyzerBlock(BlockBehaviour.Properties.of()
            .strength(3.5F)
            .sound(SoundType.METAL));

    public static final Block HYDROGEN_GENERATOR = new HydrogenGeneratorBlock(BlockBehaviour.Properties.of()
            .strength(3.5F)
            .sound(SoundType.METAL));

    public static void register() {
        Registry.register(BuiltInRegistries.BLOCK, GreenEnergy.id("solar_panel"), SOLAR_PANEL);
        Registry.register(BuiltInRegistries.BLOCK, GreenEnergy.id("solar_array_controller"), SOLAR_ARRAY_CONTROLLER);
        Registry.register(BuiltInRegistries.BLOCK, GreenEnergy.id("hydrogen_tank"), HYDROGEN_TANK);
        Registry.register(BuiltInRegistries.BLOCK, GreenEnergy.id("electrolyzer"), ELECTROLYZER);
        Registry.register(BuiltInRegistries.BLOCK, GreenEnergy.id("hydrogen_generator"), HYDROGEN_GENERATOR);
    }

    private ModBlocks() {
    }
}
