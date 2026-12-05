package com.ghostrunner.mod.client.armor;

import com.ghostrunner.mod.GhostrunnerMod;
import com.ghostrunner.mod.client.GhostCloneRenderer;
import com.ghostrunner.mod.client.katana.CyberKatanaModel;
import com.ghostrunner.mod.entity.ModEntities;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GhostrunnerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModModelLayers {
    public static final ModelLayerLocation RUNNER_HELMET = new ModelLayerLocation(
            new ResourceLocation(GhostrunnerMod.MOD_ID, "runner_helmet"), "main");
    public static final ModelLayerLocation RUNNER_CHESTPLATE = new ModelLayerLocation(
            new ResourceLocation(GhostrunnerMod.MOD_ID, "runner_chestplate"), "main");
    public static final ModelLayerLocation RUNNER_LEGGINGS = new ModelLayerLocation(
            new ResourceLocation(GhostrunnerMod.MOD_ID, "runner_leggings"), "main");
    public static final ModelLayerLocation RUNNER_BOOTS = new ModelLayerLocation(
            new ResourceLocation(GhostrunnerMod.MOD_ID, "runner_boots"), "main");
    public static final ModelLayerLocation CYBER_KATANA = new ModelLayerLocation(
            new ResourceLocation(GhostrunnerMod.MOD_ID, "cyber_katana"), "main");

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(RUNNER_HELMET, RunnerArmorModel::createHelmetLayer);
        event.registerLayerDefinition(RUNNER_CHESTPLATE, RunnerArmorModel::createChestplateLayer);
        event.registerLayerDefinition(RUNNER_LEGGINGS, RunnerArmorModel::createLeggingsLayer);
        event.registerLayerDefinition(RUNNER_BOOTS, RunnerArmorModel::createBootsLayer);
        event.registerLayerDefinition(CYBER_KATANA, CyberKatanaModel::createLayer);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GHOST_CLONE.get(), GhostCloneRenderer::new);
    }
}
