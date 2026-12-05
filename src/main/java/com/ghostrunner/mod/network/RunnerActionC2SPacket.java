package com.ghostrunner.mod.network;

import com.ghostrunner.mod.data.RunnerData;
import com.ghostrunner.mod.entity.GhostCloneEntity;
import com.ghostrunner.mod.entity.ModEntities;
import com.ghostrunner.mod.item.CyberKatanaItem;
import com.ghostrunner.mod.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class RunnerActionC2SPacket {
    public static final int ACTION_DASH = 0;
    public static final int ACTION_SENSORY_START = 1;
    public static final int ACTION_SENSORY_STOP = 2;
    public static final int ACTION_SLIDE_START = 3;
    public static final int ACTION_SLIDE_STOP = 4;
    public static final int ACTION_WALL_JUMP = 5;
    public static final int ACTION_GRAPPLE = 6;
    public static final int ACTION_CLONE = 7;
    public static final int ACTION_SURGE = 8;
    public static final int ACTION_TEMPEST = 9;

    public static final int CD_DASH = 30;      // 1.5s
    public static final int CD_GRAPPLE = 50;   // 2.5s
    public static final int CD_CLONE = 300;    // 15s (10s invis + 5s recharge)
    public static final int CD_SURGE = 100;    // 5.0s
    public static final int CD_TEMPEST = 120;  // 6.0s

    private static final Map<String, Long> COOLDOWNS = new HashMap<>();

    private final int action;
    private final float dirX;
    private final float dirZ;

    public RunnerActionC2SPacket(int action) {
        this(action, 0.0F, 0.0F);
    }

    public RunnerActionC2SPacket(int action, float dirX, float dirZ) {
        this.action = action;
        this.dirX = dirX;
        this.dirZ = dirZ;
    }

    public RunnerActionC2SPacket(FriendlyByteBuf buf) {
        this.action = buf.readInt();
        this.dirX = buf.readFloat();
        this.dirZ = buf.readFloat();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(this.action);
        buf.writeFloat(this.dirX);
        buf.writeFloat(this.dirZ);
    }

    private static boolean checkAndSetCooldown(ServerPlayer player, String key, int ticks) {
        long now = player.serverLevel().getGameTime();
        String fullKey = player.getUUID() + ":" + key;
        long ready = COOLDOWNS.getOrDefault(fullKey, 0L);
        if (now < ready) {
            return false;
        }
        COOLDOWNS.put(fullKey, now + ticks);
        return true;
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player == null || !RunnerData.isUnlocked(player)) return;
        ServerLevel level = player.serverLevel();

        switch (this.action) {
            case ACTION_DASH -> handleDash(player, level);
            case ACTION_SENSORY_START -> {
                RunnerData.setSensoryBoost(player, true);
                RunnerData.grantFallImmunity(player);
            }
            case ACTION_SENSORY_STOP -> RunnerData.setSensoryBoost(player, false);
            case ACTION_SLIDE_START -> {
                RunnerData.setSliding(player, true);
                level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.1, player.getZ(), 6, 0.25, 0.05, 0.25, 0.03);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SLIDE.get(), SoundSource.PLAYERS, 0.45F, 1.55F);
            }
            case ACTION_SLIDE_STOP -> RunnerData.setSliding(player, false);
            case ACTION_WALL_JUMP -> {
                RunnerData.grantFallImmunity(player);
                level.sendParticles(CyberKatanaItem.SLASH_CYAN, player.getX(), player.getY() + 0.8, player.getZ(), 8, 0.25, 0.35, 0.25, 0.04);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.DASH.get(), SoundSource.PLAYERS, 0.55F, 1.45F);
            }
            case ACTION_GRAPPLE -> handleGrapple(player, level);
            case ACTION_CLONE -> handleClone(player, level);
            case ACTION_SURGE -> handleSurge(player, level);
            case ACTION_TEMPEST -> handleTempest(player, level);
            default -> {}
        }
    }

    private void handleDash(ServerPlayer player, ServerLevel level) {
        RunnerData.setSensoryBoost(player, false);
        if (!checkAndSetCooldown(player, "dash", CD_DASH)) return;

        RunnerData.grantFallImmunity(player);
        Vec3 dir = new Vec3(this.dirX, 0.0, this.dirZ);
        if (dir.lengthSqr() < 0.01) {
            Vec3 look = player.getLookAngle();
            dir = new Vec3(look.x, 0.0, look.z);
        }
        if (dir.lengthSqr() > 0.001) {
            dir = dir.normalize();
        }

        player.setDeltaMovement(dir.x * 1.65, Math.max(0.18, player.getDeltaMovement().y * 0.25 + 0.14), dir.z * 1.65);
        player.hurtMarked = true;

        level.sendParticles(CyberKatanaItem.SLASH_CYAN, player.getX(), player.getY() + 0.9, player.getZ(), 14, 0.3, 0.4, 0.3, 0.06);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 0.9, player.getZ(), 8, 0.3, 0.4, 0.3, 0.12);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.DASH.get(), SoundSource.PLAYERS, 0.85F, 1.35F);

        ModMessages.sendToTrackingAndSelf(new SpawnVfxS2CPacket(SpawnVfxS2CPacket.VFX_DASH_RING, player.position().add(0, 0.9, 0), dir, 1.0F), player);
        ModMessages.sendToPlayer(new SyncCooldownS2CPacket(ACTION_DASH, CD_DASH), player);
    }

    private void handleGrapple(ServerPlayer player, ServerLevel level) {
        if (!checkAndSetCooldown(player, "grapple", CD_GRAPPLE)) return;

        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(36.0));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            // Возвращаем кд, если не попали в блок
            COOLDOWNS.remove(player.getUUID() + ":grapple");
            player.displayClientMessage(Component.literal("§7Нет точки захвата для крюка-кошки."), true);
            return;
        }

        Vec3 anchor = hit.getLocation();
        RunnerData.startGrapple(player, anchor);

        level.sendParticles(CyberKatanaItem.SLASH_CYAN, anchor.x, anchor.y, anchor.z, 12, 0.15, 0.15, 0.15, 0.05);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.GRAPPLE.get(), SoundSource.PLAYERS, 0.9F, 1.35F);

        ModMessages.sendToPlayer(new SyncCooldownS2CPacket(ACTION_GRAPPLE, CD_GRAPPLE), player);
    }

    private void handleClone(ServerPlayer player, ServerLevel level) {
        if (!checkAndSetCooldown(player, "clone", CD_CLONE)) return;

        GhostCloneEntity clone = ModEntities.GHOST_CLONE.get().create(level);
        if (clone == null) return;

        clone.setPos(player.getX(), player.getY(), player.getZ());
        clone.setYRot(player.getYRot());
        clone.yBodyRot = player.yBodyRot;
        clone.yHeadRot = player.yHeadRot;
        clone.setXRot(player.getXRot());
        clone.setOwnerUUID(player.getUUID());
        clone.setRemainingTicks(GhostCloneEntity.LIFETIME_TICKS);
        clone.setCustomName(player.getDisplayName());
        clone.setCustomNameVisible(false);

        // Копируем на клона броню и оружие игрока
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            clone.setItemSlot(slot, player.getItemBySlot(slot).copy());
        }
        level.addFreshEntity(clone);

        // Игрок уходит в полную невидимость ровно на 10 секунд (200 тиков)
        RunnerData.startCloneInvisibility(player, GhostCloneEntity.LIFETIME_TICKS);

        // Переводим агрессию ближайших врагов с игрока на его голографическую копию
        List<Mob> nearby = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0D));
        for (Mob mob : nearby) {
            if (mob != clone && !(mob instanceof GhostCloneEntity) && mob.getTarget() == player) {
                mob.setTarget(clone);
            }
        }

        level.sendParticles(GhostCloneEntity.HOLO_CYAN, player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.35, 0.6, 0.35, 0.05);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.3, 0.5, 0.3, 0.12);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.CLONE.get(), SoundSource.PLAYERS, 0.9F, 1.15F);

        player.displayClientMessage(Component.literal("§b[ГОЛО-КЛОН] §fКопия создана! Вы невидимы на 10 секунд."), true);
        ModMessages.sendToTrackingAndSelf(new SpawnVfxS2CPacket(SpawnVfxS2CPacket.VFX_CLONE_DEPLOY, player.position(), player.getLookAngle(), 1.0F), player);
        ModMessages.sendToPlayer(new SyncCooldownS2CPacket(ACTION_CLONE, CD_CLONE), player);
    }

    private void handleSurge(ServerPlayer player, ServerLevel level) {
        if (!checkAndSetCooldown(player, "surge", CD_SURGE)) return;

        RunnerData.spawnSurgeWave(player);
        ModMessages.sendToTrackingAndSelf(new SpawnVfxS2CPacket(SpawnVfxS2CPacket.VFX_SURGE_WAVE, player.getEyePosition().add(player.getLookAngle().scale(1.1)), player.getLookAngle().normalize(), 1.0F), player);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.SURGE.get(), SoundSource.PLAYERS, 0.7F, 1.55F);

        ModMessages.sendToPlayer(new SyncCooldownS2CPacket(ACTION_SURGE, CD_SURGE), player);
    }

    private void handleTempest(ServerPlayer player, ServerLevel level) {
        if (!checkAndSetCooldown(player, "tempest", CD_TEMPEST)) return;

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();

        // Визуальное кольцо ударной волны перед игроком
        for (int r = 1; r <= 7; r++) {
            Vec3 center = eye.add(look.scale(r * 1.1));
            level.sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 4, r * 0.22, r * 0.18, r * 0.22, 0.05);
            level.sendParticles(CyberKatanaItem.SLASH_CYAN, center.x, center.y, center.z, 5, r * 0.25, r * 0.20, r * 0.25, 0.02);
        }

        AABB coneBox = player.getBoundingBox().expandTowards(look.scale(11.0)).inflate(3.5);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, coneBox)) {
            if (target == player || target instanceof GhostCloneEntity) continue;
            Vec3 toTarget = target.getEyePosition().subtract(eye);
            double dist = toTarget.length();
            if (dist > 11.5 || dist < 0.01) continue;
            if (toTarget.normalize().dot(look) < 0.35) continue;

            Vec3 push = toTarget.normalize().scale(2.35);
            target.setDeltaMovement(push.x, Math.max(0.68, push.y + 0.45), push.z);
            target.hurtMarked = true;
            float dmg = RunnerData.isHardcore(player) ? 100.0F : 7.0F;
            target.hurt(level.damageSources().playerAttack(player), dmg);
        }

        // Отражаем все снаряды перед игроком обратно
        for (Projectile proj : level.getEntitiesOfClass(Projectile.class, coneBox)) {
            Vec3 toProj = proj.position().subtract(eye);
            if (toProj.length() > 11.5) continue;
            proj.setOwner(player);
            proj.setDeltaMovement(look.scale(2.4));
            proj.hasImpulse = true;
            proj.hurtMarked = true;
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.TEMPEST.get(), SoundSource.PLAYERS, 1.0F, 1.45F);

        ModMessages.sendToTrackingAndSelf(new SpawnVfxS2CPacket(SpawnVfxS2CPacket.VFX_TEMPEST_BLAST, eye.add(look.scale(1.0)), look, 1.0F), player);
        ModMessages.sendToPlayer(new SyncCooldownS2CPacket(ACTION_TEMPEST, CD_TEMPEST), player);
    }
}
