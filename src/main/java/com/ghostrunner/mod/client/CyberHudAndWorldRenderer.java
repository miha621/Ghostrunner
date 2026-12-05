package com.ghostrunner.mod.client;

import com.ghostrunner.mod.GhostrunnerMod;
import com.ghostrunner.mod.item.ModItems;
import com.ghostrunner.mod.network.RunnerActionC2SPacket;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.Map;

@Mod.EventBusSubscriber(modid = GhostrunnerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CyberHudAndWorldRenderer {

    // 1. Рендер неонового троса Крюка-кошки (Grapple) в 3D мире
    @SubscribeEvent
    public static void onRenderWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        if (ClientRunnerState.ACTIVE_GRAPPLES.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Vec3 camPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        float pt = event.getPartialTick();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.lineWidth(3.5F);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        Matrix4f m = poseStack.last().pose();

        buf.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        for (Map.Entry<Integer, Vec3> entry : ClientRunnerState.ACTIVE_GRAPPLES.entrySet()) {
            if (!(mc.level.getEntity(entry.getKey()) instanceof Player p)) continue;
            Vec3 start = p.getPosition(pt).add(0, 1.15, 0);
            Vec3 end = entry.getValue();

            buf.vertex(m, (float) start.x, (float) start.y, (float) start.z).color(0.15F, 0.96F, 1.0F, 1.0F).endVertex();
            buf.vertex(m, (float) end.x, (float) end.y, (float) end.z).color(1.0F, 0.55F, 0.12F, 1.0F).endVertex();
        }
        tess.end();

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    // 2. Полная невидимость игрока во время действия Голо-клона (10 сек) — призрачный силуэт только для себя в F5
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        if (!ClientRunnerState.isPlayerCloneInvisible(player.getId())) return;

        event.setCanceled(true);
        Minecraft mc = Minecraft.getInstance();
        if (player == mc.player && player instanceof AbstractClientPlayer acp) {
            renderHoloSelfOutline(event, acp);
        }
    }

    private static void renderHoloSelfOutline(RenderPlayerEvent.Pre event, AbstractClientPlayer player) {
        float pt = event.getPartialTick();
        PoseStack poseStack = event.getPoseStack();
        PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();

        model.setAllVisible(true);
        model.crouching = player.isCrouching();
        model.attackTime = player.getAttackAnim(pt);
        model.riding = player.isPassenger();
        model.young = player.isBaby();

        float bodyRot = Mth.rotLerp(pt, player.yBodyRotO, player.yBodyRot);
        float headRot = Mth.rotLerp(pt, player.yHeadRotO, player.yHeadRot);
        float netHeadYaw = Mth.wrapDegrees(headRot - bodyRot);
        float headPitch = Mth.lerp(pt, player.xRotO, player.getXRot());
        float age = player.tickCount + pt;
        float walkSpeed = Math.min(1.0F, player.walkAnimation.speed(pt));
        float walkPos = player.walkAnimation.position(pt);

        poseStack.pushPose();
        if (player.isCrouching()) poseStack.translate(0.0D, -0.125D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
        poseStack.scale(-0.9375F, -0.9375F, 0.9375F);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        model.prepareMobModel(player, walkPos, walkSpeed, pt);
        model.setupAnim(player, walkPos, walkSpeed, age, netHeadYaw, headPitch);

        VertexConsumer vc = event.getMultiBufferSource().getBuffer(RenderType.entityTranslucent(player.getSkinTextureLocation()));
        model.renderToBuffer(poseStack, vc, event.getPackedLight(), OverlayTexture.NO_OVERLAY, 0.25F, 0.95F, 1.0F, 0.30F);
        poseStack.popPose();
    }

    // 3. Минималистичный киберпанк-HUD (визор, скорость, шкалы рывка и способностей, таймер клона)
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        GuiGraphics g = event.getGuiGraphics();
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();

        // Уголки кибер-визора, если надет шлем Ghostrunner
        boolean wearingVisor = mc.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.RUNNER_HELMET.get());
        if (wearingVisor) {
            int cyan = 0x8818E8FF;
            int len = 26;
            int pad = 8;
            // Верхние углы
            g.fill(pad, pad, pad + len, pad + 2, cyan);
            g.fill(pad, pad, pad + 2, pad + len, cyan);
            g.fill(w - pad - len, pad, w - pad, pad + 2, cyan);
            g.fill(w - pad - 2, pad, w - pad, pad + len, cyan);
            // Нижние углы
            g.fill(pad, h - pad - 2, pad + len, h - pad, cyan);
            g.fill(pad, h - pad - len, pad + 2, h - pad, cyan);
            g.fill(w - pad - len, h - pad - 2, w - pad, h - pad, cyan);
            g.fill(w - pad - 2, h - pad - len, w - pad, h - pad, cyan);
        }

        // Рамка Сенсорного буста или невидимости Голо-клона
        if (ClientRunnerState.sensoryBoostActive) {
            int edge = 10;
            int tint = 0x551090B8;
            g.fill(0, 0, w, edge, tint);
            g.fill(0, h - edge, w, h, tint);
            g.fill(0, edge, edge, h - edge, tint);
            g.fill(w - edge, edge, w, h - edge, tint);
        }

        if (!ClientRunnerState.unlocked) return;

        // Левый нижний блок киберпанк-HUD: скорость + статус-панель способностей
        int x = 12;
        int y = h - 78;
        int boxW = 132;
        int boxH = 66;

        g.fill(x, y, x + boxW, y + boxH, 0xA8080D14);
        g.renderOutline(x, y, boxW, boxH, 0xCC16D6F0);

        double speedBps = Math.hypot(mc.player.getX() - mc.player.xo, mc.player.getZ() - mc.player.zo) * 20.0;
        String modeTag = ClientRunnerState.hardcore ? " §c[HC]" : "";
        g.drawString(mc.font, String.format("§bSPD §f%.1f м/с%s", speedBps, modeTag), x + 6, y + 5, 0xFFFFFF);

        // Полоска Рывка [R]
        drawMiniBar(mc, g, x + 6, y + 18, boxW - 12, "R Рывок", ClientRunnerState.cdDash, RunnerActionC2SPacket.CD_DASH, 0xFF18E8FF);
        // Полоска Крюка [G]
        drawMiniBar(mc, g, x + 6, y + 29, boxW - 12, "G Крюк", ClientRunnerState.cdGrapple, RunnerActionC2SPacket.CD_GRAPPLE, 0xFFFF9828);
        // Полоска Клона [V]
        String cloneTitle = ClientRunnerState.localCloneInvisTicks > 0
                ? String.format("§bНЕВИД %.1fс", ClientRunnerState.localCloneInvisTicks / 20.0)
                : "V Клон";
        drawMiniBar(mc, g, x + 6, y + 40, boxW - 12, cloneTitle, ClientRunnerState.cdClone, RunnerActionC2SPacket.CD_CLONE, 0xFF56F0FF);
        // Всплеск [X] и Буря [B] в одну строку
        String surgeTxt = ClientRunnerState.cdSurge > 0
                ? String.format("§7X:%.1f", ClientRunnerState.cdSurge / 20.0) : "§bX:Вспл";
        String tempestTxt = ClientRunnerState.cdTempest > 0
                ? String.format("§7B:%.1f", ClientRunnerState.cdTempest / 20.0) : "§6B:Буря";
        g.drawString(mc.font, surgeTxt + " §8| " + tempestTxt, x + 6, y + 53, 0xFFFFFF);

        // Таймер невидимости клона по центру экрана (под прицелом)
        if (ClientRunnerState.localCloneInvisTicks > 0) {
            int cx = w / 2;
            int cy = h / 2 + 18;
            String t = String.format("§b[КЛОН АКТИВЕН — НЕВИДИМОСТЬ %.1fс]", ClientRunnerState.localCloneInvisTicks / 20.0);
            g.drawCenteredString(mc.font, t, cx, cy, 0xFFFFFF);
        }
    }

    private static void drawMiniBar(Minecraft mc, GuiGraphics g, int x, int y, int width,
                                    String label, int cd, int maxCd, int color) {
        int labelW = 58;
        int barX = x + labelW;
        int barW = width - labelW;
        float ready = cd <= 0 ? 1.0F : Mth.clamp(1.0F - (float) cd / Math.max(1, maxCd), 0.0F, 1.0F);

        g.drawString(mc.font, cd <= 0 ? "§f" + label : "§7" + label, x, y, 0xFFFFFF);
        g.fill(barX, y + 2, barX + barW, y + 7, 0xCC121A24);
        g.fill(barX, y + 2, barX + (int) (barW * ready), y + 7, color);
    }
}
