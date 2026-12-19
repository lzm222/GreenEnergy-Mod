package io.github.lzm222.mc.greenenergy;

import net.minecraft.util.Mth;

public final class EnergySignal {
    /**
     * Comparator output for an energy buffer, using the same curve as vanilla containers.
     *
     * @return a redstone signal in {@code 0..15}; {@code 0} when empty or without capacity
     */
    public static int comparatorSignal(long stored, long capacity) {
        if (stored <= 0 || capacity <= 0) {
            return 0;
        }

        float ratio = Mth.clamp((float) stored / (float) capacity, 0.0F, 1.0F);
        return Mth.floor(ratio * 14.0F) + 1;
    }

    private EnergySignal() {
    }
}
