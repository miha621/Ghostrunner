package com.ghostrunner.mod.command;

import com.ghostrunner.mod.GhostrunnerMod;
import com.ghostrunner.mod.data.RunnerData;
import com.ghostrunner.mod.entity.GhostCloneEntity;
import com.ghostrunner.mod.item.ModItems;
import com.ghostrunner.mod.sound.ModSounds;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GhostrunnerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("aura-sila-runner")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            unlockRunnerAbilities(player);
                            return 1;
                        })
        );

        event.getDispatcher().register(
                Commands.literal("ghostrunner-betoTest")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            giveRunnerGear(player);
                            return 1;
                        })
        );

        event.getDispatcher().register(
                Commands.literal("ghostrunner-hardcore")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            toggleHardcore(player);
                            return 1;
                        })
        );
    }

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        String text = event.getRawText().trim();
        if (text.equals("aura-sila-runner")) {
            event.setCanceled(true);
            unlockRunnerAbilities(event.getPlayer());
        } else if (text.equals("ghostrunner-betoTest")) {
            event.setCanceled(true);
            giveRunnerGear(event.getPlayer());
        } else if (text.equals("ghostrunner-hardcore")) {
            event.setCanceled(true);
            toggleHardcore(event.getPlayer());
        }
    }

    private static void unlockRunnerAbilities(ServerPlayer player) {
        RunnerData.grantAbilities(player);

        ServerLevel level = player.serverLevel();
        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();

        for (int i = 0; i < 36; i++) {
            double angle = i * 0.45;
            double r = 1.1 - (i / 36.0) * 0.6;
            double y = (i / 36.0) * 2.1;
            level.sendParticles(GhostCloneEntity.HOLO_CYAN,
                    px + Math.cos(angle) * r, py + y, pz + Math.sin(angle) * r,
                    1, 0, 0, 0, 0.01);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, px, py + 1.0, pz, 28, 0.4, 0.6, 0.4, 0.15);
        level.playSound(null, px, py, pz, ModSounds.UNLOCK.get(), SoundSource.PLAYERS, 1.0F, 1.25F);

        player.displayClientMessage(Component.literal("§b[GHOSTRUNNER] §fПротокол активирован! Все способности открыты."), true);
    }

    private static void giveRunnerGear(ServerPlayer player) {
        equipOrGive(player, EquipmentSlot.HEAD, new ItemStack(ModItems.RUNNER_HELMET.get()));
        equipOrGive(player, EquipmentSlot.CHEST, new ItemStack(ModItems.RUNNER_CHESTPLATE.get()));
        equipOrGive(player, EquipmentSlot.LEGS, new ItemStack(ModItems.RUNNER_LEGGINGS.get()));
        equipOrGive(player, EquipmentSlot.FEET, new ItemStack(ModItems.RUNNER_BOOTS.get()));

        ItemStack katana = new ItemStack(ModItems.CYBER_KATANA.get());
        if (!player.getInventory().add(katana)) {
            player.drop(katana, false);
        }

        ServerLevel level = player.serverLevel();
        level.sendParticles(GhostCloneEntity.HOLO_CYAN, player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.45, 0.7, 0.45, 0.04);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.4, 0.6, 0.4, 0.1);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.PLAYERS, 1.0F, 1.25F);

        player.displayClientMessage(Component.literal("§b[GHOSTRUNNER] §6Выдан экзокостюм и Кибер-катана Джека."), true);
    }

    private static void toggleHardcore(ServerPlayer player) {
        boolean next = !RunnerData.isHardcore(player);
        RunnerData.setHardcore(player, next);
        if (next) {
            player.displayClientMessage(Component.literal("§c[ХАРДКОР ВКЛ] §fКатана убивает с 1 удара — но и вы смертельно уязвимы!"), true);
        } else {
            player.displayClientMessage(Component.literal("§7[ХАРДКОР ВЫКЛ] §fВозвращён стандартный баланс урона."), true);
        }
    }

    private static void equipOrGive(ServerPlayer player, EquipmentSlot slot, ItemStack stack) {
        if (player.getItemBySlot(slot).isEmpty()) {
            player.setItemSlot(slot, stack);
        } else if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
