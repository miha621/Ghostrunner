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
 * Переработанная с нуля, полностью безбаговая 3D-модель брони Джека (Ghostrunner):
 * - 512x512 HD-текстура (2x плотность пикселей на единицу в LayerDefinition 256x256)
 *   с точной погранной прорисовкой (V-визор, белый логотип ///, бордовая сторона куртки,
 *   красная подкладка с шевронами, золотая X-перевязь и золотая механическая рука).
 * - Все слои строго разделены по координатам (полностью исключён Z-fighting на куртке и поясе).
 * - Все наклонённые элементы используют правильные локальные пивоты (PartPose.offsetAndRotation).
 */
public class RunnerArmorModel extends HumanoidModel<LivingEntity> {
    private static final int SW_CLOTH_U = 0,     SW_CLOTH_V = 64;
    private static final int SW_BURGUNDY_U = 64, SW_BURGUNDY_V = 64;
    private static final int SW_CRIMSON_U = 128, SW_CRIMSON_V = 64;
    private static final int SW_CARBON_U = 192,  SW_CARBON_V = 64;
    private static final int SW_GOLD_U = 0,      SW_GOLD_V = 128;
    private static final int SW_STEEL_U = 64,    SW_STEEL_V = 128;
    private static final int SW_BELT_U = 128,    SW_BELT_V = 128;
    private static final int SW_SOLE_U = 192,    SW_SOLE_V = 128;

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

    // 1. ШЛЕМ + КАПЮШОН НИНДЗЯ + HD V-ВИЗОР (СО 2-ГО ИЗОБРАЖЕНИЯ)
    public static LayerDefinition createHelmetLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition head = mesh.getRoot().getChild("head");

