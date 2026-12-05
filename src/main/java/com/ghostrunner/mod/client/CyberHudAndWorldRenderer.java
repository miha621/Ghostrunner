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

    // 1. Объёмный многослойный энергетический трос Крюка-кошки (ядро + оболочка + кольцо захвата)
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
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        Matrix4f m = poseStack.last().pose();

        buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (Map.Entry<Integer, Vec3> entry : ClientRunnerState.ACTIVE_GRAPPLES.entrySet()) {
            if (!(mc.level.getEntity(entry.getKey()) instanceof Player p)) continue;
            Vec3 start = p.getPosition(pt).add(0, 1.15, 0);
            Vec3 end = entry.getValue();
            Vec3 axis = end.subtract(start);
            if (axis.lengthSqr() < 0.01) continue;
            Vec3 dir = axis.normalize();
            Vec3 side1 = dir.cross(new Vec3(0, 1, 0));
            if (side1.lengthSqr() < 0.001) side1 = new Vec3(1, 0, 0);
            else side1 = side1.normalize();
            Vec3 side2 = dir.cross(side1).normalize();

            // Белое плазменное ядро троса (крест из 2 плоскостей)
            drawBeamRibbon(buf, m, start, end, side1.scale(0.032), 0.92F, 1.0F, 1.0F, 0.96F);
            drawBeamRibbon(buf, m, start, end, side2.scale(0.032), 0.92F, 1.0F, 1.0F, 0.96F);

            // Внешняя бирюзовая оболочка троса
            drawBeamRibbon(buf, m, start, end, side1.scale(0.095), 0.12F, 0.92F, 1.0F, 0.42F);
            drawBeamRibbon(buf, m, start, end, side2.scale(0.095), 0.12F, 0.92F, 1.0F, 0.42F);

            // Вращающееся оранжевое кольцо захвата на точке крепления крюка
            float time = (p.tickCount + pt) * 0.25F;
            int segs = 16;
            for (int i = 0; i < segs; i++) {
                double a1 = (2.0 * Math.PI * i / segs) + time;
                double a2 = (2.0 * Math.PI * (i + 1) / segs) + time;
                Vec3 r1 = side1.scale(Math.cos(a1)).add(side2.scale(Math.sin(a1)));
                Vec3 r2 = side1.scale(Math.cos(a2)).add(side2.scale(Math.sin(a2)));
                Vec3 p1 = end.add(r1.scale(0.24));
                Vec3 p2 = end.add(r2.scale(0.24));
                Vec3 p3 = end.add(r2.scale(0.38));
                Vec3 p4 = end.add(r1.scale(0.38));
                buf.vertex(m, (float) p1.x, (float) p1.y, (float) p1.z).color(1.0F, 0.58F, 0.14F, 0.95F).endVertex();
                buf.vertex(m, (float) p2.x, (float) p2.y, (float) p2.z).color(1.0F, 0.58F, 0.14F, 0.95F).endVertex();
                buf.vertex(m, (float) p3.x, (float) p3.y, (float) p3.z).color(0.20F, 0.95F, 1.0F, 0.85F).endVertex();
                buf.vertex(m, (float) p4.x, (float) p4.y, (float) p4.z).color(0.20F, 0.95F, 1.0F, 0.85F).endVertex();
            }
        }
        tess.end();

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    private static void drawBeamRibbon(BufferBuilder buf, Matrix4f m, Vec3 start, Vec3 end, Vec3 offset,
                                       float r, float g, float b, float a) {
        Vec3 a1 = start.subtract(offset);
        Vec3 a2 = start.add(offset);
        Vec3 b1 = end.add(offset);
        Vec3 b2 = end.subtract(offset);
        buf.vertex(m, (float) a1.x, (float) a1.y, (float) a1.z).color(r, g, b, a).endVertex();
        buf.vertex(m, (float) a2.x, (float) a2.y, (float) a2.z).color(r, g, b, a).endVertex();
        buf.vertex(m, (float) b1.x, (float) b1.y, (float) b1.z).color(r, g, b, a).endVertex();
        buf.vertex(m, (float) b2.x, (float) b2.y, (float) b2.z).color(r, g, b, a).endVertex();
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

    // 3. Киберпанк-HUD + динамические линии скорости (Speed Lines) + виньетка Сенсорного буста
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        GuiGraphics g = event.getGuiGraphics();
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();

        // Кибер-линии скорости по краям экрана при Рывке, Подкате, Крюке и Беге по стене
        boolean highSpeedAction = ClientRunnerState.dashFovTicks > 0
                || ClientRunnerState.isSliding
                || ClientRunnerState.wallrunSide != 0
                || ClientRunnerState.ACTIVE_GRAPPLES.containsKey(mc.player.getId());
        if (highSpeedAction) {
            renderSpeedLines(g, w, h, mc.player.tickCount + event.getPartialTick());
        }

        // Уголки кибер-визора, если надет шлем Ghostrunner
        boolean wearingVisor = mc.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.RUNNER_HELMET.get());
        if (wearingVisor) {
            int cyan = 0x8818E8FF;
            int orange = 0x88FF8C24;
            int len = 28;
            int pad = 8;
            g.fill(pad, pad, pad + len, pad + 2, cyan);
            g.fill(pad, pad, pad + 2, pad + len, cyan);
            g.fill(w - pad - len, pad, w - pad, pad + 2, cyan);
            g.fill(w - pad - 2, pad, w - pad, pad + len, cyan);
            g.fill(pad, h - pad - 2, pad + len, h - pad, orange);
            g.fill(pad, h - pad - len, pad + 2, h - pad, orange);
            g.fill(w - pad - len, h - pad - 2, w - pad, h - pad, orange);
            g.fill(w - pad - 2, h - pad - len, w - pad, h - pad, orange);
        }

        // Холодный неоновый кибер-эффект Сенсорного буста
        if (ClientRunnerState.sensoryBoostActive) {
            int edge = 12;
            int tint = 0x66109AC4;
            g.fill(0, 0, w, h, 0x1A0B4862);
            g.fill(0, 0, w, edge, tint);
            g.fill(0, h - edge, w, h, tint);
            g.fill(0, edge, edge, h - edge, tint);
            g.fill(w - edge, edge, w, h - edge, tint);
        }

        if (!ClientRunnerState.unlocked) return;

        // Левый нижний блок киберпанк-HUD
        int x = 12;
        int y = h - 78;
        int boxW = 136;
        int boxH = 66;

        g.fill(x, y, x + boxW, y + boxH, 0xB4070C14);
        g.renderOutline(x, y, boxW, boxH, 0xCC16D6F0);

        double speedBps = Math.hypot(mc.player.getX() - mc.player.xo, mc.player.getZ() - mc.player.zo) * 20.0;
        String modeTag = ClientRunnerState.hardcore ? " §c[HC]" : "";
        g.drawString(mc.font, String.format("§bSPD §f%.1f м/с%s", speedBps, modeTag), x + 6, y + 5, 0xFFFFFF);

        drawMiniBar(mc, g, x + 6, y + 18, boxW - 12, "R Рывок", ClientRunnerState.cdDash, RunnerActionC2SPacket.CD_DASH, 0xFF18E8FF);
        drawMiniBar(mc, g, x + 6, y + 29, boxW - 12, "G Крюк", ClientRunnerState.cdGrapple, RunnerActionC2SPacket.CD_GRAPPLE, 0xFFFF9828);
        String cloneTitle = ClientRunnerState.localCloneInvisTicks > 0
                ? String.format("§bНЕВИД %.1fс", ClientRunnerState.localCloneInvisTicks / 20.0)
                : "V Клон";
        drawMiniBar(mc, g, x + 6, y + 40, boxW - 12, cloneTitle, ClientRunnerState.cdClone, RunnerActionC2SPacket.CD_CLONE, 0xFF56F0FF);

        String surgeTxt = ClientRunnerState.cdSurge > 0
                ? String.format("§7X:%.1f", ClientRunnerState.cdSurge / 20.0) : "§bX:Вспл";
        String tempestTxt = ClientRunnerState.cdTempest > 0
                ? String.format("§7B:%.1f", ClientRunnerState.cdTempest / 20.0) : "§6B:Буря";
        g.drawString(mc.font, surgeTxt + " §8| " + tempestTxt, x + 6, y + 53, 0xFFFFFF);

        if (ClientRunnerState.localCloneInvisTicks > 0) {
            int cx = w / 2;
            int cy = h / 2 + 18;
            String t = String.format("§b[КЛОН АКТИВЕН — НЕВИДИМОСТЬ %.1fс]", ClientRunnerState.localCloneInvisTicks / 20.0);
            g.drawCenteredString(mc.font, t, cx, cy, 0xFFFFFF);
        }
    }

    private static void renderSpeedLines(GuiGraphics g, int w, int h, float time) {
        int lines = 12;
        for (int i = 0; i < lines; i++) {
            float phase = (time * 0.45F + i * 1.73F) % 1.0F;
            int yPos = (int) ((i + 0.5F) * h / lines);
            int len = 16 + (int) (phase * 34);
            int alpha = (int) ((1.0F - phase) * 140.0F);
            int color = (alpha << 24) | ((i % 3 == 0) ? 0xFF9828 : 0x20ECFF);

            g.fill(0, yPos, len, yPos + 2, color);
            g.fill(w - len, yPos, w, yPos + 2, color);
        }
    }

    private static void drawMiniBar(Minecraft mc, GuiGraphics g, int x, int y, int width,
                                    String label, int cd, int maxCd, int color) {
        int labelW = 60;
        int barX = x + labelW;
        int barW = width - labelW;
        float ready = cd <= 0 ? 1.0F : Mth.clamp(1.0F - (float) cd / Math.max(1, maxCd), 0.0F, 1.0F);

        g.drawString(mc.font, cd <= 0 ? "§f" + label : "§7" + label, x, y, 0xFFFFFF);
        g.fill(barX, y + 2, barX + barW, y + 7, 0xCC121A24);
        g.fill(barX, y + 2, barX + (int) (barW * ready), y + 7, color);
    }
}
