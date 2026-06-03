package com.entity0.client;

import com.entity0.Entity0Mod;
import com.entity0.config.Entity0Config;
import com.entity0.entity.WatcherEntity;
import com.entity0.registry.ModSounds;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class JumpscareOverlay {
    private static final Identifier IMAGE = Entity0Mod.id("textures/gui/jumpscare_image.png");
    private static int ticksLeft;
    private static long nextRandomAt;

    private JumpscareOverlay() {}

    public static void register() {
        HudRenderCallback.EVENT.register(JumpscareOverlay::render);
        ClientTickEvents.END_CLIENT_TICK.register(JumpscareOverlay::tick);
    }

    private static void tick(MinecraftClient client) {
        if (!Entity0Config.enabled || !Entity0Config.jumpscares || client.player == null || client.world == null) return;
        if (ticksLeft > 0) ticksLeft--;

        long age = client.world.getTime();
        if (nextRandomAt <= 0) {
            nextRandomAt = age + minutesToTicks(Entity0Config.minRandomJumpscareMinutes);
        }
        if (age >= nextRandomAt) {
            trigger(client, 50);
            int min = Math.max(7, Entity0Config.minRandomJumpscareMinutes);
            int max = Math.max(min, Entity0Config.maxRandomJumpscareMinutes);
            int minutes = min + client.world.random.nextInt(max - min + 1);
            nextRandomAt = age + minutesToTicks(minutes);
        }

        if (client.world.random.nextFloat() < 0.005F && isLookingAtWatcher(client)) {
            trigger(client, 50);
        }
    }

    private static long minutesToTicks(int minutes) {
        return minutes * 60L * 20L;
    }

    private static boolean isLookingAtWatcher(MinecraftClient client) {
        Vec3d eye = client.player.getEyePos();
        Vec3d look = client.player.getRotationVec(1.0F).normalize();
        Box box = client.player.getBoundingBox().expand(34.0D);
        for (Entity entity : client.world.getOtherEntities(client.player, box, e -> e instanceof WatcherEntity)) {
            Vec3d to = entity.getPos().add(0.0D, entity.getHeight() * 0.5D, 0.0D).subtract(eye);
            double distance = to.length();
            if (distance < 2.0D || distance > 34.0D) continue;
            double dot = look.dotProduct(to.normalize());
            if (dot > 0.985D) return true;
        }
        return false;
    }

    private static void trigger(MinecraftClient client, int ticks) {
        if (ticksLeft > 0) return;
        ticksLeft = ticks;
        client.getSoundManager().play(PositionedSoundInstance.master(ModSounds.JUMPSCARE, 0.7F, 1.0F));
        if (client.player != null) {
            client.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 0, false, false));
            client.player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0, false, false));
        }
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        if (ticksLeft <= 0) return;
        MinecraftClient client = MinecraftClient.getInstance();
        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();
        context.drawTexture(IMAGE, 0, 0, 0, 0, w, h, w, h);
    }
}
