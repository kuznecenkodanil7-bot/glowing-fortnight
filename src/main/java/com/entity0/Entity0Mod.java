package com.entity0;

import com.entity0.config.Entity0Config;
import com.entity0.registry.ModEntities;
import com.entity0.registry.ModSounds;
import com.entity0.system.Entity0Controller;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Entity0Mod implements ModInitializer {
    public static final String MOD_ID = "entity0";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        MidnightConfig.init(MOD_ID, Entity0Config.class);
        ModSounds.register();
        ModEntities.register();
        Entity0Controller.register();
        LOGGER.info("Entity_0 has started watching.");
    }
}