        head.addOrReplaceChild("helmet_core",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.35F)),
                PartPose.ZERO);

        head.addOrReplaceChild("helmet_brow_bevel",
                CubeListBuilder.create().texOffs(SW_STEEL_U, SW_STEEL_V)
                        .addBox(-3.6F, -7.65F, -4.68F, 7.2F, 0.85F, 0.30F),
                PartPose.ZERO);
        head.addOrReplaceChild("helmet_chin_bevel",
                CubeListBuilder.create().texOffs(SW_STEEL_U, SW_STEEL_V + 8)
                        .addBox(-2.2F, -1.55F, -4.65F, 4.4F, 1.35F, 0.28F),
                PartPose.ZERO);

        head.addOrReplaceChild("hood_top",
                CubeListBuilder.create().texOffs(SW_CLOTH_U, SW_CLOTH_V)
                        .addBox(-4.95F, -9.15F, -4.75F, 9.90F, 0.78F, 9.85F),
                PartPose.ZERO);
        head.addOrReplaceChild("hood_peak",
                CubeListBuilder.create().texOffs(SW_CLOTH_U + 8, SW_CLOTH_V)
                        .addBox(-4.55F, -0.25F, -0.72F, 9.10F, 0.78F, 0.72F),
                PartPose.offsetAndRotation(0.0F, -8.85F, -4.75F, 0.16F, 0.0F, 0.0F));
        head.addOrReplaceChild("hood_right",
                CubeListBuilder.create().texOffs(SW_CLOTH_U, SW_CLOTH_V + 16)
                        .addBox(-5.05F, -8.37F, -4.65F, 0.68F, 8.37F, 9.75F),
                PartPose.ZERO);
        head.addOrReplaceChild("hood_left",
                CubeListBuilder.create().texOffs(SW_CLOTH_U + 16, SW_CLOTH_V + 16)
                        .addBox(4.37F, -8.37F, -4.65F, 0.68F, 8.37F, 9.75F),
                PartPose.ZERO);
        head.addOrReplaceChild("hood_back",
                CubeListBuilder.create().texOffs(SW_CLOTH_U + 24, SW_CLOTH_V)
                        .addBox(-4.37F, -8.37F, 4.38F, 8.74F, 8.37F, 0.72F),
                PartPose.ZERO);
        head.addOrReplaceChild("hood_back_tail",
                CubeListBuilder.create().texOffs(SW_CLOTH_U + 8, SW_CLOTH_V + 30)
                        .addBox(-3.10F, 0.0F, 0.0F, 6.20F, 4.90F, 0.75F),
                PartPose.offsetAndRotation(0.0F, -6.95F, 5.10F, 0.18F, 0.0F, 0.0F));

        head.addOrReplaceChild("hood_red_trim_r",
                CubeListBuilder.create().texOffs(SW_CRIMSON_U, SW_CRIMSON_V)
                        .addBox(-4.95F, -8.15F, -4.96F, 0.36F, 7.95F, 0.30F),
                PartPose.ZERO);
        head.addOrReplaceChild("hood_red_trim_l",
                CubeListBuilder.create().texOffs(SW_CRIMSON_U, SW_CRIMSON_V)
                        .addBox(4.59F, -8.15F, -4.96F, 0.36F, 7.95F, 0.30F),
                PartPose.ZERO);

        head.addOrReplaceChild("neck_scarf",
                CubeListBuilder.create().texOffs(SW_CLOTH_U, SW_CLOTH_V + 40)
                        .addBox(-4.52F, -0.35F, -4.45F, 9.04F, 1.05F, 8.95F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 256, 256);
    }

    // 2. КУРТКА (1-Е ИЗОБРАЖЕНИЕ) + ЗОЛОТАЯ ПЕРЕВЯЗЬ И АСИММЕТРИЧНЫЕ РУКИ (2-Е)
    public static LayerDefinition createChestplateLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition rightArm = root.getChild("right_arm");
        PartDefinition leftArm = root.getChild("left_arm");

        // Слой 1: Биомеханический торс + золотая X-перевязь (u=40, v=0, 8x12x4)
        body.addOrReplaceChild("cyber_undersuit",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.24F)),
                PartPose.ZERO);
        body.addOrReplaceChild("chest_gold_clasp",
                CubeListBuilder.create().texOffs(SW_GOLD_U, SW_GOLD_V)
                        .addBox(-1.05F, 3.10F, -2.44F, 2.10F, 1.95F, 0.18F),
                PartPose.ZERO);

        // Слой 2: Расстёгнутая асимметричная техно-куртка (1-е изобр., 0% наложений!)
        body.addOrReplaceChild("jacket_front_right",
                CubeListBuilder.create().texOffs(72, 0)
                        .addBox(-4.64F, 0.05F, -2.92F, 3.0F, 9.85F, 0.64F),
                PartPose.ZERO);
        body.addOrReplaceChild("jacket_front_left",
                CubeListBuilder.create().texOffs(88, 0)
                        .addBox(1.64F, 0.05F, -2.92F, 3.0F, 9.85F, 0.64F),
                PartPose.ZERO);

        body.addOrReplaceChild("jacket_side_right",
                CubeListBuilder.create().texOffs(SW_CLOTH_U + 8, SW_CLOTH_V + 8)
                        .addBox(-4.64F, 0.05F, -2.28F, 0.36F, 9.85F, 4.56F),
                PartPose.ZERO);
        body.addOrReplaceChild("jacket_side_left",
                CubeListBuilder.create().texOffs(SW_BURGUNDY_U + 8, SW_BURGUNDY_V + 8)
                        .addBox(4.28F, 0.05F, -2.28F, 0.36F, 9.85F, 4.56F),
                PartPose.ZERO);

        body.addOrReplaceChild("jacket_back_unified",
                CubeListBuilder.create().texOffs(104, 0)
                        .addBox(-4.64F, 0.05F, 2.28F, 9.28F, 9.85F, 0.64F),
                PartPose.ZERO);

        body.addOrReplaceChild("collar_crimson_lapel_r",
                CubeListBuilder.create().texOffs(80, 24)
                        .addBox(-1.95F, 0.05F, -3.14F, 0.72F, 4.45F, 0.20F),
                PartPose.ZERO);
        body.addOrReplaceChild("collar_crimson_lapel_l",
                CubeListBuilder.create().texOffs(80, 24)
                        .addBox(1.23F, 0.05F, -3.14F, 0.72F, 4.45F, 0.20F),
                PartPose.ZERO);

        body.addOrReplaceChild("collar_back_stand",
                CubeListBuilder.create().texOffs(132, 0)
                        .addBox(-4.35F, -2.05F, -0.20F, 8.70F, 2.15F, 0.65F),
                PartPose.offsetAndRotation(0.0F, 0.05F, 2.35F, 0.14F, 0.0F, 0.0F));

        body.addOrReplaceChild("back_biomech_spine",
                CubeListBuilder.create().texOffs(SW_STEEL_U + 16, SW_STEEL_V)
                        .addBox(-0.85F, 0.75F, 2.94F, 1.70F, 8.30F, 0.34F),
                PartPose.ZERO);
        body.addOrReplaceChild("back_scarf_tail",
                CubeListBuilder.create().texOffs(SW_CLOTH_U + 16, SW_CLOTH_V + 32)
                        .addBox(-0.90F, 0.0F, 0.0F, 1.80F, 7.10F, 0.26F),
                PartPose.offsetAndRotation(-2.40F, 0.25F, 2.96F, 0.08F, 0.0F, 0.12F));

        // Слой 3: Тактический пояс строго ниже куртки (y = 9.92..11.90) + задние подсумки
        body.addOrReplaceChild("waist_belt",
                CubeListBuilder.create().texOffs(92, 24)
                        .addBox(-4.68F, 9.92F, -2.76F, 9.36F, 1.98F, 5.52F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_gold_buckle",
                CubeListBuilder.create().texOffs(SW_GOLD_U + 16, SW_GOLD_V)
                        .addBox(-1.15F, 10.02F, -2.98F, 2.30F, 1.75F, 0.20F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_pouch_back_r",
                CubeListBuilder.create().texOffs(SW_BELT_U, SW_BELT_V)
                        .addBox(-3.95F, 9.82F, 2.78F, 3.15F, 2.15F, 0.82F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_pouch_back_l",
                CubeListBuilder.create().texOffs(SW_BELT_U + 16, SW_BELT_V)
                        .addBox(0.80F, 9.82F, 2.78F, 3.15F, 2.15F, 0.82F),
                PartPose.ZERO);

        buildRightArm(rightArm);
        buildLeftArm(leftArm);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildRightArm(PartDefinition arm) {
        arm.addOrReplaceChild("r_sleeve_upper",
                CubeListBuilder.create().texOffs(160, 0)
                        .addBox(-3.48F, -2.30F, -2.48F, 4.96F, 5.80F, 4.96F),
                PartPose.ZERO);
        arm.addOrReplaceChild("r_shoulder_cap",
                CubeListBuilder.create().texOffs(SW_CARBON_U, SW_CARBON_V)
                        .addBox(-3.60F, -2.54F, -2.56F, 5.14F, 1.55F, 5.12F),
                PartPose.ZERO);
        arm.addOrReplaceChild("r_forearm_cyber",
                CubeListBuilder.create().texOffs(216, 0)
                        .addBox(-3.32F, 3.52F, -2.32F, 4.64F, 6.45F, 4.64F),
                PartPose.ZERO);
        arm.addOrReplaceChild("r_gauntlet_plate",
                CubeListBuilder.create().texOffs(SW_STEEL_U, SW_STEEL_V + 16)
                        .addBox(-3.56F, 4.65F, -1.75F, 0.22F, 4.35F, 3.50F),
                PartPose.ZERO);
    }

    private static void buildLeftArm(PartDefinition arm) {
        arm.addOrReplaceChild("l_sleeve_upper",
                CubeListBuilder.create().texOffs(188, 0)
                        .addBox(-1.48F, -2.30F, -2.48F, 4.96F, 5.55F, 4.96F),
                PartPose.ZERO);
        arm.addOrReplaceChild("l_gold_shoulder",
                CubeListBuilder.create().texOffs(SW_GOLD_U, SW_GOLD_V + 16)
                        .addBox(-1.54F, -2.58F, -2.58F, 5.16F, 2.05F, 5.16F),
                PartPose.ZERO);
        arm.addOrReplaceChild("l_forearm_gold_cyber",
                CubeListBuilder.create().texOffs(0, 24)
                        .addBox(-1.32F, 3.27F, -2.32F, 4.64F, 6.70F, 4.64F),
                PartPose.ZERO);
        arm.addOrReplaceChild("l_gold_vambrace",
                CubeListBuilder.create().texOffs(SW_GOLD_U + 16, SW_GOLD_V + 16)
                        .addBox(3.34F, 4.15F, -1.85F, 0.28F, 4.95F, 3.70F),
                PartPose.ZERO);
    }

    // 3. ПОНОЖИ (100% СО 2-ГО ИЗОБРАЖЕНИЯ)
    public static LayerDefinition createLeggingsLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition rightLeg = root.getChild("right_leg");
        PartDefinition leftLeg = root.getChild("left_leg");

        body.addOrReplaceChild("pelvis_wrap",
                CubeListBuilder.create().texOffs(SW_CLOTH_U, SW_CLOTH_V + 16)
                        .addBox(-4.36F, 10.65F, -2.36F, 8.72F, 1.90F, 4.72F),
                PartPose.ZERO);

        buildNinjaLeg(rightLeg, true);
        buildNinjaLeg(leftLeg, false);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildNinjaLeg(PartDefinition leg, boolean isRight) {
        leg.addOrReplaceChild("trousers_base",
                CubeListBuilder.create().texOffs(28, 24)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.22F)),
                PartPose.ZERO);

        leg.addOrReplaceChild("cloth_tail_back",
                CubeListBuilder.create().texOffs(SW_CLOTH_U + 16, SW_CLOTH_V)
                        .addBox(-2.05F, 0.0F, 0.0F, 4.10F, 7.60F, 0.34F),
                PartPose.offsetAndRotation(0.0F, 0.25F, 2.26F, 0.08F, 0.0F, 0.0F));

        float pivotX = isRight ? -2.26F : 2.26F;
        float boxX = isRight ? -0.34F : 0.0F;
        leg.addOrReplaceChild("cloth_flap_side",
                CubeListBuilder.create().texOffs(SW_CLOTH_U + 24, SW_CLOTH_V + 16)
                        .addBox(boxX, 0.0F, -1.65F, 0.34F, 5.80F, 3.30F),
                PartPose.offsetAndRotation(pivotX, 0.25F, 0.0F, 0.0F, 0.0F, isRight ? 0.07F : -0.07F));

        leg.addOrReplaceChild("thigh_strap",
                CubeListBuilder.create().texOffs(SW_BELT_U, SW_BELT_V + 16)
                        .addBox(-2.36F, 2.15F, -2.36F, 4.72F, 0.72F, 4.72F),
                PartPose.ZERO);
        if (isRight) {
            leg.addOrReplaceChild("thigh_gold_buckle",
                    CubeListBuilder.create().texOffs(SW_GOLD_U, SW_GOLD_V + 32)
                            .addBox(-2.64F, 1.85F, -0.75F, 0.26F, 1.35F, 1.50F),
                    PartPose.ZERO);
        }

        leg.addOrReplaceChild("knee_guard",
                CubeListBuilder.create().texOffs(SW_CARBON_U + 16, SW_CARBON_V + 16)
                        .addBox(-1.82F, 4.75F, -2.58F, 3.64F, 2.00F, 0.34F),
                PartPose.ZERO);
    }

    // 4. САПОГИ (100% СО 2-ГО ИЗОБРАЖЕНИЯ)
    public static LayerDefinition createBootsLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        buildNinjaBoot(root.getChild("right_leg"), true);
        buildNinjaBoot(root.getChild("left_leg"), false);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildNinjaBoot(PartDefinition leg, boolean isRight) {
        leg.addOrReplaceChild("boot_upper",
                CubeListBuilder.create().texOffs(52, 24)
                        .addBox(-2.36F, 6.25F, -2.36F, 4.72F, 5.40F, 4.72F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_shin_plate",
                CubeListBuilder.create().texOffs(SW_STEEL_U + 16, SW_STEEL_V + 16)
                        .addBox(-1.62F, 6.65F, -2.62F, 3.24F, 3.30F, 0.24F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_toe",
                CubeListBuilder.create().texOffs(SW_CARBON_U + 16, SW_CARBON_V)
                        .addBox(-2.24F, 10.18F, -3.18F, 4.48F, 1.47F, 0.82F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_sole",
                CubeListBuilder.create().texOffs(SW_SOLE_U, SW_SOLE_V)
                        .addBox(-2.42F, 11.65F, -3.26F, 4.84F, 0.65F, 5.72F),
                PartPose.ZERO);
    }
}
