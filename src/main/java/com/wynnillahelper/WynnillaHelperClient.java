package com.wynnillahelper;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WynnillaHelperClient implements ClientModInitializer {
    public static final String MOD_ID = "wynnillahelper";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Wynnilla Helper loaded");
    }
}
