package com.ghostrunner.mod.client.armor;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

/**
 * Детализированная 3D-модель кибер-экзокостюма Ghostrunner:
 * - Шлем: аэродинамический карбоновый шлем с широким неоновым визором, антеннами и маской-респиратором.
 * - Кираса: карбоновые нагрудные пластины, неоновый спинной позвоночник-реактор, кибер-наплечники и наручи.
 * - Поножи: серво-бёдра с неоновыми полосами и титановые наколенники.
 * - Сапоги: паркур-ботинки с магнитными подошвами и голеностопными ускорителями.
 */
public class RunnerArmorModel extends HumanoidModel<LivingEntity> {
    private static final int CARBON_U = 0, CARBON_V = 0;
    private static final int TITAN_U = 64, TITAN_V = 0;
    private static final int NEON_U = 128, NEON_V = 0;
    private static final int ORANGE_U = 192, ORANGE_V = 0;
    private static final int UNDERSUIT_U = 0, UNDERSUIT_V = 64;
    private static final int SERVO_U = 128, SERVO_V = 64;

    public RunnerArmorModel(ModelPart root) {
        super(root);
    }

    private static MeshDefinition createEmptyHumanoidMesh() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));
        return mesh;
    }

    public static LayerDefinition createHelmetLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition head = mesh.getRoot().getChild("head");

        // Карбоновый купол шлема
        head.addOrReplaceChild("helmet_shell",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V).addBox(-4.5F, -8.6F, -4.5F, 9.0F, 8.8F, 9.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("helmet_top_crest",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-1.6F, -9.15F, -4.8F, 3.2F, 1.1F, 9.6F),
                PartPose.ZERO);
        // Широкий светящийся неоновый кибер-визор
        head.addOrReplaceChild("cyber_visor_glass",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V).addBox(-4.2F, -5.6F, -4.85F, 8.4F, 2.2F, 0.65F),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_brow_guard",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-4.6F, -6.5F, -5.05F, 9.2F, 1.1F, 1.4F),
                PartPose.rotation(0.08F, 0.0F, 0.0F));
        // Нижний тактический респиратор с оранжевыми акцентами
        head.addOrReplaceChild("chin_respirator",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-3.2F, -2.6F, -4.95F, 6.4F, 2.4F, 1.2F),
                PartPose.ZERO);
        head.addOrReplaceChild("ear_module_r",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V).addBox(-4.95F, -5.4F, -1.3F, 0.7F, 2.6F, 2.6F),
                PartPose.ZERO);
        head.addOrReplaceChild("ear_module_l",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V).addBox(4.25F, -5.4F, -1.3F, 0.7F, 2.6F, 2.6F),
                PartPose.ZERO);
        // Короткие кибер-антенны на затылке
        head.addOrReplaceChild("antenna_r",
                CubeListBuilder.create().texOffs(SERVO_U, SERVO_V).addBox(-4.85F, -9.6F, 0.6F, 0.45F, 4.4F, 0.45F),
                PartPose.rotation(-0.24F, 0.0F, 0.0F));
        head.addOrReplaceChild("antenna_l",
                CubeListBuilder.create().texOffs(SERVO_U, SERVO_V).addBox(4.4F, -9.6F, 0.6F, 0.45F, 4.4F, 0.45F),
                PartPose.rotation(-0.24F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    public static LayerDefinition createChestplateLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition rightArm = root.getChild("right_arm");
        PartDefinition leftArm = root.getChild("left_arm");

        // Базовый синтетический подкостюм и карбоновая кираса
        body.addOrReplaceChild("exo_core",
                CubeListBuilder.create().texOffs(UNDERSUIT_U, UNDERSUIT_V).addBox(-4.35F, 0.0F, -2.35F, 8.7F, 12.0F, 4.7F),
                PartPose.ZERO);
        body.addOrReplaceChild("chest_plate_upper",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V).addBox(-4.65F, 0.35F, -2.85F, 9.3F, 5.8F, 5.7F),
                PartPose.ZERO);
        body.addOrReplaceChild("chest_neon_core",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V).addBox(-1.35F, 1.9F, -3.02F, 2.7F, 2.1F, 0.4F),
                PartPose.ZERO);
        body.addOrReplaceChild("chest_collar",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-4.2F, -1.6F, 1.3F, 8.4F, 2.0F, 1.6F),
                PartPose.rotation(0.12F, 0.0F, 0.0F));

        // Спинной кибер-позвоночник с неоновыми ячейками (визитная карточка Ghostrunner)
        body.addOrReplaceChild("spine_housing",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-1.6F, 0.8F, 2.35F, 3.2F, 10.2F, 1.15F),
                PartPose.ZERO);
        for (int i = 0; i < 4; i++) {
            body.addOrReplaceChild("spine_node_" + i,
                    CubeListBuilder.create().texOffs(NEON_U, NEON_V).addBox(-0.85F, 1.5F + i * 2.25F, 3.35F, 1.7F, 1.25F, 0.35F),
                    PartPose.ZERO);
        }

        // Тактический пояс с оранжевым замком
        body.addOrReplaceChild("cyber_belt",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-4.7F, 9.8F, -2.75F, 9.4F, 2.0F, 5.5F),
                PartPose.ZERO);
        body.addOrReplaceChild("cyber_belt_buckle",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V).addBox(-1.4F, 9.95F, -3.02F, 2.8F, 1.65F, 0.5F),
                PartPose.ZERO);

        buildCyberArm(rightArm, true);
        buildCyberArm(leftArm, false);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildCyberArm(PartDefinition arm, boolean isRight) {
        float xMin = isRight ? -3.0F : -1.0F;
        float outerSign = isRight ? -1.0F : 1.0F;

        arm.addOrReplaceChild("arm_base",
                CubeListBuilder.create().texOffs(UNDERSUIT_U, UNDERSUIT_V).addBox(xMin - 0.35F, -2.2F, -2.35F, 4.7F, 10.6F, 4.7F),
                PartPose.ZERO);
        // Угловатый кибер-наплечник с неоновой полосой
        arm.addOrReplaceChild("shoulder_plate",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V).addBox(xMin - 0.85F, -2.6F, -2.75F, 5.7F, 3.6F, 5.5F),
                PartPose.rotation(0.0F, 0.0F, outerSign * 0.12F));
        arm.addOrReplaceChild("shoulder_neon",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V).addBox(xMin - 0.92F, -0.5F, -2.85F, 5.84F, 0.55F, 5.7F),
                PartPose.rotation(0.0F, 0.0F, outerSign * 0.12F));
        // Усиленный кибер-наруч предплечья
        arm.addOrReplaceChild("forearm_gauntlet",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(xMin - 0.55F, 4.8F, -2.55F, 5.1F, 4.9F, 5.1F),
                PartPose.ZERO);
        float stripX = isRight ? (xMin - 0.72F) : (xMin + 4.32F);
        arm.addOrReplaceChild("forearm_neon_strip",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V).addBox(stripX, 5.4F, -0.55F, 0.35F, 3.8F, 1.1F),
                PartPose.ZERO);
    }

    public static LayerDefinition createLeggingsLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition rightLeg = root.getChild("right_leg");
        PartDefinition leftLeg = root.getChild("left_leg");

        body.addOrReplaceChild("pelvis_armor",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V).addBox(-4.45F, 10.5F, -2.55F, 8.9F, 2.2F, 5.1F),
                PartPose.ZERO);

        buildCyberLeg(rightLeg, true);
        buildCyberLeg(leftLeg, false);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildCyberLeg(PartDefinition leg, boolean isRight) {
        leg.addOrReplaceChild("thigh_base",
                CubeListBuilder.create().texOffs(UNDERSUIT_U, UNDERSUIT_V).addBox(-2.25F, 0.0F, -2.25F, 4.5F, 8.8F, 4.5F),
                PartPose.ZERO);
        leg.addOrReplaceChild("thigh_plate",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V).addBox(-2.5F, 0.8F, -2.5F, 5.0F, 3.9F, 5.0F),
                PartPose.ZERO);
        float sideX = isRight ? -2.72F : 2.38F;
        leg.addOrReplaceChild("thigh_neon_rail",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V).addBox(sideX, 1.2F, -0.55F, 0.38F, 5.4F, 1.1F),
                PartPose.ZERO);
        leg.addOrReplaceChild("knee_guard",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-1.9F, 4.6F, -2.85F, 3.8F, 2.1F, 0.85F),
                PartPose.ZERO);
        leg.addOrReplaceChild("knee_accent",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V).addBox(-1.2F, 5.35F, -3.02F, 2.4F, 0.55F, 0.35F),
                PartPose.ZERO);
    }

    public static LayerDefinition createBootsLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        buildCyberBoot(root.getChild("right_leg"), true);
        buildCyberBoot(root.getChild("left_leg"), false);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildCyberBoot(PartDefinition leg, boolean isRight) {
        leg.addOrReplaceChild("boot_core",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V).addBox(-2.45F, 6.4F, -2.45F, 4.9F, 5.4F, 4.9F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_shin_guard",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-1.85F, 6.7F, -2.85F, 3.7F, 3.4F, 0.65F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_neon_coil",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V).addBox(-2.62F, 8.2F, -2.62F, 5.24F, 0.55F, 5.24F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_toe",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-2.3F, 10.1F, -3.45F, 4.6F, 1.7F, 1.35F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_mag_sole",
                CubeListBuilder.create().texOffs(SERVO_U, SERVO_V).addBox(-2.55F, 11.45F, -3.5F, 5.1F, 0.78F, 6.1F),
                PartPose.ZERO);
    }
}
