package com.ghostrunner.mod.client;

import com.ghostrunner.mod.data.RunnerData;
import com.ghostrunner.mod.network.RunnerActionC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ClientRunnerState {
    public static boolean unlocked = false;
    public static boolean hardcore = false;

    // Паркур-состояния локального игрока
    public static int wallrunSide = 0;       // -1 = стена слева, 0 = нет, +1 = стена справа
    public static int wallrunTicks = 0;
    public static float currentCameraRoll = 0.0F;

    public static boolean isSliding = false;
    public static int slideTicks = 0;
    public static int slideCooldown = 0;

    public static boolean sensoryBoostActive = false;
    public static int sensoryHoverTicks = 0;
    public static int dashFovTicks = 0;

    // Перезарядки для киберпанк-HUD
    public static int cdDash = 0;
    public static int cdGrapple = 0;
    public static int cdClone = 0;
    public static int cdSurge = 0;
    public static int cdTempest = 0;

    public static int localCloneInvisTicks = 0;

    // Сетевые состояния всех игроков (невидимость от клона + активные тросы крюка-кошки)
    public static final Map<Integer, Integer> PLAYER_INVIS_TICKS = new HashMap<>();
    public static final Map<Integer, Vec3> ACTIVE_GRAPPLES = new HashMap<>();

    public static void handleStateSync(boolean isUnlocked, boolean isHardcore) {
        unlocked = isUnlocked;
        hardcore = isHardcore;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.getPersistentData().putBoolean(RunnerData.UNLOCKED_KEY, isUnlocked);
            mc.player.getPersistentData().putBoolean(RunnerData.HARDCORE_KEY, isHardcore);
        }
    }

    public static void handleCloneInvisSync(int playerId, int ticks) {
        if (ticks <= 0) {
            PLAYER_INVIS_TICKS.remove(playerId);
        } else {
            PLAYER_INVIS_TICKS.put(playerId, ticks);
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            Entity e = mc.level.getEntity(playerId);
            if (e instanceof Player p) {
                p.getPersistentData().putInt(RunnerData.CLONE_INVIS_KEY, ticks);
            }
        }
        if (mc.player != null && mc.player.getId() == playerId) {
            localCloneInvisTicks = Math.max(0, ticks);
        }
    }

    public static void handleGrappleSync(int playerId, boolean active, Vec3 anchor) {
        if (active) {
            ACTIVE_GRAPPLES.put(playerId, anchor);
        } else {
            ACTIVE_GRAPPLES.remove(playerId);
        }
    }

    public static void handleCooldownSync(int action, int ticks) {
        switch (action) {
            case RunnerActionC2SPacket.ACTION_DASH -> {
                cdDash = ticks;
                dashFovTicks = 8;
            }
            case RunnerActionC2SPacket.ACTION_GRAPPLE -> cdGrapple = ticks;
            case RunnerActionC2SPacket.ACTION_CLONE -> cdClone = ticks;
            case RunnerActionC2SPacket.ACTION_SURGE -> cdSurge = ticks;
            case RunnerActionC2SPacket.ACTION_TEMPEST -> cdTempest = ticks;
            default -> {}
        }
    }

    public static boolean isPlayerCloneInvisible(int playerId) {
        return PLAYER_INVIS_TICKS.getOrDefault(playerId, 0) > 0;
    }

    public static void tickTimers() {
        if (cdDash > 0) cdDash--;
        if (cdGrapple > 0) cdGrapple--;
        if (cdClone > 0) cdClone--;
        if (cdSurge > 0) cdSurge--;
        if (cdTempest > 0) cdTempest--;
        if (slideCooldown > 0) slideCooldown--;
        if (dashFovTicks > 0) dashFovTicks--;
        if (localCloneInvisTicks > 0) localCloneInvisTicks--;

        Iterator<Map.Entry<Integer, Integer>> it = PLAYER_INVIS_TICKS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Integer> entry = it.next();
            int next = entry.getValue() - 1;
            if (next <= 0) it.remove();
            else entry.setValue(next);
        }
    }

    public static void reset() {
        unlocked = false;
        hardcore = false;
        wallrunSide = 0;
        wallrunTicks = 0;
        currentCameraRoll = 0.0F;
        isSliding = false;
        slideTicks = 0;
        slideCooldown = 0;
        sensoryBoostActive = false;
        sensoryHoverTicks = 0;
        dashFovTicks = 0;
        cdDash = 0;
        cdGrapple = 0;
        cdClone = 0;
        cdSurge = 0;
        cdTempest = 0;
        localCloneInvisTicks = 0;
        PLAYER_INVIS_TICKS.clear();
        ACTIVE_GRAPPLES.clear();
    }
}
