package io.github.lzm222.mc.greenenergy.fabric;

import io.github.lzm222.mc.greenenergy.block.entity.ElectrolyzerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.HydrogenGeneratorBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.HydrogenTankBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.SolarArrayControllerBlockEntity;
import io.github.lzm222.mc.greenenergy.block.entity.SolarPanelBlockEntity;
import io.github.lzm222.mc.greenenergy.energy.EnergyNode;
import io.github.lzm222.mc.greenenergy.fluid.FluidHolder;
import io.github.lzm222.mc.greenenergy.platform.Platform;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.EnergyStorageUtil;

public final class FabricPlatform implements Platform.Hooks {
    @Override
    public boolean useFluidContainer(Level level, Player player, InteractionHand hand, FluidHolder holder) {
        Storage<FluidVariant> storage = FabricFluidStorage.of(holder);
        return FluidStorageUtil.interactWithFluidStorage(storage, player, hand);
    }

    @Override
    public long pushEnergy(Level level, BlockPos pos, EnergyNode source) {
        long remaining = Math.min(source.getMaxExtract(), source.getAmount());
        if (remaining <= 0) {
            return 0;
        }

        FabricEnergyStorage sourceAdapter = new FabricEnergyStorage(source);
        long moved = 0;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0 || source.getAmount() <= 0) {
                break;
            }

            EnergyStorage target = EnergyStorage.SIDED.find(
                    level,
                    pos.relative(direction),
                    direction.getOpposite()
            );
            if (target == null) {
                continue;
            }

            long step = EnergyStorageUtil.move(sourceAdapter, target, remaining, null);
            if (step > 0) {
                remaining -= step;
                moved += step;
            }
        }
        return moved;
    }

    static void registerLookups() {
        EnergyStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> new FabricEnergyStorage(blockEntity.energyStorage),
                ModBlockEntities.SOLAR_PANEL
        );
        EnergyStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> new FabricEnergyStorage(blockEntity.getEnergyStorage()),
                ModBlockEntities.SOLAR_ARRAY_CONTROLLER
        );
        EnergyStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> new FabricEnergyStorage(blockEntity.energyStorage),
                ModBlockEntities.ELECTROLYZER
        );
        EnergyStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> new FabricEnergyStorage(blockEntity.energyStorage),
                ModBlockEntities.HYDROGEN_GENERATOR
        );

        // Providers ignore the side: null (used by Jade) and every direction
        // return the full view.
        FluidStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> FabricFluidStorage.of(blockEntity),
                ModBlockEntities.HYDROGEN_TANK
        );
        FluidStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> FabricFluidStorage.of(blockEntity),
                ModBlockEntities.ELECTROLYZER
        );
        FluidStorage.SIDED.registerForBlockEntity(
                (blockEntity, direction) -> FabricFluidStorage.of(blockEntity),
                ModBlockEntities.HYDROGEN_GENERATOR
        );
    }

    public FabricPlatform() {
    }
}
