package com.ghostrunner.mod.client.katana;

import com.ghostrunner.mod.client.armor.ModModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 3D-рендерер Кибер-катаны Джека:
 * 1-й проход — тёмный металлический корпус, рукоять с оплёткой и кибер-гарда;
 * 2-й проход — светящаяся в темноте (FULL_BRIGHT) неоновая плазменная кромка и энергоядро.
 */
public class CyberKatanaItemRenderer extends BlockEntityWithoutLevelRenderer {
    private CyberKatanaModel model;

    public CyberKatanaItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext,
                             PoseStack poseStack, MultiBufferSource buffer,
                             int packedLight, int packedOverlay) {
        if (this.model == null) {
            this.model = new CyberKatanaModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.CYBER_KATANA)
            );
        }

        poseStack.pushPose();
        // Центрируем рукоять катаны прямо в ладони и ориентируем клинок вверх
        poseStack.translate(0.5D, 0.42D, 0.5D);
        poseStack.scale(0.88F, -0.88F, -0.88F);

        // 1. Основная 3D-геометрия (сталь, карбон, рукоять, гарда)
        VertexConsumer solidVc = buffer.getBuffer(RenderType.entityCutoutNoCull(CyberKatanaTexture.getBaseLocation()));
        this.model.renderSolid(poseStack, solidVc, packedLight, packedOverlay);

        // 2. Светящаяся плазменная кромка и энергоядро (видна даже в полной темноте)
        float time = Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getGameTime() : 0.0F;
        float pulse = 0.88F + 0.12F * Mth.sin(time * 0.18F);
        VertexConsumer glowVc = buffer.getBuffer(RenderType.entityTranslucent(CyberKatanaTexture.getGlowLocation()));
        this.model.renderGlow(poseStack, glowVc, LightTexture.FULL_BRIGHT, packedOverlay, pulse);

        poseStack.popPose();
    }
}
