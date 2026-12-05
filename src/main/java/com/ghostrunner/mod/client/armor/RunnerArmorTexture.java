package com.ghostrunner.mod.client.armor;

import com.ghostrunner.mod.GhostrunnerMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Random;

/**
 * 256x256 высокодетализированный текстурный атлас кибер-экзокостюма Ghostrunner:
 * 10 специализированных зон материалов (матовый карбон, воронёный титан, рифлёный баллистический
 * подкостюм, раскалённый неон, кибер-оранжевый, гидравлический хром, тактический харнесс,
 * вентиляционные решётки, магнитная подошва и медные энергокатушки).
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
        Random rng = new Random(2077889L);

        // Зона 1 (0..63, 0..63): Тёмный матовый карбон с диагональной микросеткой волокон
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int weave = (((x / 2) + (y / 2)) % 2 == 0) ? 7 : -6;
                int ridge = ((x + y) % 8 == 0) ? 4 : 0;
                int n = rng.nextInt(5) - 2;
                int r = clamp(18 + weave + ridge + n, 8, 38);
                int g = clamp(21 + weave + ridge + n, 10, 42);
                int b = clamp(28 + weave + ridge + n, 13, 52);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 2 (64..127, 0..63): Шлифованный тёмный титан со следами боя и фасками
        for (int y = 0; y < 64; y++) {
            for (int x = 64; x < 128; x++) {
                int lx = x - 64;
                int brush = (int) (Math.sin(lx * 0.35 + y * 0.08) * 8);
                int scratch = (rng.nextInt(65) == 0) ? 28 : 0;
                int panelSeam = (lx % 16 == 0 || y % 16 == 0) ? -14 : 0;
                int v = clamp(54 + brush + scratch + panelSeam + rng.nextInt(7) - 3, 22, 112);
                img.setPixelRGBA(x, y, abgr(v, clamp(v + 4, 0, 255), clamp(v + 12, 0, 255), 255));
            }
        }

        // Зона 3 (128..191, 0..63): Рифлёный синтетический баллистический подкостюм (кевлар)
        for (int y = 0; y < 64; y++) {
            for (int x = 128; x < 192; x++) {
                int lx = x - 128;
                boolean stitch = ((lx + y) % 6 == 0) || ((lx - y + 64) % 6 == 0);
                int pad = stitch ? -10 : 5;
                int rib = (y % 3 == 0) ? -4 : 3;
                int n = rng.nextInt(5) - 2;
                int r = clamp(26 + pad + rib + n, 9, 44);
                int g = clamp(28 + pad + rib + n, 10, 46);
                int b = clamp(35 + pad + rib + n, 13, 55);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 4 (192..255, 0..63): Яркий неоновый бирюзовый (визор, позвоночник, энерголинии)
        for (int y = 0; y < 64; y++) {
            for (int x = 192; x < 256; x++) {
                int scan = (y % 3 == 0) ? 24 : -8;
                int pulse = (int) (Math.sin(x * 0.25) * 14);
                int r = clamp(36 + scan + pulse / 2, 14, 175);
                int g = clamp(232 + scan, 185, 255);
                int b = clamp(250 + scan / 2, 210, 255);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 5 (0..63, 64..127): Индустриальный кибер-оранжевый акцент и маркировка
        for (int y = 64; y < 128; y++) {
            for (int x = 0; x < 64; x++) {
                int stripe = ((x + y) % 6 < 3) ? 14 : -12;
                int r = clamp(235 + stripe, 180, 255);
                int g = clamp(98 + stripe, 58, 152);
                int b = clamp(18 + stripe / 3, 8, 48);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 6 (64..127, 64..127): Полированный металл поршней и сервоприводов
        for (int y = 64; y < 128; y++) {
            for (int x = 64; x < 128; x++) {
                int sheen = (int) (Math.sin(x * 0.45) * 24);
                int v = clamp(148 + sheen + rng.nextInt(9) - 4, 96, 224);
                img.setPixelRGBA(x, y, abgr(v, clamp(v + 4, 0, 255), clamp(v + 12, 0, 255), 255));
            }
        }

        // Зона 7 (128..191, 64..127): Тёмные тактические ремни, харнесс и подсумки
        for (int y = 64; y < 128; y++) {
            for (int x = 128; x < 192; x++) {
                int lx = x - 128;
                int ly = y - 64;
                int beltRib = (ly % 4 == 0) ? -7 : 4;
                int seam = (lx % 8 == 0) ? -6 : 0;
                int n = rng.nextInt(5) - 2;
                int r = clamp(32 + beltRib + seam + n, 14, 52);
                int g = clamp(30 + beltRib + seam + n, 13, 48);
                int b = clamp(34 + beltRib + seam + n, 15, 54);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 8 (192..255, 64..127): Вентиляционные решётки радиаторов и респиратора
        for (int y = 64; y < 128; y++) {
            for (int x = 192; x < 256; x++) {
                boolean slit = (y % 3 == 0);
                int v = slit ? 10 : clamp(46 + rng.nextInt(9) - 4, 30, 62);
                img.setPixelRGBA(x, y, abgr(v, v + 2, v + 5, 255));
            }
        }

        // Зона 9 (0..127, 128..255): Тёмная рифлёная магнитная подошва сапог
        for (int y = 128; y < 256; y++) {
            for (int x = 0; x < 128; x++) {
                int tread = ((x % 4 < 2) ^ (y % 4 < 2)) ? 9 : -7;
                int v = clamp(18 + tread + rng.nextInt(5) - 2, 7, 34);
                img.setPixelRGBA(x, y, abgr(v, v, v + 3, 255));
            }
        }

        // Зона 10 (128..255, 128..255): Медно-бронзовые энергокатушки и силовые заклёпки
        for (int y = 128; y < 256; y++) {
            for (int x = 128; x < 256; x++) {
                int coil = (y % 4 < 2) ? 16 : -14;
                int r = clamp(178 + coil + rng.nextInt(9) - 4, 110, 228);
                int g = clamp(114 + coil / 2 + rng.nextInt(7) - 3, 68, 158);
                int b = clamp(56 + coil / 3 + rng.nextInt(7) - 3, 28, 92);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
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
