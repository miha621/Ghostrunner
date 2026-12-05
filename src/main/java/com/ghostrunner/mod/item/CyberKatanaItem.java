package com.ghostrunner.mod.item;

import com.ghostrunner.mod.data.RunnerData;
import com.ghostrunner.mod.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

/**
 * Кибер-катана Джека:
 * - Высокая скорость взмаха и неоновый след дуги разреза.
 * - ПКМ активирует окно парирования (отражает стрелы, фаерболы и блокирует удары).
 * - В Хардкор-режиме (/ghostrunner-hardcore) убивает с одного удара.
 */
public class CyberKatanaItem extends SwordItem {
    public static final DustParticleOptions SLASH_CYAN =
            new DustParticleOptions(new Vector3f(0.10F, 0.94F, 1.00F), 0.95F);
    public static final DustParticleOptions SLASH_ORANGE =
            new DustParticleOptions(new Vector3f(1.00F, 0.45F, 0.12F), 0.85F);

    public CyberKatanaItem() {
        super(Tiers.NETHERITE, 5, -1.6F, new Properties()
                .stacksTo(1)
                .fireResistant()
                .rarity(Rarity.EPIC));
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            RunnerData.startParryWindow(sp, 14); // 0.7 секунды активного парирования
            sp.getCooldowns().addCooldown(this, 20); // 1.0 секунда перезарядки

            ServerLevel sl = sp.serverLevel();
            spawnSlashArc(sl, sp, true);
            sl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    ModSounds.DASH.get(), SoundSource.PLAYERS, 0.65F, 1.85F);
        }

        player.swing(hand, true);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (!entity.level().isClientSide && entity instanceof ServerPlayer sp) {
            spawnSlashArc(sp.serverLevel(), sp, false);
        }
        return false;
    }

    public static void spawnSlashArc(ServerLevel level, Player player, boolean isParry) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 up = new Vec3(0, 1, 0);
        Vec3 right = look.cross(up);
        if (right.lengthSqr() < 0.001) {
            right = new Vec3(1, 0, 0);
        } else {
            right = right.normalize();
        }
        Vec3 realUp = right.cross(look).normalize();

        double dist = isParry ? 1.35 : 1.75;
        int points = isParry ? 11 : 13;
        for (int i = 0; i < points; i++) {
            double t = (double) i / (points - 1) - 0.5; // -0.5 .. +0.5
            double angle = t * (isParry ? 1.5 : 1.9);
            Vec3 pos = eye.add(look.scale(dist * Math.cos(angle * 0.5)))
                    .add(right.scale(Math.sin(angle) * 1.15))
                    .add(realUp.scale(isParry ? (Math.cos(angle) * 0.25 - 0.1) : (-t * 0.65 - 0.1)));

            DustParticleOptions p = (i % 3 == 0) ? SLASH_ORANGE : SLASH_CYAN;
            level.sendParticles(p, pos.x, pos.y, pos.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Высокочастотный клинок Бегущего-призрака").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("[ПКМ] Парирование — отражает стрелы, фаерболы и удары").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Неразрушимая кибер-сталь").withStyle(ChatFormatting.DARK_GRAY));
    }
}
