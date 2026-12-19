package io.github.lzm222.mc.greenenergy.neoforge;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.platform.Registrar;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import io.github.lzm222.mc.greenenergy.registry.ModItems;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(GreenEnergy.MOD_ID)
public final class GreenEnergyNeoForge {
    private boolean contentCreated;

    public GreenEnergyNeoForge() {
        IEventBus modBus = ModLoadingContext.get().getActiveContainer().getEventBus();
        GreenEnergy.initPlatform(new NeoForgePlatform());

        modBus.addListener(RegisterEvent.class, this::onRegister);
        modBus.addListener(this::registerCapabilities);
        modBus.addListener(this::addCreativeTabItems);
    }

    private void onRegister(RegisterEvent event) {
        // NeoForge keeps registries frozen during mod construction; every registry
        // is unfrozen while RegisterEvent fires, so content instances are created here.
        if (!contentCreated) {
            contentCreated = true;
            NeoForgeFluids.create();
        }

        ResourceKey<?> key = event.getRegistryKey();
        if (key.equals(Registries.FLUID)) {
            event.register(Registries.FLUID, GreenEnergy.id("hydrogen"), ModFluids::hydrogen);
        } else if (key.equals(NeoForgeRegistries.Keys.FLUID_TYPES)) {
            event.register(NeoForgeRegistries.Keys.FLUID_TYPES, GreenEnergy.id("hydrogen"), NeoForgeFluids::hydrogenType);
        } else if (key.equals(Registries.BLOCK)) {
            ModBlocks.register(new EventRegistrar(event));
        } else if (key.equals(Registries.ITEM)) {
            ModItems.register(new EventRegistrar(event));
        } else if (key.equals(Registries.BLOCK_ENTITY_TYPE)) {
            ModBlockEntities.register(new EventRegistrar(event));
            GreenEnergy.LOGGER.info("Green Energy content registered");
        }
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.SOLAR_PANEL,
                (blockEntity, direction) -> new NeoForgeEnergyStorage(blockEntity.energyStorage)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.SOLAR_ARRAY_CONTROLLER,
                (blockEntity, direction) -> new NeoForgeEnergyStorage(blockEntity.getEnergyStorage())
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.ELECTROLYZER,
                (blockEntity, direction) -> new NeoForgeEnergyStorage(blockEntity.energyStorage)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.HYDROGEN_GENERATOR,
                (blockEntity, direction) -> new NeoForgeEnergyStorage(blockEntity.energyStorage)
        );

        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.HYDROGEN_TANK,
                (blockEntity, direction) -> new NeoForgeFluidHandler(blockEntity)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.ELECTROLYZER,
                (blockEntity, direction) -> new NeoForgeFluidHandler(blockEntity)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.HYDROGEN_GENERATOR,
                (blockEntity, direction) -> new NeoForgeFluidHandler(blockEntity)
        );
    }

    private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(ModItems.SOLAR_PANEL);
            event.accept(ModItems.SOLAR_ARRAY_CONTROLLER);
            event.accept(ModItems.HYDROGEN_TANK);
            event.accept(ModItems.ELECTROLYZER);
            event.accept(ModItems.HYDROGEN_GENERATOR);
            event.accept(ModFluids.hydrogenBucket());
        }
    }

    private static final class EventRegistrar implements Registrar {
        private final RegisterEvent event;

        private EventRegistrar(RegisterEvent event) {
            this.event = event;
        }

        @Override
        public <T> void register(ResourceKey<? extends Registry<T>> registryKey, ResourceLocation id, T value) {
            event.register(registryKey, id, () -> value);
        }
    }
}
