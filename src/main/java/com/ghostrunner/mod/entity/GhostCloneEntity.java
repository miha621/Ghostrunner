package com.ghostrunner.mod.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.UUID;

/**
 * Голографическая копия игрока (живёт ровно 10 секунд = 200 тиков).
 * Копирует скин, броню и оружие владельца, отвлекает враждебных мобов и исчезает в неоновых искрах.
 */
public class GhostCloneEntity extends PathfinderMob {
    public static final int LIFETIME_TICKS = 200; // 10 секунд
    public static final DustParticleOptions HOLO_CYAN =
            new DustParticleOptions(new Vector3f(0.10F, 0.92F, 1.00F), 0.85F);

    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(GhostCloneEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> REMAINING_TICKS =
            SynchedEntityData.defineId(GhostCloneEntity.class, EntityDataSerializers.INT);

    public GhostCloneEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setNoAi(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OWNER_UUID, Optional.empty());
        this.entityData.define(REMAINING_TICKS, LIFETIME_TICKS);
    }

    public void setOwnerUUID(UUID uuid) {
        this.entityData.set(OWNER_UUID, Optional.ofNullable(uuid));
    }

    public Optional<UUID> getOwnerUUID() {
        return this.entityData.get(OWNER_UUID);
    }

    public int getRemainingTicks() {
        return this.entityData.get(REMAINING_TICKS);
    }

    public void setRemainingTicks(int ticks) {
        this.entityData.set(REMAINING_TICKS, ticks);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            int left = getRemainingTicks() - 1;
            setRemainingTicks(left);

            ServerLevel sl = (ServerLevel) this.level();
            if (left % 4 == 0) {
                sl.sendParticles(HOLO_CYAN, this.getX(), this.getY() + 1.0, this.getZ(), 2, 0.28, 0.55, 0.28, 0.01);
            }

            // Каждую секунду притягиваем агрессию ближайших мобов на клона
            if (left % 20 == 0) {
                for (Mob mob : sl.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(20.0D))) {
                    if (mob != this && !(mob instanceof GhostCloneEntity) && mob.getTarget() == null) {
                        mob.setTarget(this);
                    }
                }
            }

            if (left <= 0) {
                sl.sendParticles(HOLO_CYAN, this.getX(), this.getY() + 1.0, this.getZ(), 24, 0.35, 0.65, 0.35, 0.06);
                sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.5F);
                this.discard();
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide) {
            // При ударе по клону летят голографические искры, но клон держится все 10 секунд
            ServerLevel sl = (ServerLevel) this.level();
            sl.sendParticles(HOLO_CYAN, this.getX(), this.getY() + 1.0, this.getZ(), 10, 0.3, 0.5, 0.3, 0.05);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 0.6F, 1.8F);
        }
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        // Клон никогда не роняет экипировку
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        getOwnerUUID().ifPresent(uuid -> tag.putUUID("OwnerUUID", uuid));
        tag.putInt("RemainingTicks", getRemainingTicks());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("OwnerUUID")) {
            setOwnerUUID(tag.getUUID("OwnerUUID"));
        }
        if (tag.contains("RemainingTicks")) {
            setRemainingTicks(tag.getInt("RemainingTicks"));
        }
    }
}
