package io.github.lzm222.mc.greenenergy.registry;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.item.HydrogenBucketItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class ModItems {
    public static final BlockItem SOLAR_PANEL = new BlockItem(ModBlocks.SOLAR_PANEL, new Item.Properties());
    public static final BlockItem SOLAR_ARRAY_CONTROLLER =
            new BlockItem(ModBlocks.SOLAR_ARRAY_CONTROLLER, new Item.Properties());
    public static final BlockItem HYDROGEN_TANK = new BlockItem(ModBlocks.HYDROGEN_TANK, new Item.Properties());
    public static final BlockItem ELECTROLYZER = new BlockItem(ModBlocks.ELECTROLYZER, new Item.Properties());
    public static final BlockItem HYDROGEN_GENERATOR =
            new BlockItem(ModBlocks.HYDROGEN_GENERATOR, new Item.Properties());
    public static final Item HYDROGEN_BUCKET = new HydrogenBucketItem(
            ModFluids.HYDROGEN,
            new Item.Properties()
                    .craftRemainder(Items.BUCKET)
                    .stacksTo(1)
    );

    public static void register() {
        Registry.register(BuiltInRegistries.ITEM, GreenEnergy.id("solar_panel"), SOLAR_PANEL);
        Registry.register(BuiltInRegistries.ITEM, GreenEnergy.id("solar_array_controller"), SOLAR_ARRAY_CONTROLLER);
        Registry.register(BuiltInRegistries.ITEM, GreenEnergy.id("hydrogen_tank"), HYDROGEN_TANK);
        Registry.register(BuiltInRegistries.ITEM, GreenEnergy.id("electrolyzer"), ELECTROLYZER);
        Registry.register(BuiltInRegistries.ITEM, GreenEnergy.id("hydrogen_generator"), HYDROGEN_GENERATOR);
        Registry.register(BuiltInRegistries.ITEM, GreenEnergy.id("hydrogen_bucket"), HYDROGEN_BUCKET);
    }

    private ModItems() {
    }
}
