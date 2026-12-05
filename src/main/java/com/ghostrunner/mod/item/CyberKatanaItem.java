package com.ghostrunner.mod.item;

import com.ghostrunner.mod.client.katana.CyberKatanaItemRenderer;
import com.ghostrunner.mod.data.RunnerData;
import com.ghostrunner.mod.network.ModMessages;
import com.ghostrunner.mod.network.SpawnVfxS2CPacket;
import com.ghostrunner.mod.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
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
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.function.Consumer;

/**
 * Объёмная 3D Кибер-катана Джека:
 * - Светящаяся плазменная кромка (3D-модель с custom renderer).
 * - Объёмная 3D-дуга неонового разреза при каждом взмахе.
 * - ПКМ активирует 3D-щит парирования (отражает стрелы, фаерболы и блокирует удары).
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
            sp.getCooldowns().addCooldown(this, 20);

            ServerLevel sl = sp.serverLevel();
            Vec3 shieldPos = sp.getEyePosition().add(sp.getLookAngle().scale(1.15));
            ModMessages.sendToTrackingAndSelf(
                    new SpawnVfxS2CPacket(SpawnVfxS2CPacket.VFX_PARRY_SHIELD, shieldPos, sp.getLookAngle(), 1.0F), sp);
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
            float tilt = (sp.tickCount % 2 == 0) ? 0.38F : -0.38F;
            ModMessages.sendToTrackingAndSelf(
                    new SpawnVfxS2CPacket(SpawnVfxS2CPacket.VFX_KATANA_SLASH,
                            sp.getEyePosition().add(0, -0.15, 0), sp.getLookAngle(), tilt), sp);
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

        double dist = isParry ? 1.35 : 1.85;
        int points = isParry ? 9 : 11;
        for (int i = 0; i < points; i++) {
            double t = (double) i / (points - 1) - 0.5;
            double angle = t * (isParry ? 1.4 : 1.9);
            Vec3 pos = eye.add(look.scale(dist * Math.cos(angle * 0.5)))
                    .add(right.scale(Math.sin(angle) * 1.25))
                    .add(realUp.scale(isParry ? (Math.cos(angle) * 0.25 - 0.1) : (-t * 0.65 - 0.1)));

            DustParticleOptions p = (i % 3 == 0) ? SLASH_ORANGE : SLASH_CYAN;
            level.sendParticles(p, pos.x, pos.y, pos.z, 1, 0.03, 0.03, 0.03, 0.0);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Объёмный высокочастотный клинок Бегущего-призрака").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("[ПКМ] 3D-щит парирования — отражает стрелы, фаерболы и удары").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Неразрушимая кибер-сталь с плазменной кромкой").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private CyberKatanaItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new CyberKatanaItemRenderer();
                }
                return this.renderer;
            }
        });
    }
}
