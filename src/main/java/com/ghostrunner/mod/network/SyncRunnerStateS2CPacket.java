package com.ghostrunner.mod.network;

import com.ghostrunner.mod.client.ClientRunnerState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncRunnerStateS2CPacket {
    private final boolean unlocked;
    private final boolean hardcore;

    public SyncRunnerStateS2CPacket(boolean unlocked, boolean hardcore) {
        this.unlocked = unlocked;
        this.hardcore = hardcore;
    }

    public SyncRunnerStateS2CPacket(FriendlyByteBuf buf) {
        this.unlocked = buf.readBoolean();
        this.hardcore = buf.readBoolean();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(this.unlocked);
        buf.writeBoolean(this.hardcore);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientRunnerState.handleStateSync(this.unlocked, this.hardcore)
        );
    }
}
