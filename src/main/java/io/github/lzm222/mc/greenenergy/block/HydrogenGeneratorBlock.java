package io.github.lzm222.mc.greenenergy.block;

import io.github.lzm222.mc.greenenergy.EnergySignal;
import io.github.lzm222.mc.greenenergy.block.entity.HydrogenGeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public final class HydrogenGeneratorBlock extends BaseEntityBlock {
    public HydrogenGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof HydrogenGeneratorBlockEntity generator) {
            return EnergySignal.comparatorSignal(
                    generator.energyStorage.amount,
                    HydrogenGeneratorBlockEntity.ENERGY_CAPACITY
            );
        }

        return 0;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HydrogenGeneratorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }

        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof HydrogenGeneratorBlockEntity generator) {
                HydrogenGeneratorBlockEntity.tick(tickLevel, pos, tickState, generator);
            }
        };
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof HydrogenGeneratorBlockEntity generator) {
            return BucketInteraction.useFluidContainer(level, player, hand, generator.exposedFluidStorage);
        }

        return InteractionResult.PASS;
    }
}
