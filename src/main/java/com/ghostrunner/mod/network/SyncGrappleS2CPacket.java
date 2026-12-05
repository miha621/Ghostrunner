package com.ghostrunner.mod.network;

import com.ghostrunner.mod.client.ClientRunnerState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncGrappleS2CPacket {
    private final int playerId;
    private final boolean active;
    private final double x, y, z;

    public SyncGrappleS2CPacket(int playerId, boolean active, Vec3 anchor) {
        this.playerId = playerId;
        this.active = active;
        this.x = anchor.x;
        this.y = anchor.y;
        this.z = anchor.z;
    }

    public SyncGrappleS2CPacket(FriendlyByteBuf buf) {
        this.playerId = buf.readInt();
        this.active = buf.readBoolean();
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(this.playerId);
        buf.writeBoolean(this.active);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        Vec3 anchor = new Vec3(this.x, this.y, this.z);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientRunnerState.handleGrappleSync(this.playerId, this.active, anchor)
        );
    }
}
