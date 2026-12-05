package com.ghostrunner.mod.client;

import com.ghostrunner.mod.GhostrunnerMod;
import com.ghostrunner.mod.entity.GhostCloneEntity;
import com.ghostrunner.mod.network.SpawnVfxS2CPacket;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Высококачественный 3D-рендерер объёмных кибер-эффектов способностей Ghostrunner:
 * - 3D-дуга неонового разреза Кибер-катаны (белое ядро + бирюзово-оранжевый ореол).
 * - 3D-гексагональный щит парирования и вспышка отражения снаряда.
 * - Объёмная летящая 3D-волна Всплеска (Surge).
 * - Тройные расширяющиеся ударные кольца и конус Бури (Tempest).
 * - Кибер-кольцо прорыва Рывка (Dash) и парящее кольцо Сенсорного буста.
 * - Голографический цилиндр сканирования при появлении Голо-клона и скан-кольцо на самом клоне.
 */
@Mod.EventBusSubscriber(modid = GhostrunnerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CyberVfxRenderer {

    private static class ActiveVfx {
        final int type;
        final Vec3 origin;
        final Vec3 dir;
        final float extra;
        final int maxAge;
        int age = 0;

        ActiveVfx(int type, Vec3 origin, Vec3 dir, float extra, int maxAge) {
            this.type = type;
            this.origin = origin;
            this.dir = dir.lengthSqr() > 0.0001 ? dir.normalize() : new Vec3(0, 0, 1);
            this.extra = extra;
            this.maxAge = maxAge;
        }
    }

    private static final List<ActiveVfx> ACTIVE = new ArrayList<>();

    public static void spawnVfx(int type, Vec3 pos, Vec3 dir, float extra) {
        int maxAge = switch (type) {
            case SpawnVfxS2CPacket.VFX_KATANA_SLASH -> 6;
            case SpawnVfxS2CPacket.VFX_PARRY_SHIELD -> 12;
            case SpawnVfxS2CPacket.VFX_PARRY_DEFLECT -> 8;
            case SpawnVfxS2CPacket.VFX_DASH_RING -> 9;
            case SpawnVfxS2CPacket.VFX_SURGE_WAVE -> 13;
            case SpawnVfxS2CPacket.VFX_TEMPEST_BLAST -> 12;
            case SpawnVfxS2CPacket.VFX_CLONE_DEPLOY -> 18;
            default -> 10;
        };
        ACTIVE.add(new ActiveVfx(type, pos, dir, extra, maxAge));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Iterator<ActiveVfx> it = ACTIVE.iterator();
        while (it.hasNext()) {
            ActiveVfx v = it.next();
            v.age++;
            if (v.age > v.maxAge) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ACTIVE.clear();
    }

    @SubscribeEvent
    public static void onRenderWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        boolean hasSensory = ClientRunnerState.sensoryBoostActive;
        List<GhostCloneEntity> clones = new ArrayList<>();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof GhostCloneEntity clone && clone.isAlive()) {
                clones.add(clone);
            }
        }

        if (ACTIVE.isEmpty() && !hasSensory && clones.isEmpty()) return;

        Vec3 camPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        float pt = event.getPartialTick();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        Matrix4f m = poseStack.last().pose();

        buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        // 1. Временные 3D-эффекты способностей
        for (ActiveVfx v : ACTIVE) {
            float progress = Mth.clamp((v.age + pt) / (float) v.maxAge, 0.0F, 1.0F);
            switch (v.type) {
                case SpawnVfxS2CPacket.VFX_KATANA_SLASH -> drawKatanaSlashArc(buf, m, v, progress);
                case SpawnVfxS2CPacket.VFX_PARRY_SHIELD -> drawParryHexShield(buf, m, v, progress);
                case SpawnVfxS2CPacket.VFX_PARRY_DEFLECT -> drawParryDeflectBurst(buf, m, v, progress);
                case SpawnVfxS2CPacket.VFX_DASH_RING -> drawDashRing(buf, m, v, progress);
                case SpawnVfxS2CPacket.VFX_SURGE_WAVE -> drawSurgeFlyingCrescent(buf, m, v, progress);
                case SpawnVfxS2CPacket.VFX_TEMPEST_BLAST -> drawTempestShockwave(buf, m, v, progress);
                case SpawnVfxS2CPacket.VFX_CLONE_DEPLOY -> drawCloneDeployScan(buf, m, v, progress);
                default -> {}
            }
        }

        // 2. Вращающееся энергетическое кольцо Сенсорного буста под игроком в воздухе
        if (hasSensory) {
            Vec3 pPos = mc.player.getPosition(pt).add(0, 0.08, 0);
            float time = (mc.player.tickCount + pt) * 0.25F;
            drawHorizontalRing(buf, m, pPos, 0.65F, 0.85F, 0.12F, 0.94F, 1.0F, 0.65F, 24, time);
            drawHorizontalRing(buf, m, pPos.add(0, 0.18, 0), 0.42F, 0.50F, 1.0F, 0.55F, 0.12F, 0.55F, 18, -time * 1.4F);
        }

        // 3. Постоянное голографическое скан-кольцо и вертикальные линии на каждом активном Голо-клоне
        for (GhostCloneEntity clone : clones) {
            double cx = Mth.lerp(pt, clone.xo, clone.getX());
            double cy = Mth.lerp(pt, clone.yo, clone.getY());
            double cz = Mth.lerp(pt, clone.zo, clone.getZ());
            float t = (clone.tickCount + pt) * 0.12F;
            float scanY = 0.95F + Mth.sin(t) * 0.88F;
            Vec3 ringCenter = new Vec3(cx, cy + scanY, cz);

            drawHorizontalRing(buf, m, ringCenter, 0.42F, 0.54F, 0.10F, 0.96F, 1.0F, 0.62F, 20, t);
            drawHorizontalRing(buf, m, new Vec3(cx, cy + 0.04, cz), 0.35F, 0.56F, 0.10F, 0.90F, 1.0F, 0.42F, 20, -t * 0.5F);
        }

        tess.end();

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    // 3D изогнутая неоновая дуга разреза Кибер-катаны
    private static void drawKatanaSlashArc(BufferBuilder buf, Matrix4f m, ActiveVfx v, float p) {
        float fade = (1.0F - p) * (1.0F - p);
        Vec3 forward = v.dir;
        Vec3 right = safeRight(forward);
        Vec3 up = right.cross(forward).normalize();

        // Наклон плоскости удара (чередуется диагонально)
        float tilt = v.extra;
        Vec3 tiltedRight = right.scale(Mth.cos(tilt)).add(up.scale(Mth.sin(tilt))).normalize();

        int segs = 16;
        double outerR = 1.95 + p * 0.45;
        double innerR = outerR - (0.48 * (1.0 - p * 0.45));
        double coreInnerR = outerR - (0.16 * (1.0 - p * 0.35));

        double arcSpan = Math.PI * 0.92;
        double startA = -arcSpan * 0.5;

        for (int i = 0; i < segs; i++) {
            double f1 = (double) i / segs;
            double f2 = (double) (i + 1) / segs;
            double a1 = startA + arcSpan * f1;
            double a2 = startA + arcSpan * f2;

            float tipFade1 = Mth.sin((float) (f1 * Math.PI));
            float tipFade2 = Mth.sin((float) (f2 * Math.PI));

            Vec3 d1 = forward.scale(Math.cos(a1)).add(tiltedRight.scale(Math.sin(a1)));
            Vec3 d2 = forward.scale(Math.cos(a2)).add(tiltedRight.scale(Math.sin(a2)));

            // Внешняя неоновая бирюзовая лента
            Vec3 o1 = v.origin.add(d1.scale(outerR));
            Vec3 o2 = v.origin.add(d2.scale(outerR));
            Vec3 i1 = v.origin.add(d1.scale(innerR));
            Vec3 i2 = v.origin.add(d2.scale(innerR));

            quad(buf, m, i1, i2, o2, o1,
                    0.12F, 0.94F, 1.00F, 0.05F * fade,
                    0.12F, 0.94F, 1.00F, 0.80F * fade * Math.max(tipFade1, tipFade2));

            // Ярко-белое раскалённое лезвие на внешнем краю
            Vec3 c1 = v.origin.add(d1.scale(coreInnerR));
            Vec3 c2 = v.origin.add(d2.scale(coreInnerR));
            quad(buf, m, c1, c2, o2, o1,
                    0.85F, 1.00F, 1.00F, 0.92F * fade * tipFade1,
                    1.00F, 1.00F, 1.00F, 0.95F * fade * tipFade2);
        }
    }

    // 3D гексагональный энергетический щит парирования
    private static void drawParryHexShield(BufferBuilder buf, Matrix4f m, ActiveVfx v, float p) {
        float fade = 1.0F - p;
        Vec3 forward = v.dir;
        Vec3 right = safeRight(forward);
        Vec3 up = right.cross(forward).normalize();

        float outerR = 0.65F + p * 0.48F;
        float innerR = outerR * 0.72F;
        int sides = 6;

        for (int i = 0; i < sides; i++) {
            double a1 = (2.0 * Math.PI * i / sides) + p * 0.5;
            double a2 = (2.0 * Math.PI * (i + 1) / sides) + p * 0.5;
            Vec3 d1 = right.scale(Math.cos(a1)).add(up.scale(Math.sin(a1)));
            Vec3 d2 = right.scale(Math.cos(a2)).add(up.scale(Math.sin(a2)));

            Vec3 p1 = v.origin.add(d1.scale(innerR));
            Vec3 p2 = v.origin.add(d2.scale(innerR));
            Vec3 p3 = v.origin.add(d2.scale(outerR));
            Vec3 p4 = v.origin.add(d1.scale(outerR));

            quad(buf, m, p1, p2, p3, p4,
                    0.15F, 0.92F, 1.0F, 0.18F * fade,
                    0.45F, 0.98F, 1.0F, 0.85F * fade);
        }
    }

    // Яркая оранжево-бирюзовая вспышка при успешном парировании снаряда/удара
    private static void drawParryDeflectBurst(BufferBuilder buf, Matrix4f m, ActiveVfx v, float p) {
        float fade = (1.0F - p) * (1.0F - p);
        Vec3 right = safeRight(v.dir);
        Vec3 up = right.cross(v.dir).normalize();

        float rOut = 0.35F + p * 1.45F;
        float rIn = rOut * 0.55F;
        int sides = 16;
        for (int i = 0; i < sides; i++) {
            double a1 = 2.0 * Math.PI * i / sides;
            double a2 = 2.0 * Math.PI * (i + 1) / sides;
            Vec3 d1 = right.scale(Math.cos(a1)).add(up.scale(Math.sin(a1)));
            Vec3 d2 = right.scale(Math.cos(a2)).add(up.scale(Math.sin(a2)));

            quad(buf, m,
                    v.origin.add(d1.scale(rIn)), v.origin.add(d2.scale(rIn)),
                    v.origin.add(d2.scale(rOut)), v.origin.add(d1.scale(rOut)),
                    1.0F, 0.62F, 0.18F, 0.95F * fade,
                    0.20F, 0.95F, 1.0F, 0.85F * fade);
        }
    }

    // Кольцо прорыва скорости при Рывке (Dash)
    private static void drawDashRing(BufferBuilder buf, Matrix4f m, ActiveVfx v, float p) {
        float fade = 1.0F - p;
        Vec3 right = safeRight(v.dir);
        Vec3 up = right.cross(v.dir).normalize();

        float rOut = 0.45F + p * 1.25F;
        float rIn = rOut - 0.24F * fade;
        int sides = 20;
        for (int i = 0; i < sides; i++) {
            double a1 = 2.0 * Math.PI * i / sides;
            double a2 = 2.0 * Math.PI * (i + 1) / sides;
            Vec3 d1 = right.scale(Math.cos(a1)).add(up.scale(Math.sin(a1)));
            Vec3 d2 = right.scale(Math.cos(a2)).add(up.scale(Math.sin(a2)));

            quad(buf, m,
                    v.origin.add(d1.scale(rIn)), v.origin.add(d2.scale(rIn)),
                    v.origin.add(d2.scale(rOut)), v.origin.add(d1.scale(rOut)),
                    0.12F, 0.92F, 1.0F, 0.78F * fade,
                    0.85F, 1.00F, 1.0F, 0.90F * fade);
        }
    }

    // Летящая объёмная 3D-волна Всплеска (Surge) — полумесяц 3.6 блока шириной
    private static void drawSurgeFlyingCrescent(BufferBuilder buf, Matrix4f m, ActiveVfx v, float p) {
        float fade = p < 0.75F ? 1.0F : (1.0F - (p - 0.75F) / 0.25F);
        double travel = p * 27.5;
        Vec3 center = v.origin.add(v.dir.scale(travel));
        Vec3 right = safeRight(v.dir);
        Vec3 up = right.cross(v.dir).normalize();

        int segs = 16;
        double halfWidth = 1.85;
        for (int i = 0; i < segs; i++) {
            double f1 = ((double) i / segs) * 2.0 - 1.0;       // -1..1
            double f2 = ((double) (i + 1) / segs) * 2.0 - 1.0;

            double curve1 = (1.0 - f1 * f1) * 1.15;
            double curve2 = (1.0 - f2 * f2) * 1.15;
            double trailLen1 = (1.0 - f1 * f1 * 0.7) * 1.35;
            double trailLen2 = (1.0 - f2 * f2 * 0.7) * 1.35;
            double thick1 = (1.0 - f1 * f1 * 0.65) * 0.16;
            double thick2 = (1.0 - f2 * f2 * 0.65) * 0.16;

            Vec3 front1 = center.add(right.scale(f1 * halfWidth)).add(v.dir.scale(curve1));
            Vec3 front2 = center.add(right.scale(f2 * halfWidth)).add(v.dir.scale(curve2));
            Vec3 back1 = front1.subtract(v.dir.scale(trailLen1));
            Vec3 back2 = front2.subtract(v.dir.scale(trailLen2));

            // Горизонтальное лезвие волны (бирюзовый шлейф + белая режущая кромка)
            quad(buf, m, back1, back2, front2, front1,
                    0.08F, 0.78F, 1.0F, 0.12F * fade,
                    0.90F, 1.00F, 1.0F, 0.96F * fade);

            // Вертикальный объём волны (чтобы было видно и сбоку, и сверху)
            quad(buf, m,
                    front1.add(up.scale(-thick1)), front2.add(up.scale(-thick2)),
                    front2.add(up.scale(thick2)), front1.add(up.scale(thick1)),
                    0.18F, 0.95F, 1.0F, 0.85F * fade,
                    1.00F, 0.60F, 0.18F, 0.85F * fade);
        }
    }

    // Тройные расширяющиеся ударные 3D-кольца и волна Бури (Tempest)
    private static void drawTempestShockwave(BufferBuilder buf, Matrix4f m, ActiveVfx v, float p) {
        float fade = (1.0F - p) * (1.0F - p);
        Vec3 right = safeRight(v.dir);
        Vec3 up = right.cross(v.dir).normalize();

        for (int ring = 0; ring < 3; ring++) {
            float rp = Mth.clamp(p * 1.15F - ring * 0.12F, 0.0F, 1.0F);
            if (rp <= 0.01F) continue;

            Vec3 center = v.origin.add(v.dir.scale(rp * 9.5));
            float rOut = 0.65F + rp * (2.6F + ring * 0.55F);
            float rIn = rOut - 0.36F * (1.0F - rp * 0.5F);
            int sides = 24;
            for (int i = 0; i < sides; i++) {
                double a1 = 2.0 * Math.PI * i / sides;
                double a2 = 2.0 * Math.PI * (i + 1) / sides;
                Vec3 d1 = right.scale(Math.cos(a1)).add(up.scale(Math.sin(a1)));
                Vec3 d2 = right.scale(Math.cos(a2)).add(up.scale(Math.sin(a2)));

                float cr = (ring == 1) ? 1.0F : 0.14F;
                float cg = (ring == 1) ? 0.58F : 0.92F;
                float cb = (ring == 1) ? 0.16F : 1.00F;

                quad(buf, m,
                        center.add(d1.scale(rIn)), center.add(d2.scale(rIn)),
                        center.add(d2.scale(rOut)), center.add(d1.scale(rOut)),
                        cr, cg, cb, 0.25F * fade,
                        0.92F, 1.0F, 1.0F, 0.88F * fade);
            }
        }
    }

    // Расширяющийся 3D голографический цилиндр сканирования при активации Голо-клона
    private static void drawCloneDeployScan(BufferBuilder buf, Matrix4f m, ActiveVfx v, float p) {
        float fade = 1.0F - p;
        float radius = 0.45F + p * 1.45F;
        float height = 2.15F;
        int sides = 20;

        for (int i = 0; i < sides; i++) {
            double a1 = 2.0 * Math.PI * i / sides + p * 1.5;
            double a2 = 2.0 * Math.PI * (i + 1) / sides + p * 1.5;
            Vec3 b1 = v.origin.add(Math.cos(a1) * radius, 0.05, Math.sin(a1) * radius);
            Vec3 b2 = v.origin.add(Math.cos(a2) * radius, 0.05, Math.sin(a2) * radius);
            Vec3 t1 = b1.add(0, height, 0);
            Vec3 t2 = b2.add(0, height, 0);

            quad(buf, m, b1, b2, t2, t1,
                    0.10F, 0.94F, 1.0F, 0.48F * fade,
                    0.10F, 0.94F, 1.0F, 0.04F * fade);
        }

        // Поднимающееся яркое кольцо сканера
        Vec3 scanPos = v.origin.add(0, p * height, 0);
        drawHorizontalRing(buf, m, scanPos, radius * 0.85F, radius * 1.08F, 0.75F, 1.0F, 1.0F, 0.88F * fade, 24, p * 3.0F);
    }

    private static void drawHorizontalRing(BufferBuilder buf, Matrix4f m, Vec3 center,
                                           float rIn, float rOut,
                                           float r, float g, float b, float a,
                                           int segs, float rot) {
        for (int i = 0; i < segs; i++) {
            double a1 = (2.0 * Math.PI * i / segs) + rot;
            double a2 = (2.0 * Math.PI * (i + 1) / segs) + rot;
            Vec3 p1 = center.add(Math.cos(a1) * rIn, 0, Math.sin(a1) * rIn);
            Vec3 p2 = center.add(Math.cos(a2) * rIn, 0, Math.sin(a2) * rIn);
            Vec3 p3 = center.add(Math.cos(a2) * rOut, 0, Math.sin(a2) * rOut);
            Vec3 p4 = center.add(Math.cos(a1) * rOut, 0, Math.sin(a1) * rOut);

            quad(buf, m, p1, p2, p3, p4, r, g, b, a * 0.45F, r, g, b, a);
        }
    }

    private static Vec3 safeRight(Vec3 dir) {
        Vec3 r = dir.cross(new Vec3(0, 1, 0));
        return r.lengthSqr() < 0.001 ? new Vec3(1, 0, 0) : r.normalize();
    }

    private static void quad(BufferBuilder buf, Matrix4f m,
                             Vec3 p1, Vec3 p2, Vec3 p3, Vec3 p4,
                             float r1, float g1, float b1, float a1,
                             float r2, float g2, float b2, float a2) {
        buf.vertex(m, (float) p1.x, (float) p1.y, (float) p1.z).color(r1, g1, b1, a1).endVertex();
        buf.vertex(m, (float) p2.x, (float) p2.y, (float) p2.z).color(r1, g1, b1, a1).endVertex();
        buf.vertex(m, (float) p3.x, (float) p3.y, (float) p3.z).color(r2, g2, b2, a2).endVertex();
        buf.vertex(m, (float) p4.x, (float) p4.y, (float) p4.z).color(r2, g2, b2, a2).endVertex();
    }
}
