package com.ghostrunner.mod.client.armor;

import com.ghostrunner.mod.GhostrunnerMod;
import net.minecraft.resources.ResourceLocation;

public class RunnerArmorTexture {
    public static final ResourceLocation TEXTURE_LOCATION =
            new ResourceLocation(GhostrunnerMod.MOD_ID, "textures/models/armor/runner_armor.png");

    public static ResourceLocation getLocation() {
        return TEXTURE_LOCATION;
    }

    public static void ensureRegistered() {
    }
}
