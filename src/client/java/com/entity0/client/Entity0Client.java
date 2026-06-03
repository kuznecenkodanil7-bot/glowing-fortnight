package com.entity0.client;

import com.entity0.client.render.WatcherEntityRenderer;
import com.entity0.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class Entity0Client implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.WATCHER, WatcherEntityRenderer::new);
        JumpscareOverlay.register();
    }
}
