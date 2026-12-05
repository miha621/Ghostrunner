package com.ghostrunner.mod.client;

import com.ghostrunner.mod.GhostrunnerMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = GhostrunnerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModKeyBindings {
    public static final String CATEGORY = "key.category.ghostrunner";

    public static final KeyMapping DASH_KEY = new KeyMapping(
            "key.ghostrunner.dash", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);

    public static final KeyMapping SLIDE_KEY = new KeyMapping(
            "key.ghostrunner.slide", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY);

    public static final KeyMapping GRAPPLE_KEY = new KeyMapping(
            "key.ghostrunner.grapple", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);

    public static final KeyMapping CLONE_KEY = new KeyMapping(
            "key.ghostrunner.clone", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);

    public static final KeyMapping SURGE_KEY = new KeyMapping(
            "key.ghostrunner.surge", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY);

    public static final KeyMapping TEMPEST_KEY = new KeyMapping(
            "key.ghostrunner.tempest", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY);

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(DASH_KEY);
        event.register(SLIDE_KEY);
        event.register(GRAPPLE_KEY);
        event.register(CLONE_KEY);
        event.register(SURGE_KEY);
        event.register(TEMPEST_KEY);
    }
}
