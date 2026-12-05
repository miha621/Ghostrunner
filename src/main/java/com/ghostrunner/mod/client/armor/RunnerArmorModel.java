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
 * Каноничная 3D-модель брони Джека из Ghostrunner:
 * - Куртка с 1-го изображения: расстёгнутая асимметричная техно-куртка (правая сторона чёрная с белой
 *   нашивкой и принтом на рукаве, левая сторона — тёмно-бордовая с красным карманом и золотыми полосами,
 *   внутри — ярко-алая подкладка воротника).
 * - Всё остальное со 2-го изображения:
 *   • Шлем: чёрный матовый кибер-шлем с бледно-золотым V-образным визором, облегающий чёрный капюшон и шарф.
 *   • Торс под курткой и руки: золотая перевязь, золотая механическая левая рука/плечо, чёрная карбоновая
 *     правая рука с тонкими золотыми линиями, биомеханический позвоночник и хвост шарфа сзади.
 *   • Поножи: чёрные облегающие штаны кибер-ниндзя, пояс с задними подсумками, ниспадающие чёрные полы ткани,
 *     набедренный ремень с золотой пряжкой справа и чёрные наколенники.
 *   • Сапоги: обтекаемые чёрные кибер-сапоги с щитками голеней, тонкой золотистой линией и стелс-подошвой.
 */
public class RunnerArmorModel extends HumanoidModel<LivingEntity> {
    private static final int CLOTH_U = 0, CLOTH_V = 0;
    private static final int BURGUNDY_U = 64, BURGUNDY_V = 0;
    private static final int LINING_U = 128, LINING_V = 0;
    private static final int CARBON_U = 192, CARBON_V = 0;
    private static final int GOLD_U = 0, GOLD_V = 64;
    private static final int VISOR_U = 64, VISOR_V = 64;
    private static final int PATCH_U = 128, PATCH_V = 64;
    private static final int SPINE_U = 192, SPINE_V = 64;
    private static final int BELT_U = 0, BELT_V = 128;
    private static final int STEEL_U = 64, STEEL_V = 128;
    private static final int REDMARK_U = 128, REDMARK_V = 128;
    private static final int SOLE_U = 192, SOLE_V = 128;
    private static final int PRINT_U = 0, PRINT_V = 192;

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

    // 1. ШЛЕМ + КАПЮШОН + V-ВИЗОР (СО 2-ГО ИЗОБРАЖЕНИЯ)
    public static LayerDefinition createHelmetLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition head = mesh.getRoot().getChild("head");

