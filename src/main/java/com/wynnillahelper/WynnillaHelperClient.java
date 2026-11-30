package com.wynnillahelper;

import com.wynnillahelper.content.ContentStore;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WynnillaHelperClient implements ClientModInitializer {
    public static final String MOD_ID = "wynnillahelper";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        Path dir = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID);

        HelperConfig config = HelperConfig.load(dir.resolve("config.json"));

        ContentStore content = new ContentStore(dir.resolve("cache"), config.contentBaseUrl);
        content.loadCache();
        content.refreshAsync();

        HelperController helper = new HelperController(config, content);

        ThemeSync themeSync = new ThemeSync(config);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            helper.tick();
            themeSync.tick();
        });
    }
}
