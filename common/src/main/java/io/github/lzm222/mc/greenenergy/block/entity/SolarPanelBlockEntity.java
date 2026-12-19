package io.github.lzm222.mc.greenenergy.block.entity;

import io.github.lzm222.mc.greenenergy.energy.SimpleEnergyBuffer;
import io.github.lzm222.mc.greenenergy.platform.Platform;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class SolarPanelBlockEntity extends BlockEntity {
    public static final long CAPACITY = 10_000L;
    public static final long MAX_EXTRACT = 100L;
    public static final long GENERATION_PER_TICK = 20L;
    public static final int RAIN_GENERATION_PERCENT = 50;

    public final SimpleEnergyBuffer energyStorage = new SimpleEnergyBuffer(CAPACITY, 0L, MAX_EXTRACT, this::setChanged);

    @Nullable
    private BlockPos controllerPos;

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_PANEL, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SolarPanelBlockEntity blockEntity) {
        if (level.isClientSide()) {
            return;
        }

        if (blockEntity.isManagedByController()) {
            return;
        }

        long generated = generationPerTick(level, skyExposure(level, pos), GENERATION_PER_TICK);
        if (generated > 0) {
            blockEntity.energyStorage.addInternal(generated);
        }

        Platform.pushEnergy(level, pos, blockEntity.energyStorage);
    }

    public static double skyExposure(Level level, BlockPos pos) {
        return level.getBrightness(LightLayer.SKY, pos.above()) / 15.0;
    }

    public static int weatherGenerationPercent(Level level) {
        if (level.getDayTime() % 24000L >= 12000L) {
            return 0;
        }
        if (level.isThundering()) {
            return 0;
        }
        if (level.isRaining()) {
            return RAIN_GENERATION_PERCENT;
        }
        return 100;
    }

    public static long generationPerTick(Level level, double effectivePanels, long generationPerPanel) {
        int percent = weatherGenerationPercent(level);
        if (effectivePanels <= 0.0 || percent <= 0) {
            return 0;
        }

        return Math.round(effectivePanels * generationPerPanel * percent / 100.0);
    }

    public boolean isManagedByController() {
        if (controllerPos == null || level == null) {
            return false;
        }

        BlockEntity controller = level.getBlockEntity(controllerPos);
        if (controller instanceof SolarArrayControllerBlockEntity arrayController
                && arrayController.isManaging(worldPosition)) {
            return true;
        }

        controllerPos = null;
        setChanged();
        return false;
    }

    public boolean trySetController(BlockPos pos) {
        if (controllerPos != null && !controllerPos.equals(pos) && level != null) {
            BlockEntity current = level.getBlockEntity(controllerPos);
            if (current instanceof SolarArrayControllerBlockEntity arrayController
                    && arrayController.isManaging(worldPosition)) {
                return false;
            }
        }

        if (!pos.equals(controllerPos)) {
            controllerPos = pos.immutable();
            setChanged();
        }

        return true;
    }

    public void clearController(BlockPos pos) {
        if (pos.equals(controllerPos)) {
            controllerPos = null;
            setChanged();
        }
    }

    public long drainStoredEnergy() {
        long stored = energyStorage.getAmount();
        if (stored > 0) {
            energyStorage.setAmountRaw(0);
            setChanged();
        }
        return stored;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("energy", energyStorage.getAmount());
        if (controllerPos != null) {
            tag.putLong("controller", controllerPos.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setAmountRaw(tag.getLong("energy"));
        controllerPos = tag.contains("controller") ? BlockPos.of(tag.getLong("controller")) : null;
    }
}
