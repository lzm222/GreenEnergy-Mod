package io.github.lzm222.mc.greenenergy.neoforge;

import io.github.lzm222.mc.greenenergy.energy.EnergyNode;
import io.github.lzm222.mc.greenenergy.fluid.FluidBuffer;
import io.github.lzm222.mc.greenenergy.fluid.FluidHolder;
import io.github.lzm222.mc.greenenergy.fluid.FluidPort;
import io.github.lzm222.mc.greenenergy.fluid.FluidUnits;
import io.github.lzm222.mc.greenenergy.platform.Platform;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class NeoForgePlatform implements Platform.Hooks {
    @Override
    public boolean useFluidContainer(Level level, Player player, InteractionHand hand, FluidHolder holder) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return false;
        }

        // Fill an empty bucket from an extractable tank.
        if (stack.is(Items.BUCKET)) {
            for (FluidPort port : holder.fluidPorts()) {
                if (!port.canExtract()) {
                    continue;
                }

                FluidBuffer buffer = port.buffer();
                if (buffer.isEmpty() || buffer.getAmount() < FluidUnits.BUCKET) {
                    continue;
                }

                Item fullBucket = buffer.getFluid().getBucket();
                if (fullBucket == Items.AIR) {
                    continue;
                }

                if (!level.isClientSide() && buffer.extract(buffer.getFluid(), FluidUnits.BUCKET) == FluidUnits.BUCKET) {
                    replaceHeldItem(player, hand, stack, new ItemStack(fullBucket));
                    player.playNotifySound(SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                return true;
            }
            return false;
        }

        // Empty a water bucket or hydrogen bucket into an insertable tank.
        Fluid fluid;
        if (stack.is(Items.WATER_BUCKET)) {
            fluid = Fluids.WATER;
        } else if (stack.is(ModFluids.hydrogenBucket())) {
            fluid = ModFluids.hydrogen();
        } else {
            return false;
        }

        for (FluidPort port : holder.fluidPorts()) {
            if (!port.canInsert() || !port.buffer().accepts(fluid)) {
                continue;
            }

            FluidBuffer buffer = port.buffer();
            if (buffer.getCapacity() - buffer.getAmount() < FluidUnits.BUCKET) {
                continue;
            }

            if (!level.isClientSide() && buffer.insert(fluid, FluidUnits.BUCKET) == FluidUnits.BUCKET) {
                replaceHeldItem(player, hand, stack, new ItemStack(Items.BUCKET));
                player.playNotifySound(SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return true;
        }
        return false;
    }

    private static void replaceHeldItem(Player player, InteractionHand hand, ItemStack used, ItemStack result) {
        if (player.getAbilities().instabuild) {
            return;
        }

        used.shrink(1);
        if (used.isEmpty()) {
            player.setItemInHand(hand, result);
        } else if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
    }

    @Override
    public long pushEnergy(Level level, BlockPos pos, EnergyNode source) {
        long remaining = Math.min(source.getMaxExtract(), source.getAmount());
        if (remaining <= 0) {
            return 0;
        }

        long pushed = 0;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0 || source.getAmount() <= 0) {
                break;
            }

            IEnergyStorage target = level.getCapability(
                    Capabilities.EnergyStorage.BLOCK,
                    pos.relative(direction),
                    direction.getOpposite()
            );
            if (target == null) {
                continue;
            }

            int wanted = (int) Math.min(remaining, Integer.MAX_VALUE);
            int accepted = target.receiveEnergy(wanted, true);
            if (accepted <= 0) {
                continue;
            }

            long toSend = Math.min(accepted, source.getAmount());
            if (toSend <= 0) {
                continue;
            }

            source.removeInternal(toSend);
            int sent = target.receiveEnergy((int) toSend, false);
            if (sent < toSend) {
                source.addInternal(toSend - sent);
            }
            if (sent > 0) {
                remaining -= sent;
                pushed += sent;
            }
        }
        return pushed;
    }

    public NeoForgePlatform() {
    }
}
