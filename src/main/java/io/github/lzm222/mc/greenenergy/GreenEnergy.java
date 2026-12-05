package io.github.lzm222.mc.greenenergy;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GreenEnergy implements ModInitializer {
    public static final String MOD_ID = "greenenergy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Green Energy initialized");
    }
}
