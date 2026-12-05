package com.ghostrunner.mod.client.katana;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;

/**
 * Идеально выровненная объёмная 3D-модель Кибер-катаны Джека:
 * - Рукоять центрирована точно в ладони (x=0, z=0, y=0).
 * - Прямой монолитный тактический клинок идёт строго вверх по -Y (в руке +Y).
 * - Режущая кромка и светящееся лезвие смотрят строго вперёд (+Z модели -> -Z в руке).
 * - Отсутствуют перекошенные сегменты и боковой завал.
 */
public class CyberKatanaModel extends Model {
    private final ModelPart solidGroup;
    private final ModelPart glowGroup;

    public CyberKatanaModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.solidGroup = root.getChild("solid");
        this.glowGroup = root.getChild("glow");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition solid = root.addOrReplaceChild("solid", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition glow = root.addOrReplaceChild("glow", CubeListBuilder.create(), PartPose.ZERO);

        // 1. РУКОЯТЬ, НАВЕРШИЕ И КИБЕР-ГАРДА (ЦЕНТР В 0, 0, 0)
        solid.addOrReplaceChild("tsuka_grip",
                CubeListBuilder.create().texOffs(0, 64).addBox(-0.62F, -1.6F, -0.88F, 1.24F, 7.2F, 1.76F),
                PartPose.ZERO);
        solid.addOrReplaceChild("pommel_cap",
                CubeListBuilder.create().texOffs(96, 64).addBox(-0.76F, 5.55F, -1.04F, 1.52F, 1.05F, 2.08F),
                PartPose.ZERO);
        solid.addOrReplaceChild("pommel_accent_ring",
                CubeListBuilder.create().texOffs(64, 64).addBox(-0.82F, 5.10F, -1.08F, 1.64F, 0.42F, 2.16F),
                PartPose.ZERO);
        solid.addOrReplaceChild("pommel_loop",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.32F, 6.55F, -0.58F, 0.64F, 0.85F, 1.16F),
                PartPose.ZERO);

        solid.addOrReplaceChild("fuchi_collar",
                CubeListBuilder.create().texOffs(96, 76).addBox(-0.76F, -2.35F, -1.04F, 1.52F, 0.80F, 2.08F),
                PartPose.ZERO);
        solid.addOrReplaceChild("tsuba_main",
                CubeListBuilder.create().texOffs(96, 64).addBox(-1.45F, -3.10F, -2.25F, 2.90F, 0.78F, 4.50F),
                PartPose.ZERO);
        solid.addOrReplaceChild("tsuba_bevel_trim",
                CubeListBuilder.create().texOffs(64, 64).addBox(-1.60F, -2.92F, -1.55F, 3.20F, 0.42F, 3.10F),
                PartPose.ZERO);

        solid.addOrReplaceChild("habaki_housing",
                CubeListBuilder.create().texOffs(96, 84).addBox(-0.64F, -6.45F, -1.20F, 1.28F, 3.40F, 2.40F),
                PartPose.ZERO);
        solid.addOrReplaceChild("habaki_clamp",
                CubeListBuilder.create().texOffs(64, 64).addBox(-0.82F, -5.55F, -0.65F, 1.64F, 1.25F, 1.30F),
                PartPose.ZERO);

        // 2. РОВНЫЙ МОНОЛИТНЫЙ КЛИНОК (ОБУХ НА -Z, РЕЖУЩАЯ КРОМКА НА +Z = ВПЕРЁД)
        solid.addOrReplaceChild("blade_spine_main",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.38F, -26.8F, -1.12F, 0.76F, 20.6F, 1.08F),
                PartPose.ZERO);
        solid.addOrReplaceChild("blade_body_main",
                CubeListBuilder.create().texOffs(64, 0).addBox(-0.24F, -27.4F, -0.10F, 0.48F, 21.2F, 1.05F),
                PartPose.ZERO);
        solid.addOrReplaceChild("blade_tip_lower",
                CubeListBuilder.create().texOffs(64, 24).addBox(-0.22F, -29.6F, -0.82F, 0.44F, 2.8F, 1.62F),
                PartPose.ZERO);
        solid.addOrReplaceChild("blade_tip_mid",
                CubeListBuilder.create().texOffs(64, 34).addBox(-0.18F, -31.2F, -0.58F, 0.36F, 1.8F, 1.15F),
                PartPose.ZERO);
        solid.addOrReplaceChild("blade_tip_point",
                CubeListBuilder.create().texOffs(64, 44).addBox(-0.14F, -32.4F, -0.35F, 0.28F, 1.4F, 0.62F),
                PartPose.ZERO);

        // 3. СВЕТЯЩАЯСЯ НЕОНОВАЯ ПЛАЗМЕННАЯ КРОМКА (+Z = СТРОГО ВПЕРЁД)
        glow.addOrReplaceChild("neon_edge_main",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.12F, -27.4F, 0.88F, 0.24F, 21.2F, 0.36F),
                PartPose.ZERO);
        glow.addOrReplaceChild("neon_edge_tip_1",
                CubeListBuilder.create().texOffs(0, 20).addBox(-0.11F, -29.6F, 0.68F, 0.22F, 2.3F, 0.36F),
                PartPose.ZERO);
        glow.addOrReplaceChild("neon_edge_tip_2",
                CubeListBuilder.create().texOffs(0, 30).addBox(-0.10F, -31.2F, 0.42F, 0.20F, 1.7F, 0.32F),
                PartPose.ZERO);
        glow.addOrReplaceChild("neon_edge_tip_3",
                CubeListBuilder.create().texOffs(0, 38).addBox(-0.09F, -32.4F, 0.16F, 0.18F, 1.3F, 0.28F),
                PartPose.ZERO);

        glow.addOrReplaceChild("neon_fuller",
                CubeListBuilder.create().texOffs(8, 0).addBox(-0.32F, -25.8F, -0.18F, 0.64F, 19.2F, 0.22F),
                PartPose.ZERO);

        glow.addOrReplaceChild("habaki_core_glow",
                CubeListBuilder.create().texOffs(34, 0).addBox(-0.72F, -4.85F, 0.05F, 1.44F, 0.68F, 1.05F),
                PartPose.ZERO);
        glow.addOrReplaceChild("tsuba_core_glow",
                CubeListBuilder.create().texOffs(34, 16).addBox(-0.30F, -2.92F, 2.08F, 0.60F, 0.40F, 0.32F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    public void renderSolid(PoseStack poseStack, VertexConsumer vc, int light, int overlay) {
        this.solidGroup.render(poseStack, vc, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void renderGlow(PoseStack poseStack, VertexConsumer vc, int light, int overlay, float pulse) {
        this.glowGroup.render(poseStack, vc, light, overlay, pulse, pulse, 1.0F, 0.94F);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vc, int light, int overlay,
                               float r, float g, float b, float a) {
        this.solidGroup.render(poseStack, vc, light, overlay, r, g, b, a);
    }
}
