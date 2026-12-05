package com.ghostrunner.mod.client;

import com.ghostrunner.mod.GhostrunnerMod;
import com.ghostrunner.mod.data.RunnerData;
import com.ghostrunner.mod.item.CyberKatanaItem;
import com.ghostrunner.mod.network.ModMessages;
import com.ghostrunner.mod.network.RunnerActionC2SPacket;
import com.ghostrunner.mod.sound.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Вся клиентская физика кибер-паркура Ghostrunner:
 * - Автоматический бег по стенам (Wallrun) с наклоном камеры и прыжком от стены к стене.
 * - Рывок (Dash) и Сенсорный буст (удержание R в воздухе с боковым уклонением).
 * - Подкат (Slide на C) с возможностью супер-прыжка из подката (DSJ).
 * - Активация Крюка-кошки (G), Голо-клона (V), Всплеска (X) и Бури (B).
 */
@Mod.EventBusSubscriber(modid = GhostrunnerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientParkourEvents {
    private static boolean wasDashDown = false;
    private static boolean wasJumpDown = false;
    private static int dashHoldTicks = 0;
    private static int wallrunBlockTicks = 0;
    private static Vec3 slideDir = Vec3.ZERO;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        ClientRunnerState.tickTimers();
        if (wallrunBlockTicks > 0) wallrunBlockTicks--;

        // Проверка разблокировки при нажатии любой кнопки способностей
        if (!ClientRunnerState.unlocked) {
            if (ModKeyBindings.DASH_KEY.consumeClick()
                    || ModKeyBindings.SLIDE_KEY.consumeClick()
                    || ModKeyBindings.GRAPPLE_KEY.consumeClick()
                    || ModKeyBindings.CLONE_KEY.consumeClick()
                    || ModKeyBindings.SURGE_KEY.consumeClick()
                    || ModKeyBindings.TEMPEST_KEY.consumeClick()) {
                player.displayClientMessage(Component.literal("§7Способности не активны. Введите §b/aura-sila-runner"), true);
            }
            return;
        }

        if (mc.screen == null) {
            handleDashAndSensoryBoost(player);
            handleWallrun(mc, player);
            handleSlide(mc, player);

            while (ModKeyBindings.GRAPPLE_KEY.consumeClick()) {
                if (ClientRunnerState.cdGrapple <= 0) {
                    ModMessages.sendToServer(new RunnerActionC2SPacket(RunnerActionC2SPacket.ACTION_GRAPPLE));
                }
            }
            while (ModKeyBindings.CLONE_KEY.consumeClick()) {
                if (ClientRunnerState.cdClone <= 0) {
                    ModMessages.sendToServer(new RunnerActionC2SPacket(RunnerActionC2SPacket.ACTION_CLONE));
                } else {
                    player.displayClientMessage(Component.literal(String.format("§7Клон перезаряжается: %.1fс", ClientRunnerState.cdClone / 20.0)), true);
                }
            }
            while (ModKeyBindings.SURGE_KEY.consumeClick()) {
                if (ClientRunnerState.cdSurge <= 0) {
                    ModMessages.sendToServer(new RunnerActionC2SPacket(RunnerActionC2SPacket.ACTION_SURGE));
                }
            }
            while (ModKeyBindings.TEMPEST_KEY.consumeClick()) {
                if (ClientRunnerState.cdTempest <= 0) {
                    ModMessages.sendToServer(new RunnerActionC2SPacket(RunnerActionC2SPacket.ACTION_TEMPEST));
                }
            }
        } else {
            stopSensoryIfActive(player);
            stopSlideIfActive(player);
            ClientRunnerState.wallrunSide = 0;
        }

        // Плавная интерполяция наклона камеры (Wallrun roll)
        float targetRoll = ClientRunnerState.wallrunSide * 13.5F;
        ClientRunnerState.currentCameraRoll = Mth.lerp(0.24F, ClientRunnerState.currentCameraRoll, targetRoll);
    }

    private static void handleDashAndSensoryBoost(LocalPlayer player) {
        boolean dashDown = ModKeyBindings.DASH_KEY.isDown();
        boolean inAir = !player.onGround() && !player.isInWater() && !player.onClimbable() && !player.getAbilities().flying;

        if (!inAir) {
            ClientRunnerState.sensoryHoverTicks = 0;
            stopSensoryIfActive(player);
        }

        if (dashDown) {
            if (!wasDashDown) {
                dashHoldTicks = 0;
            }
            dashHoldTicks++;

            // Удержание R в воздухе > 3 тиков включает Сенсорный буст (зависание + маневр в воздухе)
            if (inAir && dashHoldTicks >= 3 && ClientRunnerState.sensoryHoverTicks < 52 && ClientRunnerState.cdDash <= 0) {
                if (!ClientRunnerState.sensoryBoostActive) {
                    ClientRunnerState.sensoryBoostActive = true;
                    ModMessages.sendToServer(new RunnerActionC2SPacket(RunnerActionC2SPacket.ACTION_SENSORY_START));
                    player.playSound(ModSounds.SENSORY_BOOST.get(), 0.4F, 1.55F);
                }
                ClientRunnerState.sensoryHoverTicks++;

                // Свободное боковое уклонение в Сенсорном бусте (как в Ghostrunner)
                Vec3 inputDir = getHorizontalInputVector(player);
                player.setDeltaMovement(inputDir.x * 0.42, -0.015, inputDir.z * 0.42);
                player.fallDistance = 0.0F;
            } else if (ClientRunnerState.sensoryBoostActive && ClientRunnerState.sensoryHoverTicks >= 52) {
                stopSensoryIfActive(player);
            }
        } else if (wasDashDown) {
            stopSensoryIfActive(player);
            if (ClientRunnerState.cdDash <= 0) {
                Vec3 dir = getHorizontalInputVector(player);
                if (dir.lengthSqr() < 0.01) {
                    Vec3 look = player.getLookAngle();
                    dir = new Vec3(look.x, 0.0, look.z).normalize();
                }
                player.setDeltaMovement(dir.x * 1.65, Math.max(0.18, player.getDeltaMovement().y * 0.25 + 0.14), dir.z * 1.65);
                player.fallDistance = 0.0F;
                player.hasImpulse = true;
                ModMessages.sendToServer(new RunnerActionC2SPacket(RunnerActionC2SPacket.ACTION_DASH, (float) dir.x, (float) dir.z));
            }
            dashHoldTicks = 0;
        }
        wasDashDown = dashDown;
    }

    private static void stopSensoryIfActive(LocalPlayer player) {
        if (ClientRunnerState.sensoryBoostActive) {
            ClientRunnerState.sensoryBoostActive = false;
            ModMessages.sendToServer(new RunnerActionC2SPacket(RunnerActionC2SPacket.ACTION_SENSORY_STOP));
        }
    }

    private static void handleWallrun(Minecraft mc, LocalPlayer player) {
        boolean jumpDown = mc.options.keyJump.isDown();
        boolean jumpJustPressed = jumpDown && !wasJumpDown;

        boolean canWallrun = !player.onGround()
                && !player.isInWater()
                && !player.onClimbable()
                && !player.getAbilities().flying
                && !player.isFallFlying()
                && !player.isPassenger()
                && !ClientRunnerState.sensoryBoostActive
                && !ClientRunnerState.ACTIVE_GRAPPLES.containsKey(player.getId())
                && wallrunBlockTicks <= 0;

        if (!canWallrun || player.zza <= 0.05F) {
            ClientRunnerState.wallrunSide = 0;
            ClientRunnerState.wallrunTicks = 0;
            wasJumpDown = jumpDown;
            return;
        }

        // Проверяем наличие сплошной стены слева или справа от игрока
        float yawRad = (float) Math.toRadians(player.getYRot());
        Vec3 forward = new Vec3(-Mth.sin(yawRad), 0, Mth.cos(yawRad)).normalize();
        Vec3 right = new Vec3(-forward.z, 0, forward.x).normalize();

        boolean wallRight = hasSolidWall(player, right);
        boolean wallLeft = hasSolidWall(player, right.scale(-1.0));

        int detectedSide = 0;
        if (wallRight && !wallLeft) detectedSide = 1;
        else if (wallLeft && !wallRight) detectedSide = -1;
        else if (wallRight && wallLeft) detectedSide = (ClientRunnerState.wallrunSide != 0) ? ClientRunnerState.wallrunSide : 1;

        if (detectedSide != 0 && ClientRunnerState.wallrunTicks < 52) {
            ClientRunnerState.wallrunSide = detectedSide;
            ClientRunnerState.wallrunTicks++;

            // Прыжок со стены (Wall-Jump) — мощное отталкивание вверх и в сторону от стены
            if (jumpJustPressed) {
                Vec3 pushAway = right.scale(-detectedSide * 0.62);
                Vec3 vel = forward.scale(0.68).add(pushAway);
                player.setDeltaMovement(vel.x, 0.56, vel.z);
                player.fallDistance = 0.0F;
                player.hasImpulse = true;

                ClientRunnerState.wallrunSide = 0;
                ClientRunnerState.wallrunTicks = 0;
                wallrunBlockTicks = 7;
                ModMessages.sendToServer(new RunnerActionC2SPacket(RunnerActionC2SPacket.ACTION_WALL_JUMP));
            } else {
                // Плавное скольжение-бег вдоль стены с минимальной гравитацией
                double runSpeed = 0.44;
                double vy = ClientRunnerState.wallrunTicks < 10 ? 0.05 : -0.02;
                player.setDeltaMovement(forward.x * runSpeed, vy, forward.z * runSpeed);
                player.fallDistance = 0.0F;

                if (ClientRunnerState.wallrunTicks % 5 == 0) {
                    Vec3 sparkPos = player.position().add(right.scale(detectedSide * 0.45)).add(0, 0.7, 0);
                    player.level().addParticle(CyberKatanaItem.SLASH_CYAN, sparkPos.x, sparkPos.y, sparkPos.z, 0, 0.02, 0);
                }
            }
        } else {
            ClientRunnerState.wallrunSide = 0;
            ClientRunnerState.wallrunTicks = 0;
        }

        wasJumpDown = jumpDown;
    }

    private static boolean hasSolidWall(LocalPlayer player, Vec3 sideDir) {
        Vec3 check1 = player.position().add(sideDir.scale(0.62)).add(0, 0.55, 0);
        Vec3 check2 = player.position().add(sideDir.scale(0.62)).add(0, 1.35, 0);
        BlockPos p1 = BlockPos.containing(check1);
        BlockPos p2 = BlockPos.containing(check2);
        return player.level().getBlockState(p1).blocksMotion()
                && player.level().getBlockState(p2).blocksMotion();
    }

    private static void handleSlide(Minecraft mc, LocalPlayer player) {
        boolean slideDown = ModKeyBindings.SLIDE_KEY.isDown();

        if (!ClientRunnerState.isSliding) {
            if (slideDown && ClientRunnerState.slideCooldown <= 0 && player.onGround() && player.zza > 0.1F) {
                Vec3 dir = getHorizontalInputVector(player);
                if (dir.lengthSqr() > 0.01) {
                    slideDir = dir.normalize();
                    ClientRunnerState.isSliding = true;
                    ClientRunnerState.slideTicks = 0;
                    player.getPersistentData().putBoolean(RunnerData.SLIDE_KEY, true);
                    player.refreshDimensions();
                    ModMessages.sendToServer(new RunnerActionC2SPacket(RunnerActionC2SPacket.ACTION_SLIDE_START));
                }
            }
        } else {
            ClientRunnerState.slideTicks++;

            // Супер-прыжок из подката (DSJ — культовая механика Ghostrunner!)
            if (mc.options.keyJump.isDown() && player.onGround()) {
                player.setDeltaMovement(slideDir.x * 0.92, 0.56, slideDir.z * 0.92);
                player.hasImpulse = true;
                stopSlideIfActive(player);
                ClientRunnerState.slideCooldown = 14;
                return;
            }

            if (!slideDown || ClientRunnerState.slideTicks > 18 || !player.onGround()) {
                stopSlideIfActive(player);
                ClientRunnerState.slideCooldown = 16;
                return;
            }

            double boost = 0.72 * (1.0 - (ClientRunnerState.slideTicks / 24.0));
            player.setDeltaMovement(slideDir.x * boost, player.getDeltaMovement().y, slideDir.z * boost);
            if (ClientRunnerState.slideTicks % 2 == 0) {
                player.level().addParticle(CyberKatanaItem.SLASH_ORANGE,
                        player.getX() + (player.getRandom().nextDouble() - 0.5) * 0.45,
                        player.getY() + 0.12,
                        player.getZ() + (player.getRandom().nextDouble() - 0.5) * 0.45,
                        -slideDir.x * 0.15, 0.08, -slideDir.z * 0.15);
            }
        }
    }

    private static void stopSlideIfActive(LocalPlayer player) {
        if (ClientRunnerState.isSliding) {
            ClientRunnerState.isSliding = false;
            ClientRunnerState.slideTicks = 0;
            player.getPersistentData().putBoolean(RunnerData.SLIDE_KEY, false);
            player.refreshDimensions();
            ModMessages.sendToServer(new RunnerActionC2SPacket(RunnerActionC2SPacket.ACTION_SLIDE_STOP));
        }
    }

    private static Vec3 getHorizontalInputVector(LocalPlayer player) {
        float yawRad = (float) Math.toRadians(player.getYRot());
        Vec3 forward = new Vec3(-Mth.sin(yawRad), 0, Mth.cos(yawRad));
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        Vec3 move = forward.scale(player.zza).add(right.scale(-player.xxa));
        return move.lengthSqr() > 0.001 ? move.normalize() : Vec3.ZERO;
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (Math.abs(ClientRunnerState.currentCameraRoll) > 0.05F) {
            event.setRoll(event.getRoll() + ClientRunnerState.currentCameraRoll);
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        if (ClientRunnerState.dashFovTicks > 0) {
            float t = ClientRunnerState.dashFovTicks / 8.0F;
            event.setNewFovModifier(event.getNewFovModifier() + Mth.sin(t * (float) Math.PI) * 0.24F);
        } else if (ClientRunnerState.isSliding) {
            event.setNewFovModifier(event.getNewFovModifier() + 0.12F);
        } else if (ClientRunnerState.sensoryBoostActive) {
            event.setNewFovModifier(event.getNewFovModifier() - 0.08F);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientRunnerState.reset();
        wasDashDown = false;
        wasJumpDown = false;
        dashHoldTicks = 0;
        wallrunBlockTicks = 0;
    }
}
