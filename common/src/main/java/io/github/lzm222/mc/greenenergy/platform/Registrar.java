package io.github.lzm222.mc.greenenergy.platform;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Loader-neutral registry hook. Fabric registers immediately; NeoForge defers
 * to its {@code RegisterEvent} because its registries are frozen during mod
 * construction.
 */
public interface Registrar {
    <T> void register(ResourceKey<? extends Registry<T>> registryKey, ResourceLocation id, T value);
}
