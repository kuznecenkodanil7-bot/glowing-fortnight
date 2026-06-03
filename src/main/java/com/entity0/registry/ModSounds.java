package com.entity0.registry;

import com.entity0.Entity0Mod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class ModSounds {
    public static final Identifier JUMPSCARE_ID = Entity0Mod.id("jumpscare_scream");
    public static final Identifier BREATHING_ID = Entity0Mod.id("entity_breathing");

    public static final SoundEvent JUMPSCARE = SoundEvent.of(JUMPSCARE_ID);
    public static final SoundEvent BREATHING = SoundEvent.of(BREATHING_ID);

    private ModSounds() {}

    public static void register() {
        Registry.register(Registries.SOUND_EVENT, JUMPSCARE_ID, JUMPSCARE);
        Registry.register(Registries.SOUND_EVENT, BREATHING_ID, BREATHING);
    }
}
