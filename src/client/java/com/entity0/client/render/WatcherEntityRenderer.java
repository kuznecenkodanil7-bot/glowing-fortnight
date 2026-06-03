package com.entity0.client.render;

import com.entity0.Entity0Mod;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ZombieEntityRenderer;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.util.Identifier;

public class WatcherEntityRenderer extends ZombieEntityRenderer {
    private static final Identifier TEXTURE = Entity0Mod.id("textures/entity/entity_skin.png");

    public WatcherEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(ZombieEntity entity) {
        return TEXTURE;
    }
}
