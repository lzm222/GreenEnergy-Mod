package io.github.lzm222.mc.greenenergy.fabric;

import io.github.lzm222.mc.greenenergy.platform.Registrar;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

final class FabricRegistrar implements Registrar {
    @Override
    @SuppressWarnings("unchecked")
    public <T> void register(ResourceKey<? extends Registry<T>> registryKey, ResourceLocation id, T value) {
        Registry<Object> registry = (Registry<Object>) BuiltInRegistries.REGISTRY.get(registryKey.location());
        if (registry == null) {
            throw new IllegalStateException("Unknown registry " + registryKey.location());
        }
        Registry.register(registry, id, value);
    }
}
