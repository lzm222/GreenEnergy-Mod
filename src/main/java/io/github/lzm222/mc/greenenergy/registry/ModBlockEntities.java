package io.github.lzm222.mc.greenenergy.registry;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.block.entity.SolarArrayControllerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.SolarPanelBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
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

    public static void register() {
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, GreenEnergy.id("solar_panel"), SOLAR_PANEL);
        Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                GreenEnergy.id("solar_array_controller"),
                SOLAR_ARRAY_CONTROLLER
        );

        EnergyStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> blockEntity.energyStorage,
                SOLAR_PANEL
        );
        EnergyStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> blockEntity.getEnergyStorage(),
                SOLAR_ARRAY_CONTROLLER
        );
    }

    private ModBlockEntities() {
    }
}
