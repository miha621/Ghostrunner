package com.ghostrunner.mod.client.armor;

import com.ghostrunner.mod.GhostrunnerMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Random;

/**
 * 256x256 текстурный атлас брони Джека (Ghostrunner):
 * - Куртка с 1-го изображения: чёрно-графитовая правая сторона с белым логотипом/принтом на груди и рукаве,
 *   тёмно-бордовая потёртая левая сторона с красными акцентами, ярко-алая подкладка воротника/капюшона.
 * - Всё остальное со 2-го изображения: чёрный кибер-шлем с бледно-золотым V-визором и облегающим капюшоном,
 *   золотая механическая левая рука/перевязь, чёрно-карбоновая правая рука, биомеханический позвоночник,
 *   чёрные тактические штаны с ниспадающими полотнами ткани, золотой пряжкой на бедре и чёрные кибер-сапоги.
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
        Random rng = new Random(2077102L);

        // Зона 1 (0..63, 0..63): Матовый чёрно-угольный текстиль (правая часть куртки, капюшон, шарф, полы ткани, штаны)
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int weave = ((x + y) % 3 == 0) ? 4 : -3;
                int fold = (int) (Math.sin(x * 0.22 + y * 0.08) * 3);
                int n = rng.nextInt(5) - 2;
                int r = clamp(18 + weave + fold + n, 9, 34);
                int g = clamp(20 + weave + fold + n, 10, 36);
                int b = clamp(25 + weave + fold + n, 13, 44);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 2 (64..127, 0..63): Тёмно-бордовая потёртая кожа/ткань левой стороны куртки (с 1-го изображения)
        for (int y = 0; y < 64; y++) {
            for (int x = 64; x < 128; x++) {
                int lx = x - 64;
                int weather = (int) (Math.sin(lx * 0.18 + y * 0.11) * 12);
                int scuff = (rng.nextInt(60) == 0) ? 18 : 0;
                int n = rng.nextInt(7) - 3;
                int r = clamp(78 + weather + scuff + n, 42, 118);
                int g = clamp(20 + weather / 4 + n / 2, 10, 38);
                int b = clamp(28 + weather / 3 + n / 2, 14, 48);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 3 (128..191, 0..63): Яркая ало-бордовая внутренняя подкладка воротника/капюшона куртки (с 1-го изображения)
        for (int y = 0; y < 64; y++) {
            for (int x = 128; x < 192; x++) {
                int lx = x - 128;
                boolean chevron = ((lx + y) % 10 == 0) && (y % 6 < 3);
                if (chevron) {
                    img.setPixelRGBA(x, y, abgr(218, 175, 180, 255));
                } else {
                    int wave = (int) (Math.sin(lx * 0.25) * 8);
                    int r = clamp(154 + wave + rng.nextInt(7) - 3, 115, 192);
                    int g = clamp(26 + rng.nextInt(5) - 2, 14, 42);
                    int b = clamp(38 + rng.nextInt(5) - 2, 22, 56);
                    img.setPixelRGBA(x, y, abgr(r, g, b, 255));
                }
            }
        }

        // Зона 4 (192..255, 0..63): Тёмная карбоновая кибер-броня (шлем, правая рука, накладки штанов и сапоги со 2-го изобр.)
        for (int y = 0; y < 64; y++) {
            for (int x = 192; x < 256; x++) {
                int lx = x - 192;
                int micro = (((lx / 2) + (y / 2)) % 2 == 0) ? 5 : -4;
                int seam = (lx % 16 == 0 || y % 16 == 0) ? -10 : 0;
                int v = clamp(28 + micro + seam + rng.nextInt(5) - 2, 11, 52);
                img.setPixelRGBA(x, y, abgr(v, clamp(v + 2, 0, 255), clamp(v + 7, 0, 255), 255));
            }
        }

        // Зона 5 (0..63, 64..127): Золото-янтарная кибернетика (левая рука, перевязь, пряжки со 2-го изображения)
        for (int y = 64; y < 128; y++) {
            for (int x = 0; x < 64; x++) {
                int ly = y - 64;
                int sheen = (int) (Math.sin((x + ly) * 0.28) * 18);
                int panel = (x % 10 == 0 || ly % 10 == 0) ? -24 : 0;
                int n = rng.nextInt(9) - 4;
                int r = clamp(202 + sheen + panel + n, 112, 245);
                int g = clamp(142 + sheen / 2 + panel + n, 72, 195);
                int b = clamp(42 + sheen / 3 + panel / 2 + n, 18, 86);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 6 (64..127, 64..127): Светящиеся бледно-золотые/жёлто-лаймовые линии V-визора шлема (со 2-го изобр.)
        for (int y = 64; y < 128; y++) {
            for (int x = 64; x < 128; x++) {
                int scan = (y % 3 == 0) ? 16 : -6;
                int r = clamp(234 + scan, 195, 255);
                int g = clamp(240 + scan, 200, 255);
                int b = clamp(132 + scan, 90, 185);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 7 (128..191, 64..127): Белая техно-графика / косые полосы патча на груди куртки (с 1-го изобр.)
        for (int y = 64; y < 128; y++) {
            for (int x = 128; x < 192; x++) {
                int lx = x - 128;
                int ly = y - 64;
                boolean stripe = ((lx * 2 + ly) % 12 < 5) && (ly > 10 && ly < 52);
                if (stripe) {
                    int v = clamp(226 + rng.nextInt(15) - 7, 205, 248);
                    img.setPixelRGBA(x, y, abgr(v, v, clamp(v + 5, 0, 255), 255));
                } else {
                    int v = clamp(20 + rng.nextInt(5) - 2, 12, 32);
                    img.setPixelRGBA(x, y, abgr(v, v + 1, v + 4, 255));
                }
            }
        }

        // Зона 8 (192..255, 64..127): Биомеханический тёмно-синеватый каркас и позвоночник (со 2-го изобр.)
        for (int y = 64; y < 128; y++) {
            for (int x = 192; x < 256; x++) {
                int ly = y - 64;
                int vertebra = (ly % 6 < 2) ? 14 : -6;
                int n = rng.nextInt(5) - 2;
                int r = clamp(32 + vertebra + n, 14, 58);
                int g = clamp(38 + vertebra + n, 18, 66);
                int b = clamp(48 + vertebra + n, 24, 82);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 9 (0..63, 128..191): Тёмные тактические ремни, пояс и подсумки (со 2-го изобр.)
        for (int y = 128; y < 192; y++) {
            for (int x = 0; x < 64; x++) {
                int ly = y - 128;
                int rib = (ly % 4 == 0) ? -6 : 4;
                int n = rng.nextInt(5) - 2;
                int r = clamp(30 + rib + n, 14, 48);
                int g = clamp(28 + rib + n, 13, 45);
                int b = clamp(30 + rib + n, 14, 48);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 10 (64..127, 128..191): Тёмная воронёная сталь (лицевая маска, щитки, мыски)
        for (int y = 128; y < 192; y++) {
            for (int x = 64; x < 128; x++) {
                int brush = (int) (Math.sin(x * 0.4 + y * 0.08) * 8);
                int v = clamp(54 + brush + rng.nextInt(7) - 3, 28, 92);
                img.setPixelRGBA(x, y, abgr(v, v + 2, v + 6, 255));
            }
        }

        // Зона 11 (128..191, 128..191): Красные тактические маркировки и карман куртки (с 1-го изобр.)
        for (int y = 128; y < 192; y++) {
            for (int x = 128; x < 192; x++) {
                int lx = x - 128;
                boolean redMark = (lx % 8 < 3);
                if (redMark) {
                    img.setPixelRGBA(x, y, abgr(198, 34, 46, 255));
                } else {
                    img.setPixelRGBA(x, y, abgr(42, 16, 22, 255));
                }
            }
        }

        // Зона 12 (192..255, 128..191): Чёрная протекторная подошва сапог
        for (int y = 128; y < 192; y++) {
            for (int x = 192; x < 256; x++) {
                int tread = ((x % 4 < 2) ^ (y % 4 < 2)) ? 6 : -5;
                int v = clamp(15 + tread + rng.nextInt(5) - 2, 6, 26);
                img.setPixelRGBA(x, y, abgr(v, v, v + 2, 255));
            }
        }

        // Нижняя строка (192..255): Белый техно-принт для правого рукава куртки
        for (int y = 192; y < 256; y++) {
            for (int x = 0; x < 256; x++) {
                int stripe = (x % 6 < 4) ? 232 : 24;
                img.setPixelRGBA(x, y, abgr(stripe, stripe, clamp(stripe + 6, 0, 255), 255));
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