        head.addOrReplaceChild("helmet_core",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V).addBox(-4.25F, -8.35F, -4.35F, 8.5F, 8.4F, 8.6F),
                PartPose.ZERO);
        head.addOrReplaceChild("faceplate_center",
                CubeListBuilder.create().texOffs(STEEL_U, STEEL_V).addBox(-2.85F, -7.25F, -4.75F, 5.7F, 6.8F, 0.95F),
                PartPose.ZERO);
        head.addOrReplaceChild("faceplate_cheek_r",
                CubeListBuilder.create().texOffs(CARBON_U + 8, CARBON_V).addBox(-4.35F, -6.55F, -4.55F, 2.05F, 5.85F, 2.25F),
                PartPose.rotation(0.0F, 0.16F, 0.0F));
        head.addOrReplaceChild("faceplate_cheek_l",
                CubeListBuilder.create().texOffs(CARBON_U + 8, CARBON_V).addBox(2.30F, -6.55F, -4.55F, 2.05F, 5.85F, 2.25F),
                PartPose.rotation(0.0F, -0.16F, 0.0F));
        head.addOrReplaceChild("jaw_chin_guard",
                CubeListBuilder.create().texOffs(STEEL_U, STEEL_V + 12).addBox(-1.95F, -1.65F, -4.95F, 3.9F, 1.85F, 1.15F),
                PartPose.ZERO);

        // Светящийся V-образный визор (бледно-золотые линии)
        head.addOrReplaceChild("visor_brow_line",
                CubeListBuilder.create().texOffs(VISOR_U, VISOR_V).addBox(-1.45F, -6.45F, -4.92F, 2.9F, 0.42F, 0.32F),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_v_right",
                CubeListBuilder.create().texOffs(VISOR_U, VISOR_V + 8).addBox(-2.05F, -5.85F, -4.95F, 0.55F, 3.25F, 0.34F),
                PartPose.rotation(0.0F, 0.0F, -0.26F));
        head.addOrReplaceChild("visor_v_left",
                CubeListBuilder.create().texOffs(VISOR_U, VISOR_V + 8).addBox(1.50F, -5.85F, -4.95F, 0.55F, 3.25F, 0.34F),
                PartPose.rotation(0.0F, 0.0F, 0.26F));
        head.addOrReplaceChild("visor_chin_line",
                CubeListBuilder.create().texOffs(VISOR_U, VISOR_V + 16).addBox(-1.05F, -1.75F, -5.06F, 2.1F, 0.34F, 0.26F),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_cheek_line_r",
                CubeListBuilder.create().texOffs(VISOR_U, VISOR_V + 16).addBox(-3.35F, -2.55F, -4.82F, 1.85F, 0.30F, 0.26F),
                PartPose.rotation(0.0F, 0.20F, 0.35F));
        head.addOrReplaceChild("visor_cheek_line_l",
                CubeListBuilder.create().texOffs(VISOR_U, VISOR_V + 16).addBox(1.50F, -2.55F, -4.82F, 1.85F, 0.30F, 0.26F),
                PartPose.rotation(0.0F, -0.20F, -0.35F));

        // Облегающий чёрный капюшон ниндзя + тонкая алая подкладка по внутреннему краю
        head.addOrReplaceChild("hood_top",
                CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V).addBox(-4.85F, -9.15F, -4.85F, 9.7F, 1.75F, 9.55F),
                PartPose.rotation(-0.04F, 0.0F, 0.0F));
        head.addOrReplaceChild("hood_visor_lip",
                CubeListBuilder.create().texOffs(CLOTH_U + 8, CLOTH_V).addBox(-4.65F, -8.85F, -5.55F, 9.3F, 1.25F, 1.35F),
                PartPose.rotation(0.12F, 0.0F, 0.0F));
        head.addOrReplaceChild("hood_inner_red_r",
                CubeListBuilder.create().texOffs(LINING_U, LINING_V).addBox(-4.65F, -8.05F, -5.12F, 0.65F, 7.65F, 0.85F),
                PartPose.ZERO);
        head.addOrReplaceChild("hood_inner_red_l",
                CubeListBuilder.create().texOffs(LINING_U, LINING_V).addBox(4.00F, -8.05F, -5.12F, 0.65F, 7.65F, 0.85F),
                PartPose.ZERO);

        head.addOrReplaceChild("hood_side_r",
                CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V + 16).addBox(-4.95F, -8.65F, -4.95F, 1.25F, 8.95F, 9.45F),
                PartPose.ZERO);
        head.addOrReplaceChild("hood_side_l",
                CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V + 16).addBox(3.70F, -8.65F, -4.95F, 1.25F, 8.95F, 9.45F),
                PartPose.ZERO);
        head.addOrReplaceChild("hood_back",
                CubeListBuilder.create().texOffs(CLOTH_U + 12, CLOTH_V + 16).addBox(-4.75F, -8.75F, 2.25F, 9.5F, 9.15F, 2.65F),
                PartPose.rotation(0.06F, 0.0F, 0.0F));
        head.addOrReplaceChild("hood_back_fold",
                CubeListBuilder.create().texOffs(CLOTH_U + 16, CLOTH_V + 28).addBox(-3.35F, -7.85F, 4.15F, 6.7F, 5.65F, 1.45F),
                PartPose.rotation(0.18F, 0.0F, 0.0F));
        head.addOrReplaceChild("neck_scarf_wrap",
                CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V + 34).addBox(-4.55F, -0.55F, -4.35F, 9.1F, 1.45F, 8.85F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 256, 256);
    }

    // 2. КУРТКА (С 1-ГО ИЗОБРАЖЕНИЯ) + КИБЕР-ТОРС, ЗОЛОТАЯ ПЕРЕВЯЗЬ И РУКИ (СО 2-ГО)
    public static LayerDefinition createChestplateLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition rightArm = root.getChild("right_arm");
        PartDefinition leftArm = root.getChild("left_arm");

        // Внутренний слой торса (Изобр. 2): биомеханика + золотая перевязь
        body.addOrReplaceChild("inner_cyber_torso",
                CubeListBuilder.create().texOffs(SPINE_U, SPINE_V).addBox(-4.25F, 0.0F, -2.28F, 8.5F, 12.0F, 4.56F),
                PartPose.ZERO);
        body.addOrReplaceChild("inner_gold_harness_1",
                CubeListBuilder.create().texOffs(GOLD_U, GOLD_V).addBox(-0.65F, 0.65F, -2.62F, 1.45F, 9.8F, 0.45F),
                PartPose.rotation(0.0F, 0.0F, -0.38F));
        body.addOrReplaceChild("inner_gold_harness_2",
                CubeListBuilder.create().texOffs(GOLD_U + 8, GOLD_V).addBox(-0.55F, 1.25F, -2.66F, 1.25F, 8.8F, 0.45F),
                PartPose.rotation(0.0F, 0.0F, 0.34F));
        body.addOrReplaceChild("inner_gold_chest_core",
                CubeListBuilder.create().texOffs(GOLD_U + 16, GOLD_V).addBox(-1.35F, 3.05F, -2.75F, 2.7F, 2.15F, 0.48F),
                PartPose.ZERO);

        // Расстёгнутая техно-куртка Джека (Изобр. 1)
        body.addOrReplaceChild("jacket_front_right",
                CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V).addBox(-4.62F, 0.15F, -2.85F, 3.45F, 11.45F, 0.95F),
                PartPose.ZERO);
        body.addOrReplaceChild("jacket_white_patch_r",
                CubeListBuilder.create().texOffs(PATCH_U, PATCH_V).addBox(-4.15F, 1.95F, -3.02F, 2.35F, 2.85F, 0.32F),
                PartPose.ZERO);
        body.addOrReplaceChild("jacket_side_right",
                CubeListBuilder.create().texOffs(CLOTH_U + 8, CLOTH_V).addBox(-4.68F, 0.25F, -2.45F, 0.85F, 11.35F, 4.95F),
                PartPose.ZERO);

        body.addOrReplaceChild("jacket_front_left",
                CubeListBuilder.create().texOffs(BURGUNDY_U, BURGUNDY_V).addBox(1.17F, 0.15F, -2.85F, 3.45F, 11.45F, 0.95F),
                PartPose.ZERO);
        body.addOrReplaceChild("jacket_pocket_left",
                CubeListBuilder.create().texOffs(REDMARK_U, REDMARK_V).addBox(1.85F, 2.25F, -3.05F, 2.15F, 2.55F, 0.36F),
                PartPose.ZERO);
        body.addOrReplaceChild("jacket_orange_stripes_l",
                CubeListBuilder.create().texOffs(GOLD_U, GOLD_V + 24).addBox(2.85F, 0.95F, -3.00F, 1.45F, 0.72F, 0.32F),
                PartPose.ZERO);
        body.addOrReplaceChild("jacket_side_left",
                CubeListBuilder.create().texOffs(BURGUNDY_U + 8, BURGUNDY_V).addBox(3.83F, 0.25F, -2.45F, 0.85F, 11.35F, 4.95F),
                PartPose.ZERO);

        // Высокий открытый воротник куртки с ярко-алой подкладкой (Изобр. 1)
        body.addOrReplaceChild("jacket_lapel_red_r",
                CubeListBuilder.create().texOffs(LINING_U, LINING_V).addBox(-1.75F, 0.05F, -3.02F, 1.05F, 4.85F, 0.45F),
                PartPose.rotation(0.0F, 0.0F, -0.14F));
        body.addOrReplaceChild("jacket_lapel_red_l",
                CubeListBuilder.create().texOffs(LINING_U, LINING_V).addBox(0.70F, 0.05F, -3.02F, 1.05F, 4.85F, 0.45F),
                PartPose.rotation(0.0F, 0.0F, 0.14F));
        body.addOrReplaceChild("jacket_collar_back_outer",
                CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V + 20).addBox(-4.35F, -2.25F, 1.65F, 8.7F, 2.55F, 1.05F),
                PartPose.rotation(0.14F, 0.0F, 0.0F));
        body.addOrReplaceChild("jacket_collar_back_red",
                CubeListBuilder.create().texOffs(LINING_U, LINING_V + 16).addBox(-3.95F, -2.15F, 1.38F, 7.9F, 2.25F, 0.45F),
                PartPose.rotation(0.14F, 0.0F, 0.0F));

        // Спина куртки + позвоночник + золотая вставка левого плеча + хвост шарфа
        body.addOrReplaceChild("jacket_back_right",
                CubeListBuilder.create().texOffs(CLOTH_U + 16, CLOTH_V).addBox(-4.62F, 0.15F, 1.92F, 4.65F, 11.45F, 0.88F),
                PartPose.ZERO);
        body.addOrReplaceChild("jacket_back_left",
                CubeListBuilder.create().texOffs(BURGUNDY_U + 16, BURGUNDY_V).addBox(0.0F, 0.15F, 1.92F, 4.62F, 11.45F, 0.88F),
                PartPose.ZERO);
        body.addOrReplaceChild("back_biomech_spine",
                CubeListBuilder.create().texOffs(SPINE_U, SPINE_V + 16).addBox(-1.15F, 0.45F, 2.55F, 2.3F, 9.6F, 0.65F),
                PartPose.ZERO);
        body.addOrReplaceChild("back_gold_shoulder_rig",
                CubeListBuilder.create().texOffs(GOLD_U, GOLD_V + 16).addBox(1.25F, 0.85F, 2.58F, 3.15F, 3.65F, 0.65F),
                PartPose.ZERO);
        body.addOrReplaceChild("back_scarf_tail",
                CubeListBuilder.create().texOffs(CLOTH_U + 16, CLOTH_V + 32).addBox(-3.55F, 0.55F, 2.88F, 2.15F, 7.65F, 0.42F),
                PartPose.rotation(0.08F, 0.0F, 0.22F));

        // Пояс с золотой пряжкой и задними тактическими подсумками (Изобр. 2)
        body.addOrReplaceChild("waist_belt",
                CubeListBuilder.create().texOffs(BELT_U, BELT_V).addBox(-4.72F, 9.95F, -2.92F, 9.44F, 1.85F, 5.84F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_belt_gold_buckle",
                CubeListBuilder.create().texOffs(GOLD_U + 16, GOLD_V + 24).addBox(-1.25F, 9.95F, -3.15F, 2.5F, 1.85F, 0.45F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_back_pouch_r",
                CubeListBuilder.create().texOffs(BELT_U + 16, BELT_V).addBox(-3.85F, 9.55F, 2.68F, 3.25F, 2.35F, 1.05F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_back_pouch_l",
                CubeListBuilder.create().texOffs(BELT_U + 16, BELT_V).addBox(0.60F, 9.55F, 2.68F, 3.25F, 2.35F, 1.05F),
                PartPose.ZERO);

        buildRightArm(rightArm);
        buildLeftArm(leftArm);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildRightArm(PartDefinition arm) {
        float xMin = -3.0F;
        arm.addOrReplaceChild("r_jacket_sleeve",
                CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V + 16).addBox(xMin - 0.52F, -2.35F, -2.52F, 5.04F, 5.85F, 5.04F),
                PartPose.ZERO);
        arm.addOrReplaceChild("r_sleeve_white_print",
                CubeListBuilder.create().texOffs(PRINT_U, PRINT_V).addBox(xMin - 0.64F, 0.55F, -2.15F, 5.28F, 2.25F, 4.30F),
                PartPose.ZERO);
        arm.addOrReplaceChild("r_shoulder_pad",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 16).addBox(xMin - 0.72F, -2.58F, -2.65F, 5.44F, 2.25F, 5.30F),
                PartPose.rotation(0.0F, 0.0F, -0.08F));
        arm.addOrReplaceChild("r_shoulder_gold_trim",
                CubeListBuilder.create().texOffs(GOLD_U, GOLD_V + 32).addBox(xMin - 0.80F, -1.65F, -1.35F, 0.42F, 1.35F, 2.70F),
                PartPose.ZERO);

        arm.addOrReplaceChild("r_cyber_forearm",
                CubeListBuilder.create().texOffs(CARBON_U + 12, CARBON_V + 16).addBox(xMin - 0.36F, 3.45F, -2.36F, 4.72F, 6.55F, 4.72F),
                PartPose.ZERO);
        arm.addOrReplaceChild("r_cyber_gauntlet_plate",
                CubeListBuilder.create().texOffs(STEEL_U, STEEL_V + 20).addBox(xMin - 0.56F, 4.65F, -2.45F, 0.65F, 4.55F, 4.90F),
                PartPose.ZERO);
        arm.addOrReplaceChild("r_forearm_visor_strip",
                CubeListBuilder.create().texOffs(VISOR_U, VISOR_V + 24).addBox(xMin - 0.64F, 5.45F, -0.45F, 0.28F, 2.85F, 0.90F),
                PartPose.ZERO);
    }

    private static void buildLeftArm(PartDefinition arm) {
        float xMin = -1.0F;
        arm.addOrReplaceChild("l_jacket_sleeve",
                CubeListBuilder.create().texOffs(BURGUNDY_U, BURGUNDY_V + 16).addBox(xMin - 0.52F, -2.35F, -2.52F, 5.04F, 5.85F, 5.04F),
                PartPose.ZERO);
        arm.addOrReplaceChild("l_gold_shoulder_cap",
                CubeListBuilder.create().texOffs(GOLD_U, GOLD_V).addBox(xMin - 0.72F, -2.58F, -2.65F, 5.44F, 2.35F, 5.30F),
                PartPose.rotation(0.0F, 0.0F, 0.08F));
        arm.addOrReplaceChild("l_sleeve_cuff_red",
                CubeListBuilder.create().texOffs(LINING_U, LINING_V + 24).addBox(xMin - 0.58F, 3.05F, -2.58F, 5.16F, 0.75F, 5.16F),
                PartPose.ZERO);

        arm.addOrReplaceChild("l_cyber_forearm_core",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 24).addBox(xMin - 0.34F, 3.65F, -2.34F, 4.68F, 6.35F, 4.68F),
                PartPose.ZERO);
        arm.addOrReplaceChild("l_gold_exoshell_outer",
                CubeListBuilder.create().texOffs(GOLD_U + 8, GOLD_V + 16).addBox(xMin + 3.85F, 3.85F, -2.42F, 0.82F, 5.85F, 4.84F),
                PartPose.ZERO);
        arm.addOrReplaceChild("l_gold_exoshell_front",
                CubeListBuilder.create().texOffs(GOLD_U, GOLD_V + 32).addBox(xMin + 0.15F, 4.45F, -2.56F, 3.85F, 4.95F, 0.55F),
                PartPose.ZERO);
        arm.addOrReplaceChild("l_gold_wrist_guard",
                CubeListBuilder.create().texOffs(GOLD_U + 16, GOLD_V + 32).addBox(xMin - 0.48F, 8.25F, -2.52F, 4.96F, 1.55F, 5.04F),
                PartPose.ZERO);
    }

    // 3. ПОНОЖИ (100% СО 2-ГО ИЗОБРАЖЕНИЯ)
    public static LayerDefinition createLeggingsLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition rightLeg = root.getChild("right_leg");
        PartDefinition leftLeg = root.getChild("left_leg");

        body.addOrReplaceChild("waist_cloth_wrap",
                CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V + 32).addBox(-4.48F, 10.65F, -2.52F, 8.96F, 2.15F, 5.04F),
                PartPose.ZERO);

        buildNinjaLeg(rightLeg, true);
        buildNinjaLeg(leftLeg, false);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildNinjaLeg(PartDefinition leg, boolean isRight) {
        float outerSign = isRight ? -1.0F : 1.0F;

        leg.addOrReplaceChild("trousers_base",
                CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V + 16).addBox(-2.22F, 0.0F, -2.22F, 4.44F, 9.2F, 4.44F),
                PartPose.ZERO);

        leg.addOrReplaceChild("cloth_tail_back",
                CubeListBuilder.create().texOffs(CLOTH_U + 12, CLOTH_V + 32).addBox(-2.15F, 0.0F, 2.02F, 4.30F, 8.25F, 0.52F),
                PartPose.rotation(0.07F, 0.0F, 0.0F));
        float sideX = isRight ? -2.62F : 2.10F;
        leg.addOrReplaceChild("cloth_flap_side",
                CubeListBuilder.create().texOffs(CLOTH_U + 20, CLOTH_V + 32).addBox(sideX, 0.0F, -1.75F, 0.52F, 6.45F, 3.85F),
                PartPose.rotation(0.0F, 0.0F, outerSign * -0.06F));

        leg.addOrReplaceChild("thigh_strap",
                CubeListBuilder.create().texOffs(BELT_U, BELT_V + 20).addBox(-2.42F, 2.25F, -2.42F, 4.84F, 0.78F, 4.84F),
                PartPose.ZERO);
        if (isRight) {
            leg.addOrReplaceChild("thigh_gold_buckle",
                    CubeListBuilder.create().texOffs(GOLD_U, GOLD_V + 20).addBox(-2.78F, 1.85F, -0.78F, 0.46F, 1.55F, 1.56F),
                    PartPose.ZERO);
            leg.addOrReplaceChild("thigh_gold_buckle_in",
                    CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V).addBox(-2.84F, 2.15F, -0.45F, 0.22F, 0.95F, 0.90F),
                    PartPose.ZERO);
        }

        leg.addOrReplaceChild("knee_pad_carbon",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 32).addBox(-1.95F, 4.65F, -2.68F, 3.90F, 2.15F, 0.72F),
                PartPose.ZERO);
        leg.addOrReplaceChild("knee_seam_steel",
                CubeListBuilder.create().texOffs(STEEL_U, STEEL_V + 32).addBox(-1.35F, 5.25F, -2.82F, 2.70F, 0.85F, 0.35F),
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
        leg.addOrReplaceChild("boot_shaft",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 20).addBox(-2.38F, 6.25F, -2.38F, 4.76F, 5.45F, 4.76F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_shin_plate",
                CubeListBuilder.create().texOffs(STEEL_U, STEEL_V + 16).addBox(-1.75F, 6.65F, -2.72F, 3.50F, 3.45F, 0.58F),
                PartPose.ZERO);

        leg.addOrReplaceChild("boot_ankle_strap",
                CubeListBuilder.create().texOffs(BELT_U + 12, BELT_V + 24).addBox(-2.52F, 8.55F, -2.52F, 5.04F, 0.72F, 5.04F),
                PartPose.ZERO);
        float accentX = isRight ? -2.58F : 2.30F;
        leg.addOrReplaceChild("boot_thin_gold_accent",
                CubeListBuilder.create().texOffs(VISOR_U, VISOR_V + 32).addBox(accentX, 7.25F, -0.45F, 0.28F, 1.35F, 0.90F),
                PartPose.ZERO);

        leg.addOrReplaceChild("boot_toe",
                CubeListBuilder.create().texOffs(CARBON_U + 12, CARBON_V + 20).addBox(-2.28F, 10.15F, -3.28F, 4.56F, 1.65F, 1.25F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_heel",
                CubeListBuilder.create().texOffs(STEEL_U + 12, STEEL_V + 16).addBox(-2.05F, 10.15F, 2.08F, 4.10F, 1.55F, 0.55F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_sole",
                CubeListBuilder.create().texOffs(SOLE_U, SOLE_V).addBox(-2.46F, 11.45F, -3.38F, 4.92F, 0.78F, 5.95F),
                PartPose.ZERO);
    }
}
