package com.ghostrunner.mod.network;

import com.ghostrunner.mod.client.ClientRunnerState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncCloneInvisS2CPacket {
    private final int playerId;
    private final int invisTicks;

    public SyncCloneInvisS2CPacket(int playerId, int invisTicks) {
        this.playerId = playerId;
        this.invisTicks = invisTicks;
    }

    public SyncCloneInvisS2CPacket(FriendlyByteBuf buf) {
        this.playerId = buf.readInt();
        this.invisTicks = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(this.playerId);
        buf.writeInt(this.invisTicks);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientRunnerState.handleCloneInvisSync(this.playerId, this.invisTicks)
        );
    }
}
