package com.ghostrunner.mod.data;

import com.ghostrunner.mod.GhostrunnerMod;
import com.ghostrunner.mod.entity.GhostCloneEntity;
import com.ghostrunner.mod.item.CyberKatanaItem;
import com.ghostrunner.mod.item.ModItems;
import com.ghostrunner.mod.network.ModMessages;
import com.ghostrunner.mod.network.SpawnVfxS2CPacket;
import com.ghostrunner.mod.network.SyncCloneInvisS2CPacket;
import com.ghostrunner.mod.network.SyncGrappleS2CPacket;
import com.ghostrunner.mod.network.SyncRunnerStateS2CPacket;
import com.ghostrunner.mod.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = GhostrunnerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class RunnerData {
    public static final String UNLOCKED_KEY = "gr_abilities_unlocked";
    public static final String HARDCORE_KEY = "gr_hardcore_mode";
    public static final String CLONE_INVIS_KEY = "gr_clone_invis_ticks";
    public static final String SLIDE_KEY = "gr_sliding";
    private static final String FALL_IMMUNE_KEY = "gr_fall_immune";
    private static final String FALL_GRACE_KEY = "gr_fall_grace";

    private static final Map<UUID, Integer> PARRY_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> SENSORY_HOVER_TICKS = new HashMap<>();
    private static final Set<UUID> SENSORY_ACTIVE = new HashSet<>();
    private static final Map<UUID, GrapplePull> ACTIVE_GRAPPLES = new HashMap<>();
    private static final List<SurgeWave> ACTIVE_SURGES = new ArrayList<>();

    public static class GrapplePull {
        public final Vec3 anchor;
        public int ticksLeft;

        public GrapplePull(Vec3 anchor, int ticksLeft) {
            this.anchor = anchor;
            this.ticksLeft = ticksLeft;
        }
    }

    public static class SurgeWave {
        public final ServerLevel level;
        public final UUID ownerId;
        public final Vec3 direction;
        public final Vec3 rightVec;
        public final boolean hardcore;
        public Vec3 currentPos;
        public int ticksLeft;
        public final Set<Integer> hitIds = new HashSet<>();

        public SurgeWave(ServerLevel level, ServerPlayer owner, Vec3 startPos, Vec3 dir, boolean hardcore) {
            this.level = level;
            this.ownerId = owner.getUUID();
            this.currentPos = startPos;
            this.direction = dir.normalize();
            Vec3 r = this.direction.cross(new Vec3(0, 1, 0));
            this.rightVec = r.lengthSqr() < 0.001 ? new Vec3(1, 0, 0) : r.normalize();
            this.hardcore = hardcore;
            this.ticksLeft = 12; // ~28 блоков дальность
        }
    }

    public static boolean isUnlocked(Player player) {
        return player.getPersistentData().getBoolean(UNLOCKED_KEY);
    }

    public static boolean isHardcore(Player player) {
        return player.getPersistentData().getBoolean(HARDCORE_KEY);
    }

    public static boolean isCloneInvisible(Player player) {
        return player.getPersistentData().getInt(CLONE_INVIS_KEY) > 0;
    }

    public static boolean isSliding(Player player) {
        return player.getPersistentData().getBoolean(SLIDE_KEY);
    }

    public static boolean isWearingFullExosuit(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.RUNNER_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.RUNNER_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.RUNNER_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.RUNNER_BOOTS.get());
    }

    public static void grantAbilities(ServerPlayer player) {
        player.getPersistentData().putBoolean(UNLOCKED_KEY, true);
        syncState(player);
    }

    public static void setHardcore(ServerPlayer player, boolean enabled) {
        player.getPersistentData().putBoolean(HARDCORE_KEY, enabled);
        syncState(player);
    }

    public static void syncState(ServerPlayer player) {
        ModMessages.sendToPlayer(new SyncRunnerStateS2CPacket(isUnlocked(player), isHardcore(player)), player);
        ModMessages.sendToTrackingAndSelf(
                new SyncCloneInvisS2CPacket(player.getId(), player.getPersistentData().getInt(CLONE_INVIS_KEY)),
                player
        );
    }

    public static void grantFallImmunity(ServerPlayer player) {
        player.fallDistance = 0.0F;
        player.getPersistentData().putBoolean(FALL_IMMUNE_KEY, true);
        player.getPersistentData().putInt(FALL_GRACE_KEY, 0);
    }

    public static boolean isFallImmune(Player player) {
        return player.getPersistentData().getBoolean(FALL_IMMUNE_KEY)
                || ACTIVE_GRAPPLES.containsKey(player.getUUID())
                || SENSORY_ACTIVE.contains(player.getUUID());
    }

    public static void startParryWindow(ServerPlayer player, int ticks) {
        PARRY_TICKS.put(player.getUUID(), ticks);
    }

    public static boolean isParrying(Player player) {
        return PARRY_TICKS.getOrDefault(player.getUUID(), 0) > 0;
    }

    public static void setSensoryBoost(ServerPlayer player, boolean active) {
        if (active && isUnlocked(player)) {
            SENSORY_ACTIVE.add(player.getUUID());
        } else {
            SENSORY_ACTIVE.remove(player.getUUID());
            player.setNoGravity(false);
        }
    }

    public static void setSliding(ServerPlayer player, boolean sliding) {
        player.getPersistentData().putBoolean(SLIDE_KEY, sliding);
        player.refreshDimensions();
    }

    public static void startCloneInvisibility(ServerPlayer player, int ticks) {
        player.getPersistentData().putInt(CLONE_INVIS_KEY, ticks);
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks + 4, 0, false, false, false));
        ModMessages.sendToTrackingAndSelf(new SyncCloneInvisS2CPacket(player.getId(), ticks), player);
    }

    public static void startGrapple(ServerPlayer player, Vec3 anchor) {
        ACTIVE_GRAPPLES.put(player.getUUID(), new GrapplePull(anchor, 28));
        grantFallImmunity(player);
        ModMessages.sendToTrackingAndSelf(new SyncGrappleS2CPacket(player.getId(), true, anchor), player);
    }

    public static void stopGrapple(ServerPlayer player) {
        if (ACTIVE_GRAPPLES.remove(player.getUUID()) != null) {
            ModMessages.sendToTrackingAndSelf(new SyncGrappleS2CPacket(player.getId(), false, Vec3.ZERO), player);
        }
    }

    public static void spawnSurgeWave(ServerPlayer player) {
        Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(1.2));
        ACTIVE_SURGES.add(new SurgeWave(player.serverLevel(), player, start, player.getLookAngle(), isHardcore(player)));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        // Обновление всех активных волн Всплеска (Surge)
        Iterator<SurgeWave> it = ACTIVE_SURGES.iterator();
        while (it.hasNext()) {
            SurgeWave wave = it.next();
            wave.ticksLeft--;
            Vec3 nextPos = wave.currentPos.add(wave.direction.scale(2.35));

            // Рисуем широкую горизонтальную дугу из неоновых частиц
            for (int i = -6; i <= 6; i++) {
                double offset = i * 0.28;
                double curveBack = (i * i) * 0.015;
                Vec3 pt = nextPos.add(wave.rightVec.scale(offset)).subtract(wave.direction.scale(curveBack));
                wave.level.sendParticles(
                        (Math.abs(i) % 3 == 0) ? CyberKatanaItem.SLASH_ORANGE : CyberKatanaItem.SLASH_CYAN,
                        pt.x, pt.y, pt.z, 1, 0.04, 0.04, 0.04, 0.0
                );
            }

            // Поражаем всех врагов на пути волны
            Player owner = wave.level.getPlayerByUUID(wave.ownerId);
            AABB hitBox = new AABB(wave.currentPos, nextPos).inflate(1.85, 1.15, 1.85);
            for (LivingEntity target : wave.level.getEntitiesOfClass(LivingEntity.class, hitBox)) {
                if (target.getUUID().equals(wave.ownerId) || target instanceof GhostCloneEntity) continue;
                if (!wave.hitIds.add(target.getId())) continue;

                float dmg = wave.hardcore ? 100.0F : 13.0F;
                if (owner != null) {
                    target.hurt(wave.level.damageSources().playerAttack(owner), dmg);
                } else {
                    target.hurt(wave.level.damageSources().magic(), dmg);
                }
                target.push(wave.direction.x * 0.7, 0.25, wave.direction.z * 0.7);
                wave.level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        target.getX(), target.getY() + 1.0, target.getZ(), 10, 0.3, 0.4, 0.3, 0.12);
            }

            // Останавливаем волну о сплошные стены
            if (!wave.level.getBlockState(net.minecraft.core.BlockPos.containing(nextPos)).isAir()
                    && wave.level.getBlockState(net.minecraft.core.BlockPos.containing(nextPos)).blocksMotion()) {
                wave.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, nextPos.x, nextPos.y, nextPos.z, 14, 0.3, 0.3, 0.3, 0.15);
                it.remove();
                continue;
            }

            wave.currentPos = nextPos;
            if (wave.ticksLeft <= 0) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        UUID uuid = player.getUUID();

        // 1. Окно парирования катаной: отражение всех летящих снарядов вокруг игрока
        int parryLeft = PARRY_TICKS.getOrDefault(uuid, 0);
        if (parryLeft > 0) {
            PARRY_TICKS.put(uuid, parryLeft - 1);
            if (player.getMainHandItem().is(ModItems.CYBER_KATANA.get())) {
                AABB deflectBox = player.getBoundingBox().inflate(2.75D);
                for (Projectile proj : player.serverLevel().getEntitiesOfClass(Projectile.class, deflectBox)) {
                    if (proj.getOwner() == player && proj.tickCount < 6) continue;
                    Vec3 reflectDir = player.getLookAngle().normalize();
                    double speed = Math.max(1.8D, proj.getDeltaMovement().length() * 1.9D);
                    proj.setOwner(player);
                    proj.setDeltaMovement(reflectDir.scale(speed));
                    proj.hasImpulse = true;
                    proj.hurtMarked = true;

                    player.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            proj.getX(), proj.getY(), proj.getZ(), 14, 0.2, 0.2, 0.2, 0.18);
                    ModMessages.sendToTrackingAndSelf(
                            new SpawnVfxS2CPacket(SpawnVfxS2CPacket.VFX_PARRY_DEFLECT, proj.position(), reflectDir, 1.0F), player);
                    player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                            ModSounds.PARRY.get(), SoundSource.PLAYERS, 0.9F, 1.85F);
                }
            }
        }

        // 2. Таймер 10-секундной невидимости от Голо-клона
        int invisTicks = player.getPersistentData().getInt(CLONE_INVIS_KEY);
        if (invisTicks > 0) {
            int nextInvis = invisTicks - 1;
            player.getPersistentData().putInt(CLONE_INVIS_KEY, nextInvis);
            if (nextInvis == 0) {
                player.removeEffect(MobEffects.INVISIBILITY);
                ModMessages.sendToTrackingAndSelf(new SyncCloneInvisS2CPacket(player.getId(), 0), player);
                player.serverLevel().sendParticles(GhostCloneEntity.HOLO_CYAN,
                        player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.3, 0.5, 0.3, 0.04);
                player.displayClientMessage(Component.literal("§7Невидимость закончилась — клон исчез."), true);
            }
        }

        // 3. Активное притягивание Крюком-кошкой (Grapple)
        GrapplePull grapple = ACTIVE_GRAPPLES.get(uuid);
        if (grapple != null) {
            grapple.ticksLeft--;
            Vec3 toAnchor = grapple.anchor.subtract(player.getEyePosition());
            double dist = toAnchor.length();
            player.fallDistance = 0.0F;

            if (dist < 2.3D || grapple.ticksLeft <= 0) {
                // В конце полёта — лёгкий подброс вверх, чтобы запрыгнуть на уступ
                Vec3 dir = dist > 0.1 ? toAnchor.normalize() : player.getLookAngle();
                player.setDeltaMovement(dir.x * 0.65, Math.max(0.46, dir.y * 0.55 + 0.25), dir.z * 0.65);
                player.hurtMarked = true;
                stopGrapple(player);
            } else {
                Vec3 pullVel = toAnchor.normalize().scale(1.48);
                player.setDeltaMovement(pullVel.x, pullVel.y + 0.10, pullVel.z);
                player.hurtMarked = true;
            }
        }

        // 4. Сенсорный буст (зависание в воздухе при удержании R)
        if (SENSORY_ACTIVE.contains(uuid)) {
            boolean grounded = player.onGround() || player.isInWater() || player.onClimbable();
            int used = SENSORY_HOVER_TICKS.getOrDefault(uuid, 0);
            if (grounded) {
                SENSORY_HOVER_TICKS.put(uuid, 0);
                player.setNoGravity(false);
            } else if (used < 55 && !player.getAbilities().flying && !player.isFallFlying()) {
                SENSORY_HOVER_TICKS.put(uuid, used + 1);
                player.setNoGravity(true);
                player.fallDistance = 0.0F;
            } else {
                player.setNoGravity(false);
            }
        } else {
            if (player.onGround() || player.isInWater() || player.onClimbable()) {
                SENSORY_HOVER_TICKS.put(uuid, 0);
            }
            if (player.isNoGravity() && !player.isSpectator()) {
                player.setNoGravity(false);
            }
        }

        // 5. Иммунитет к падению после паркур-приёмов до приземления
        if (player.getPersistentData().getBoolean(FALL_IMMUNE_KEY)) {
            player.fallDistance = 0.0F;
            if (!ACTIVE_GRAPPLES.containsKey(uuid) && !SENSORY_ACTIVE.contains(uuid)) {
                if (player.onGround() || player.isInWater() || player.onClimbable()) {
                    int grace = player.getPersistentData().getInt(FALL_GRACE_KEY) + 1;
                    if (grace >= 6) {
                        player.getPersistentData().putBoolean(FALL_IMMUNE_KEY, false);
                        player.getPersistentData().putInt(FALL_GRACE_KEY, 0);
                    } else {
                        player.getPersistentData().putInt(FALL_GRACE_KEY, grace);
                    }
                } else {
                    player.getPersistentData().putInt(FALL_GRACE_KEY, 0);
                }
            }
        }

        // 6. Пассивный бонус полного экзокостюма Ghostrunner
        if (isWearingFullExosuit(player) && player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 1, false, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 50, 0, false, false, false));
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (isFallImmune(player) || isWearingFullExosuit(player)) {
                event.setDistance(0.0F);
                event.setDamageMultiplier(0.0F);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        // Парирование ближних ударов катаной
        if (event.getEntity() instanceof ServerPlayer player
                && isParrying(player)
                && player.getMainHandItem().is(ModItems.CYBER_KATANA.get())
                && !event.getSource().is(DamageTypes.FALL)
                && !event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) {
            event.setCanceled(true);
            Entity attacker = event.getSource().getEntity();
            if (attacker instanceof LivingEntity livingAttacker) {
                Vec3 knock = livingAttacker.position().subtract(player.position()).normalize();
                livingAttacker.push(knock.x * 1.1, 0.35, knock.z * 1.1);
                livingAttacker.hurt(player.damageSources().playerAttack(player), 4.0F);
            }
            player.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    player.getX(), player.getY() + 1.2, player.getZ(), 18, 0.4, 0.4, 0.4, 0.2);
            ModMessages.sendToTrackingAndSelf(
                    new SpawnVfxS2CPacket(SpawnVfxS2CPacket.VFX_PARRY_DEFLECT, player.getEyePosition().add(player.getLookAngle().scale(1.0)), player.getLookAngle(), 1.0F), player);
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.PARRY.get(), SoundSource.PLAYERS, 1.0F, 1.65F);
            player.displayClientMessage(Component.literal("§b[ПАРИРОВАНИЕ!]"), true);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof Player player
                && event.getSource().is(DamageTypes.FALL)
                && (isFallImmune(player) || isWearingFullExosuit(player))) {
            event.setCanceled(true);
            return;
        }

        // Хардкор-режим Ghostrunner: 1 удар катаной = смерть врага, но и враги наносят смертельный урон
        if (event.getSource().getEntity() instanceof Player attacker
                && isHardcore(attacker)
                && attacker.getMainHandItem().is(ModItems.CYBER_KATANA.get())) {
            event.setAmount(100.0F);
        }

        if (event.getEntity() instanceof Player victim
                && isHardcore(victim)
                && !event.getSource().is(DamageTypes.FALL)) {
            event.setAmount(Math.max(event.getAmount(), 40.0F));
        }
    }

    @SubscribeEvent
    public static void onEntitySize(EntityEvent.Size event) {
        if (event.getEntity() instanceof Player player && isSliding(player)) {
            event.setNewSize(EntityDimensions.scalable(0.6F, 0.90F));
            event.setNewEyeHeight(0.65F);
        }
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.getNewTarget() instanceof Player player && isCloneInvisible(player)) {
            event.setCanceled(true);
        }
    }

    // Бесшумные шаги в режиме невидимости от клона
    @SubscribeEvent
    public static void onPlaySoundAtEntity(PlayLevelSoundEvent.AtEntity event) {
        if (event.getEntity() instanceof Player player && isCloneInvisible(player)) {
            if (isFootstepSound(event.getSound().unwrapKey().map(ResourceKey::location).orElse(null))) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlaySoundAtPosition(PlayLevelSoundEvent.AtPosition event) {
        ResourceLocation loc = event.getSound().unwrapKey().map(ResourceKey::location).orElse(null);
        if (!isFootstepSound(loc)) return;
        Level level = event.getLevel();
        if (level == null) return;
        Vec3 pos = event.getPosition();
        for (Player player : level.players()) {
            if (isCloneInvisible(player) && player.position().distanceToSqr(pos) < 5.0D) {
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onVanillaGameEvent(VanillaGameEvent event) {
        if (event.getCause() instanceof Player player && isCloneInvisible(player)) {
            GameEvent ge = event.getVanillaEvent();
            if (ge == GameEvent.STEP || ge == GameEvent.HIT_GROUND) {
                event.setCanceled(true);
            }
        }
    }

    private static boolean isFootstepSound(ResourceLocation loc) {
        if (loc == null) return false;
        String p = loc.getPath();
        return p.endsWith(".step") || p.contains("step.");
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        boolean unlocked = event.getOriginal().getPersistentData().getBoolean(UNLOCKED_KEY);
        boolean hardcore = event.getOriginal().getPersistentData().getBoolean(HARDCORE_KEY);
        event.getEntity().getPersistentData().putBoolean(UNLOCKED_KEY, unlocked);
        event.getEntity().getPersistentData().putBoolean(HARDCORE_KEY, hardcore);
        event.getEntity().getPersistentData().putInt(CLONE_INVIS_KEY, 0);
        event.getEntity().getPersistentData().putBoolean(SLIDE_KEY, false);
        event.getEntity().getPersistentData().putBoolean(FALL_IMMUNE_KEY, false);
        cleanupTransient(event.getEntity().getUUID());
        event.getEntity().setNoGravity(false);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        cleanupTransient(event.getEntity().getUUID());
        event.getEntity().setNoGravity(false);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.setNoGravity(false);
            sp.getPersistentData().putBoolean(SLIDE_KEY, false);
            syncState(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.setNoGravity(false);
            syncState(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            cleanupTransient(sp.getUUID());
            sp.setNoGravity(false);
            syncState(sp);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer tracked && event.getEntity() instanceof ServerPlayer viewer) {
            ModMessages.sendToPlayer(
                    new SyncCloneInvisS2CPacket(tracked.getId(), tracked.getPersistentData().getInt(CLONE_INVIS_KEY)),
                    viewer
            );
        }
    }

    private static void cleanupTransient(UUID uuid) {
        PARRY_TICKS.remove(uuid);
        SENSORY_HOVER_TICKS.remove(uuid);
        SENSORY_ACTIVE.remove(uuid);
        ACTIVE_GRAPPLES.remove(uuid);
    }
}
