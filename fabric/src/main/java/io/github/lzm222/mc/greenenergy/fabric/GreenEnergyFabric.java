package io.github.lzm222.mc.greenenergy.fabric;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import io.github.lzm222.mc.greenenergy.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;

public final class GreenEnergyFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Fluid hydrogen = new FabricHydrogenFluid();
        Item bucket = new FabricHydrogenBucketItem(
                hydrogen,
                new Item.Properties()
                        .craftRemainder(Items.BUCKET)
                        .stacksTo(1)
        );
        ModFluids.setHydrogen(hydrogen, bucket);

        GreenEnergy.init(new FabricPlatform(), new FabricRegistrar());
        FabricPlatform.registerLookups();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.REDSTONE_BLOCKS)
                .register(entries -> {
                    entries.accept(ModItems.SOLAR_PANEL);
                    entries.accept(ModItems.SOLAR_ARRAY_CONTROLLER);
                    entries.accept(ModItems.HYDROGEN_TANK);
                    entries.accept(ModItems.ELECTROLYZER);
                    entries.accept(ModItems.HYDROGEN_GENERATOR);
                    entries.accept(ModFluids.hydrogenBucket());
                });
    }
}
