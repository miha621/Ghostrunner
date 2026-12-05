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
 * Комфортная низкая посадка рукояти от 1-го лица (без задирания вверх)
 * и ровный хват в кулаке от 3-го лица.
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
        poseStack.translate(0.5D, 0.36D, 0.5D);
        poseStack.scale(0.80F, -0.80F, -0.80F);

        VertexConsumer solidVc = buffer.getBuffer(RenderType.entityCutoutNoCull(CyberKatanaTexture.getBaseLocation()));
        this.model.renderSolid(poseStack, solidVc, packedLight, packedOverlay);

        float time = Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getGameTime() : 0.0F;
        float pulse = 0.88F + 0.12F * Mth.sin(time * 0.18F);
        VertexConsumer glowVc = buffer.getBuffer(RenderType.entityTranslucent(CyberKatanaTexture.getGlowLocation()));
        this.model.renderGlow(poseStack, glowVc, LightTexture.FULL_BRIGHT, packedOverlay, pulse);

        poseStack.popPose();
    }
}
