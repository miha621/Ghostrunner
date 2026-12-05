package com.ghostrunner.mod.network;

import com.ghostrunner.mod.client.CyberVfxRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SpawnVfxS2CPacket {
    public static final int VFX_KATANA_SLASH = 0;
    public static final int VFX_PARRY_SHIELD = 1;
    public static final int VFX_PARRY_DEFLECT = 2;
    public static final int VFX_DASH_RING = 3;
    public static final int VFX_SURGE_WAVE = 4;
    public static final int VFX_TEMPEST_BLAST = 5;
    public static final int VFX_CLONE_DEPLOY = 6;

    private final int vfxType;
    private final double x, y, z;
    private final float dx, dy, dz;
    private final float extra;

    public SpawnVfxS2CPacket(int vfxType, Vec3 pos, Vec3 dir, float extra) {
        this.vfxType = vfxType;
        this.x = pos.x;
        this.y = pos.y;
        this.z = pos.z;
        this.dx = (float) dir.x;
        this.dy = (float) dir.y;
        this.dz = (float) dir.z;
        this.extra = extra;
    }

    public SpawnVfxS2CPacket(FriendlyByteBuf buf) {
        this.vfxType = buf.readInt();
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
        this.dx = buf.readFloat();
        this.dy = buf.readFloat();
        this.dz = buf.readFloat();
        this.extra = buf.readFloat();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(this.vfxType);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
        buf.writeFloat(this.dx);
        buf.writeFloat(this.dy);
        buf.writeFloat(this.dz);
        buf.writeFloat(this.extra);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        Vec3 pos = new Vec3(this.x, this.y, this.z);
        Vec3 dir = new Vec3(this.dx, this.dy, this.dz);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                CyberVfxRenderer.spawnVfx(this.vfxType, pos, dir, this.extra)
        );
    }
}
