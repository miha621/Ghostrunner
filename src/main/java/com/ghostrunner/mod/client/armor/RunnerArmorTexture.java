package com.ghostrunner.mod.client.armor;

import com.ghostrunner.mod.GhostrunnerMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Random;

/**
 * 256x256 текстурный атлас кибер-экзокостюма Ghostrunner:
 * матовый чёрный карбон, титановые пластины, неоновый бирюзовый визор/энерголинии
 * и яркие оранжевые индустриальные акценты.
 */
public class RunnerArmorTexture {
    public static final ResourceLocation TEXTURE_LOCATION =
            new ResourceLocation(GhostrunnerMod.MOD_ID, "runner_armor_dynamic");

    private static boolean registered = false;

    public static ResourceLocation getLocation() {
        ensureRegistered();
        return TEXTURE_LOCATION;
    }

    public static void ensureRegistered() {
        if (registered) return;
        registered = true;

        NativeImage img = new NativeImage(256, 256, true);
        Random rng = new Random(2077001L);

        // Зона 1 (0..63, 0..63): Чёрный карбон с диагональной сеткой волокон
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int weave = (((x / 2) + (y / 2)) % 2 == 0) ? 6 : -5;
                int n = rng.nextInt(5) - 2;
                int r = clamp(22 + weave + n, 10, 40);
                int g = clamp(25 + weave + n, 12, 44);
                int b = clamp(32 + weave + n, 15, 52);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 2 (64..127, 0..63): Матовый тактический титан (пластины брони)
        for (int y = 0; y < 64; y++) {
            for (int x = 64; x < 128; x++) {
                int brush = (int) (Math.sin(x * 0.35 + y * 0.06) * 7);
                int scratch = (rng.nextInt(80) == 0) ? 24 : 0;
                int v = clamp(56 + brush + scratch + rng.nextInt(7) - 3, 28, 102);
                img.setPixelRGBA(x, y, abgr(v, clamp(v + 4, 0, 255), clamp(v + 12, 0, 255), 255));
            }
        }

        // Зона 3 (128..191, 0..63): Яркий неоновый бирюзовый (визор, энергоядро, полосы)
        for (int y = 0; y < 64; y++) {
            for (int x = 128; x < 192; x++) {
                int scan = (y % 3 == 0) ? 20 : -10;
                int r = clamp(24 + scan, 10, 120);
                int g = clamp(224 + scan, 175, 255);
                int b = clamp(245 + scan, 200, 255);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 4 (192..255, 0..63): Индустриальный кибер-оранжевый акцент
        for (int y = 0; y < 64; y++) {
            for (int x = 192; x < 256; x++) {
                int stripe = ((x + y) % 6 < 3) ? 14 : -10;
                int r = clamp(232 + stripe, 180, 255);
                int g = clamp(102 + stripe, 64, 150);
                int b = clamp(22 + stripe / 2, 10, 50);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Нижняя часть: тёмный синтетический подкостюм и светлый металл сервоприводов
        for (int y = 64; y < 256; y++) {
            for (int x = 0; x < 128; x++) {
                int rib = (y % 4 == 0) ? -5 : 4;
                int v = clamp(18 + rib + rng.nextInt(5) - 2, 8, 34);
                img.setPixelRGBA(x, y, abgr(v, v + 1, v + 4, 255));
            }
            for (int x = 128; x < 256; x++) {
                int v = clamp(128 + (x % 4 == 0 ? 12 : -8) + rng.nextInt(7) - 3, 90, 175);
                img.setPixelRGBA(x, y, abgr(v, v + 4, clamp(v + 10, 0, 255), 255));
            }
        }

        Minecraft.getInstance().getTextureManager().register(TEXTURE_LOCATION, new DynamicTexture(img));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int abgr(int r, int g, int b, int a) {
        return ((a & 0xFF) << 24) | ((b & 0xFF) << 16) | ((g & 0xFF) << 8) | (r & 0xFF);
    }
}
