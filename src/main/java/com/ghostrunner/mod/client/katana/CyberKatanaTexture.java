package com.ghostrunner.mod.client.katana;

import com.ghostrunner.mod.GhostrunnerMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Random;

/**
 * 128x128 процедурная текстура 3D Кибер-катаны Джека:
 * тёмная кованая кибер-сталь, карбоновый обух, ромбовидная оплётка рукояти цука с бордовым
 * подслоем, латунно-оранжевая цуба, медные контакты и раскалённая неоновая кромка клинка.
 */
public class CyberKatanaTexture {
    public static final ResourceLocation BASE_TEXTURE =
            new ResourceLocation(GhostrunnerMod.MOD_ID, "cyber_katana_base");
    public static final ResourceLocation GLOW_TEXTURE =
            new ResourceLocation(GhostrunnerMod.MOD_ID, "cyber_katana_glow");

    private static boolean registered = false;

    public static ResourceLocation getBaseLocation() {
        ensureRegistered();
        return BASE_TEXTURE;
    }

    public static ResourceLocation getGlowLocation() {
        ensureRegistered();
        return GLOW_TEXTURE;
    }

    public static void ensureRegistered() {
        if (registered) return;
        registered = true;

        NativeImage base = new NativeImage(128, 128, true);
        Random rng = new Random(991177L);

        // Зона 1 (0..63, 0..63): Тёмная шлифованная кибер-сталь клинка (обух + голомень)
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int grind = (int) (Math.sin(y * 0.45 + x * 0.12) * 10);
                int glint = (rng.nextInt(70) == 0) ? 32 : 0;
                int v = clamp(62 + grind + glint + rng.nextInt(9) - 4, 28, 126);
                base.setPixelRGBA(x, y, abgr(v, clamp(v + 5, 0, 255), clamp(v + 14, 0, 255), 255));
            }
        }

        // Зона 2 (64..127, 0..63): Светлая бритвенная сталь лезвия (якиба)
        for (int y = 0; y < 64; y++) {
            for (int x = 64; x < 128; x++) {
                int wave = (int) (Math.sin(y * 0.35) * 14);
                int v = clamp(184 + wave + rng.nextInt(9) - 4, 140, 238);
                base.setPixelRGBA(x, y, abgr(v, clamp(v + 10, 0, 255), clamp(v + 20, 0, 255), 255));
            }
        }

        // Зона 3 (0..63, 64..127): Ромбовидная оплётка рукояти цука (чёрный шнур + бордовая кожа самэгава)
        for (int y = 64; y < 128; y++) {
            for (int x = 0; x < 64; x++) {
                int ly = y - 64;
                boolean diamond = ((x + ly) % 8 < 3) || ((x - ly + 64) % 8 < 3);
                if (diamond) {
                    int v = clamp(24 + rng.nextInt(7) - 3, 12, 38);
                    base.setPixelRGBA(x, y, abgr(v, v + 1, v + 3, 255));
                } else {
                    int r = clamp(118 + rng.nextInt(15) - 7, 82, 152);
                    int g = clamp(20 + rng.nextInt(7) - 3, 10, 34);
                    int b = clamp(28 + rng.nextInt(7) - 3, 16, 44);
                    base.setPixelRGBA(x, y, abgr(r, g, b, 255));
                }
            }
        }

        // Зона 4 (64..95, 64..127): Тёмная титаново-оранжевая цуба и фурнитура
        for (int y = 64; y < 128; y++) {
            for (int x = 64; x < 96; x++) {
                int sheen = (int) (Math.sin((x + y) * 0.3) * 18);
                int r = clamp(216 + sheen, 155, 255);
                int g = clamp(112 + sheen / 2, 65, 165);
                int b = clamp(28 + sheen / 3, 12, 60);
                base.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 5 (96..127, 64..127): Карбоновый кожух энергоблока гарды
        for (int y = 64; y < 128; y++) {
            for (int x = 96; x < 128; x++) {
                int weave = (((x / 2) + (y / 2)) % 2 == 0) ? 7 : -6;
                int v = clamp(26 + weave + rng.nextInt(5) - 2, 12, 42);
                base.setPixelRGBA(x, y, abgr(v, v + 2, v + 6, 255));
            }
        }

        Minecraft.getInstance().getTextureManager().register(BASE_TEXTURE, new DynamicTexture(base));

        // Эмиссивная светящаяся текстура неоновой кромки и энергопроводника (рендерится с FULL_BRIGHT)
        NativeImage glow = new NativeImage(64, 64, true);
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                if (x < 32) {
                    // Левая половина: раскалённая бело-бирюзовая плазменная кромка
                    int pulse = (int) (Math.sin(y * 0.4) * 18);
                    int r = clamp(120 + pulse, 70, 215);
                    int g = clamp(242 + pulse / 2, 210, 255);
                    int b = 255;
                    glow.setPixelRGBA(x, y, abgr(r, g, b, 235));
                } else {
                    // Правая половина: огненно-оранжевые индикаторы энергоядра катаны
                    int pulse = (int) (Math.sin(y * 0.5) * 20);
                    int r = 255;
                    int g = clamp(150 + pulse, 100, 215);
                    int b = clamp(36 + pulse / 2, 18, 80);
                    glow.setPixelRGBA(x, y, abgr(r, g, b, 240));
                }
            }
        }
        Minecraft.getInstance().getTextureManager().register(GLOW_TEXTURE, new DynamicTexture(glow));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int abgr(int r, int g, int b, int a) {
        return ((a & 0xFF) << 24) | ((b & 0xFF) << 16) | ((g & 0xFF) << 8) | (r & 0xFF);
    }
}
