package com.ghostrunner.mod.network;

import com.ghostrunner.mod.client.ClientRunnerState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncCooldownS2CPacket {
    private final int action;
    private final int cooldownTicks;

    public SyncCooldownS2CPacket(int action, int cooldownTicks) {
        this.action = action;
        this.cooldownTicks = cooldownTicks;
    }

    public SyncCooldownS2CPacket(FriendlyByteBuf buf) {
        this.action = buf.readInt();
        this.cooldownTicks = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(this.action);
        buf.writeInt(this.cooldownTicks);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientRunnerState.handleCooldownSync(this.action, this.cooldownTicks)
        );
    }
}
