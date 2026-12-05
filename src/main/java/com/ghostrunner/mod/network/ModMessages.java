package com.ghostrunner.mod.network;

import com.ghostrunner.mod.GhostrunnerMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {
    private static SimpleChannel INSTANCE;
    private static int packetId = 0;

    private static int id() {
        return packetId++;
    }

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(GhostrunnerMod.MOD_ID, "messages"))
                .networkProtocolVersion(() -> "2.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();

        INSTANCE = net;

        net.messageBuilder(RunnerActionC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(RunnerActionC2SPacket::new)
                .encoder(RunnerActionC2SPacket::toBytes)
                .consumerMainThread(RunnerActionC2SPacket::handle)
                .add();

        net.messageBuilder(SyncRunnerStateS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncRunnerStateS2CPacket::new)
                .encoder(SyncRunnerStateS2CPacket::toBytes)
                .consumerMainThread(SyncRunnerStateS2CPacket::handle)
                .add();

        net.messageBuilder(SyncCloneInvisS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncCloneInvisS2CPacket::new)
                .encoder(SyncCloneInvisS2CPacket::toBytes)
                .consumerMainThread(SyncCloneInvisS2CPacket::handle)
                .add();

        net.messageBuilder(SyncGrappleS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncGrappleS2CPacket::new)
                .encoder(SyncGrappleS2CPacket::toBytes)
                .consumerMainThread(SyncGrappleS2CPacket::handle)
                .add();

        net.messageBuilder(SyncCooldownS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncCooldownS2CPacket::new)
                .encoder(SyncCooldownS2CPacket::toBytes)
                .consumerMainThread(SyncCooldownS2CPacket::handle)
                .add();

        net.messageBuilder(SpawnVfxS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SpawnVfxS2CPacket::new)
                .encoder(SpawnVfxS2CPacket::toBytes)
                .consumerMainThread(SpawnVfxS2CPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        if (INSTANCE != null) {
            INSTANCE.sendToServer(message);
        }
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        if (INSTANCE != null) {
            INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }

    public static <MSG> void sendToTrackingAndSelf(MSG message, ServerPlayer player) {
        if (INSTANCE != null) {
            INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), message);
        }
    }
}
