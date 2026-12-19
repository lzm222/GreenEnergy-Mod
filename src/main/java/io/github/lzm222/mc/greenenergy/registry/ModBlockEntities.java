package io.github.lzm222.mc.greenenergy.registry;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.block.entity.ElectrolyzerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.HydrogenGeneratorBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.HydrogenTankBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.SolarArrayControllerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.SolarPanelBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.entity.BlockEntityType;
import team.reborn.energy.api.EnergyStorage;

public final class ModBlockEntities {
    public static final BlockEntityType<SolarPanelBlockEntity> SOLAR_PANEL =
            FabricBlockEntityTypeBuilder.create(SolarPanelBlockEntity::new, ModBlocks.SOLAR_PANEL).build();

    public static final BlockEntityType<SolarArrayControllerBlockEntity> SOLAR_ARRAY_CONTROLLER =
            FabricBlockEntityTypeBuilder.create(
                    SolarArrayControllerBlockEntity::new,
                    ModBlocks.SOLAR_ARRAY_CONTROLLER
            ).build();

    public static final BlockEntityType<HydrogenTankBlockEntity> HYDROGEN_TANK =
            FabricBlockEntityTypeBuilder.create(HydrogenTankBlockEntity::new, ModBlocks.HYDROGEN_TANK).build();

    public static final BlockEntityType<ElectrolyzerBlockEntity> ELECTROLYZER =
            FabricBlockEntityTypeBuilder.create(ElectrolyzerBlockEntity::new, ModBlocks.ELECTROLYZER).build();

    public static final BlockEntityType<HydrogenGeneratorBlockEntity> HYDROGEN_GENERATOR =
            FabricBlockEntityTypeBuilder.create(
                    HydrogenGeneratorBlockEntity::new,
                    ModBlocks.HYDROGEN_GENERATOR
            ).build();

    public static void register() {
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, GreenEnergy.id("solar_panel"), SOLAR_PANEL);
        Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                GreenEnergy.id("solar_array_controller"),
                SOLAR_ARRAY_CONTROLLER
        );
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, GreenEnergy.id("hydrogen_tank"), HYDROGEN_TANK);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, GreenEnergy.id("electrolyzer"), ELECTROLYZER);
        Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                GreenEnergy.id("hydrogen_generator"),
                HYDROGEN_GENERATOR
        );

        EnergyStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> blockEntity.energyStorage,
                SOLAR_PANEL
        );
        EnergyStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> blockEntity.getEnergyStorage(),
                SOLAR_ARRAY_CONTROLLER
        );
        EnergyStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> blockEntity.energyStorage,
                ELECTROLYZER
        );
        EnergyStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> blockEntity.energyStorage,
                HYDROGEN_GENERATOR
        );

        // Providers ignore the side: null (used by Jade) and every direction
        // return the full view.
        FluidStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> blockEntity.fluidStorage,
                HYDROGEN_TANK
        );
        FluidStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> blockEntity.exposedFluidStorage,
                ELECTROLYZER
        );
        FluidStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> blockEntity.exposedFluidStorage,
                HYDROGEN_GENERATOR
        );
    }

    private ModBlockEntities() {
    }
}
