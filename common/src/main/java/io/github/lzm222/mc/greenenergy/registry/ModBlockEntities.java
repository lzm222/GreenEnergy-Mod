package io.github.lzm222.mc.greenenergy.registry;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.block.entity.ElectrolyzerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.HydrogenGeneratorBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.HydrogenTankBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.SolarArrayControllerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.SolarPanelBlockEntity;
import io.github.lzm222.mc.greenenergy.platform.Registrar;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    public static final BlockEntityType<SolarPanelBlockEntity> SOLAR_PANEL =
            BlockEntityType.Builder.of(SolarPanelBlockEntity::new, ModBlocks.SOLAR_PANEL).build(null);

    public static final BlockEntityType<SolarArrayControllerBlockEntity> SOLAR_ARRAY_CONTROLLER =
            BlockEntityType.Builder.of(
                    SolarArrayControllerBlockEntity::new,
                    ModBlocks.SOLAR_ARRAY_CONTROLLER
            ).build(null);

    public static final BlockEntityType<HydrogenTankBlockEntity> HYDROGEN_TANK =
            BlockEntityType.Builder.of(HydrogenTankBlockEntity::new, ModBlocks.HYDROGEN_TANK).build(null);

    public static final BlockEntityType<ElectrolyzerBlockEntity> ELECTROLYZER =
            BlockEntityType.Builder.of(ElectrolyzerBlockEntity::new, ModBlocks.ELECTROLYZER).build(null);

    public static final BlockEntityType<HydrogenGeneratorBlockEntity> HYDROGEN_GENERATOR =
            BlockEntityType.Builder.of(
                    HydrogenGeneratorBlockEntity::new,
                    ModBlocks.HYDROGEN_GENERATOR
            ).build(null);

    public static void register(Registrar registrar) {
        registrar.register(Registries.BLOCK_ENTITY_TYPE, GreenEnergy.id("solar_panel"), SOLAR_PANEL);
        registrar.register(
                Registries.BLOCK_ENTITY_TYPE,
                GreenEnergy.id("solar_array_controller"),
                SOLAR_ARRAY_CONTROLLER
        );
        registrar.register(Registries.BLOCK_ENTITY_TYPE, GreenEnergy.id("hydrogen_tank"), HYDROGEN_TANK);
        registrar.register(Registries.BLOCK_ENTITY_TYPE, GreenEnergy.id("electrolyzer"), ELECTROLYZER);
        registrar.register(
                Registries.BLOCK_ENTITY_TYPE,
                GreenEnergy.id("hydrogen_generator"),
                HYDROGEN_GENERATOR
        );
    }

    private ModBlockEntities() {
    }
}
