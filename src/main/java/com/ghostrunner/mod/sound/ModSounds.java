package com.ghostrunner.mod.sound;

import com.ghostrunner.mod.GhostrunnerMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, GhostrunnerMod.MOD_ID);

    public static final RegistryObject<SoundEvent> DASH = registerSound("dash");
    public static final RegistryObject<SoundEvent> SENSORY_BOOST = registerSound("sensory_boost");
    public static final RegistryObject<SoundEvent> SLIDE = registerSound("slide");
    public static final RegistryObject<SoundEvent> GRAPPLE = registerSound("grapple");
    public static final RegistryObject<SoundEvent> SURGE = registerSound("surge");
    public static final RegistryObject<SoundEvent> TEMPEST = registerSound("tempest");
    public static final RegistryObject<SoundEvent> CLONE = registerSound("clone");
    public static final RegistryObject<SoundEvent> PARRY = registerSound("parry");
    public static final RegistryObject<SoundEvent> UNLOCK = registerSound("unlock");

    private static RegistryObject<SoundEvent> registerSound(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(GhostrunnerMod.MOD_ID, name)));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
