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
 * Детализированная объёмная 3D-модель Кибер-катаны Джека с естественным изгибом клинка,
 * оплёткой цука, кибер-гардой цуба, силовым конденсатором и светящейся неоновой кромкой.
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

        // =====================================================================
        // 1. РУКОЯТЬ (ЦУКА), НАВЕРШИЕ (КАСИРА) И КИБЕР-ГАРДА (ЦУБА)
        // =====================================================================
        // Рукоять с ромбовидной оплёткой (вверх по -Y в системе ModelPart)
        solid.addOrReplaceChild("tsuka_grip",
                CubeListBuilder.create().texOffs(0, 64).addBox(-0.68F, -0.5F, -0.95F, 1.36F, 7.6F, 1.90F),
                PartPose.ZERO);
        // Нижнее навершие (касира) + кибер-кольцо темляка
        solid.addOrReplaceChild("pommel_cap",
                CubeListBuilder.create().texOffs(96, 64).addBox(-0.82F, 6.95F, -1.12F, 1.64F, 1.05F, 2.24F),
                PartPose.ZERO);
        solid.addOrReplaceChild("pommel_orange_ring",
                CubeListBuilder.create().texOffs(64, 64).addBox(-0.88F, 6.45F, -1.16F, 1.76F, 0.45F, 2.32F),
                PartPose.ZERO);
        solid.addOrReplaceChild("pommel_loop",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.35F, 7.95F, -0.65F, 0.70F, 0.95F, 1.30F),
                PartPose.ZERO);

        // Верхняя оковка рукояти (фути)
        solid.addOrReplaceChild("fuchi_collar",
                CubeListBuilder.create().texOffs(96, 76).addBox(-0.82F, -1.25F, -1.12F, 1.64F, 0.85F, 2.24F),
                PartPose.ZERO);

        // Объёмная многослойная кибер-цуба (гарда катаны)
        solid.addOrReplaceChild("tsuba_main",
                CubeListBuilder.create().texOffs(96, 64).addBox(-1.65F, -2.05F, -2.45F, 3.30F, 0.82F, 4.90F),
                PartPose.ZERO);
        solid.addOrReplaceChild("tsuba_bevel_trim",
                CubeListBuilder.create().texOffs(64, 64).addBox(-1.82F, -1.85F, -1.65F, 3.64F, 0.44F, 3.30F),
                PartPose.ZERO);
        solid.addOrReplaceChild("tsuba_front_fin",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.55F, -3.15F, -2.85F, 1.10F, 1.35F, 1.15F),
                PartPose.rotation(-0.22F, 0.0F, 0.0F));

        // Силовой конденсатор у основания клинка (хабаки + карбоновый кожух)
        solid.addOrReplaceChild("habaki_housing",
                CubeListBuilder.create().texOffs(96, 84).addBox(-0.68F, -5.25F, -1.28F, 1.36F, 3.25F, 2.56F),
                PartPose.ZERO);
        solid.addOrReplaceChild("habaki_clamp_l",
                CubeListBuilder.create().texOffs(64, 64).addBox(-0.88F, -4.45F, -0.55F, 1.76F, 1.35F, 1.35F),
                PartPose.ZERO);

        // =====================================================================
        // 2. ТРЁХСЕГМЕНТНЫЙ ИЗОГНУТЫЙ КЛИНОК (СПИНКА + ТЕЛО + ОСТРИЁ КИССАКИ)
        // =====================================================================
        // Сегмент 1 (нижняя треть клинка)
        solid.addOrReplaceChild("blade_spine_1",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.42F, -13.2F, 0.10F, 0.84F, 8.3F, 1.18F),
                PartPose.ZERO);
        solid.addOrReplaceChild("blade_body_1",
                CubeListBuilder.create().texOffs(64, 0).addBox(-0.26F, -13.2F, -0.92F, 0.52F, 8.3F, 1.10F),
                PartPose.ZERO);

        // Сегмент 2 (средняя треть — лёгкий изгиб назад по +Z)
        solid.addOrReplaceChild("blade_spine_2",
                CubeListBuilder.create().texOffs(0, 12).addBox(-0.40F, -21.2F, 0.28F, 0.80F, 8.2F, 1.12F),
                PartPose.rotation(-0.032F, 0.0F, 0.0F));
        solid.addOrReplaceChild("blade_body_2",
                CubeListBuilder.create().texOffs(64, 12).addBox(-0.24F, -21.2F, -0.72F, 0.48F, 8.2F, 1.06F),
                PartPose.rotation(-0.032F, 0.0F, 0.0F));

        // Сегмент 3 (верхняя треть — более выраженный сабельный изгиб катаны)
        solid.addOrReplaceChild("blade_spine_3",
                CubeListBuilder.create().texOffs(0, 24).addBox(-0.36F, -28.4F, 0.72F, 0.72F, 7.6F, 1.02F),
                PartPose.rotation(-0.068F, 0.0F, 0.0F));
        solid.addOrReplaceChild("blade_body_3",
                CubeListBuilder.create().texOffs(64, 24).addBox(-0.22F, -28.4F, -0.22F, 0.44F, 7.6F, 1.00F),
                PartPose.rotation(-0.068F, 0.0F, 0.0F));

        // Острое скошенное остриё (киссаки)
        solid.addOrReplaceChild("blade_tip_base",
                CubeListBuilder.create().texOffs(64, 36).addBox(-0.20F, -31.2F, 1.18F, 0.40F, 3.2F, 1.38F),
                PartPose.rotation(-0.11F, 0.0F, 0.0F));
        solid.addOrReplaceChild("blade_tip_point",
                CubeListBuilder.create().texOffs(64, 44).addBox(-0.15F, -33.0F, 1.75F, 0.30F, 2.2F, 0.85F),
                PartPose.rotation(-0.20F, 0.0F, 0.0F));

        // =====================================================================
        // 3. СВЕТЯЩАЯСЯ НЕОНОВАЯ ПЛАЗМЕННАЯ КРОМКА И ЭНЕРГОЯДРО (FULL_BRIGHT)
        // =====================================================================
        // Плазменная бирюзовая режущая кромка вдоль всех 3 сегментов и острия (левая половина текстуры: u=0..31)
        glow.addOrReplaceChild("neon_edge_1",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.14F, -13.2F, -1.24F, 0.28F, 8.2F, 0.42F),
                PartPose.ZERO);
        glow.addOrReplaceChild("neon_edge_2",
                CubeListBuilder.create().texOffs(0, 10).addBox(-0.14F, -21.2F, -1.04F, 0.28F, 8.2F, 0.42F),
                PartPose.rotation(-0.032F, 0.0F, 0.0F));
        glow.addOrReplaceChild("neon_edge_3",
                CubeListBuilder.create().texOffs(0, 20).addBox(-0.13F, -28.4F, -0.54F, 0.26F, 7.6F, 0.40F),
                PartPose.rotation(-0.068F, 0.0F, 0.0F));
        glow.addOrReplaceChild("neon_edge_tip",
                CubeListBuilder.create().texOffs(0, 30).addBox(-0.11F, -33.1F, 1.48F, 0.22F, 4.9F, 0.42F),
                PartPose.rotation(-0.16F, 0.0F, 0.0F));

        // Светящаяся энергетическая канавка (дол) по бокам клинка
        glow.addOrReplaceChild("neon_fuller_1",
                CubeListBuilder.create().texOffs(8, 0).addBox(-0.34F, -13.0F, -0.25F, 0.68F, 7.8F, 0.24F),
                PartPose.ZERO);
        glow.addOrReplaceChild("neon_fuller_2",
                CubeListBuilder.create().texOffs(8, 12).addBox(-0.32F, -20.8F, -0.05F, 0.64F, 7.8F, 0.24F),
                PartPose.rotation(-0.032F, 0.0F, 0.0F));

        // Оранжевые светящиеся индикаторы энергоядра на хабаки и гарде (правая половина текстуры: u=32..63)
        glow.addOrReplaceChild("habaki_core_glow",
                CubeListBuilder.create().texOffs(34, 0).addBox(-0.76F, -3.75F, -1.12F, 1.52F, 0.72F, 1.15F),
                PartPose.ZERO);
        glow.addOrReplaceChild("tsuba_core_glow",
                CubeListBuilder.create().texOffs(34, 16).addBox(-0.32F, -1.85F, -2.58F, 0.64F, 0.42F, 0.35F),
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
