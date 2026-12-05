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
 * Ультра-детализированная многослойная 3D-модель экзокостюма Ghostrunner (уровень проработки сета Корво):
 * - Шлем: карбоновый купол, аэродинамический гребень, скошенный 3-секционный неоновый визор,
 *   оптический сенсор на виске, респиратор с двойными фильтрами и решёткой, ушные комм-модули,
 *   двойные антенны и силовые кабели шеи.
 * - Кираса: кевларовый подкостюм, многослойные скошенные грудные пластины, неоновый реактор,
 *   высокий броневоротник, 5-секционный неоновый кибер-позвоночник с радиаторами и трубками,
 *   тактическая перевязь с картриджами и подсумками, сегментированные наплечники, налокотники,
 *   левый наруч-крюкомёт с медной катушкой и правый наруч-стабилизатор катаны.
 * - Поножи: тазовый бронепояс с боковыми стабилизаторами, тактические подсумки, скошенные
 *   бедренные щитки, неоновые рельсы, боковые гидропоршни и многослойные титановые наколенники.
 * - Сапоги: высокие тактические паркур-сапоги, щитки голеней, задние амортизаторные поршни,
 *   двойные ремни с пряжками, неоновые магнитные катушки и рифлёная магнитная подошва.
 */
public class RunnerArmorModel extends HumanoidModel<LivingEntity> {
    private static final int CARBON_U = 0, CARBON_V = 0;
    private static final int TITAN_U = 64, TITAN_V = 0;
    private static final int KEVLAR_U = 128, KEVLAR_V = 0;
    private static final int NEON_U = 192, NEON_V = 0;
    private static final int ORANGE_U = 0, ORANGE_V = 64;
    private static final int CHROME_U = 64, CHROME_V = 64;
    private static final int HARNESS_U = 128, HARNESS_V = 64;
    private static final int VENT_U = 192, VENT_V = 64;
    private static final int SOLE_U = 0, SOLE_V = 128;
    private static final int COPPER_U = 128, COPPER_V = 128;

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

    // =========================================================================
    // 1. ШЛЕМ / КИБЕР-ВИЗОР БЕГУЩЕГО-ПРИЗРАКА (25 деталей)
    // =========================================================================
    public static LayerDefinition createHelmetLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition head = mesh.getRoot().getChild("head");

        // Базовый плотный каркас подшлемника и карбоновый купол
        head.addOrReplaceChild("helmet_undershell",
                CubeListBuilder.create().texOffs(KEVLAR_U, KEVLAR_V).addBox(-4.35F, -8.35F, -4.35F, 8.7F, 8.5F, 8.7F),
                PartPose.ZERO);
        head.addOrReplaceChild("helmet_dome_main",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V).addBox(-4.65F, -8.85F, -4.45F, 9.3F, 4.1F, 9.15F),
                PartPose.ZERO);
        head.addOrReplaceChild("helmet_back_occiput",
                CubeListBuilder.create().texOffs(CARBON_U + 8, CARBON_V + 10).addBox(-4.6F, -5.0F, 1.85F, 9.2F, 5.2F, 2.95F),
                PartPose.ZERO);

        // Центральный титановый гребень с вентиляционными прорезями и оранжевой меткой
        head.addOrReplaceChild("helmet_crest_main",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-1.45F, -9.35F, -4.95F, 2.9F, 1.15F, 9.85F),
                PartPose.ZERO);
        head.addOrReplaceChild("helmet_crest_stripe",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V).addBox(-0.45F, -9.45F, -4.15F, 0.9F, 0.35F, 6.2F),
                PartPose.ZERO);
        head.addOrReplaceChild("helmet_back_vent",
                CubeListBuilder.create().texOffs(VENT_U, VENT_V).addBox(-2.4F, -6.9F, 4.45F, 4.8F, 2.8F, 0.7F),
                PartPose.ZERO);
        head.addOrReplaceChild("helmet_back_neon",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V).addBox(-1.8F, -3.5F, 4.55F, 3.6F, 0.55F, 0.45F),
                PartPose.ZERO);

        // Нависший агрессивный надбровный бронещиток + скошенный 3-секционный неоновый визор
        head.addOrReplaceChild("visor_brow_shield",
                CubeListBuilder.create().texOffs(TITAN_U + 10, TITAN_V).addBox(-4.75F, -6.75F, -5.25F, 9.5F, 1.35F, 1.75F),
                PartPose.rotation(0.11F, 0.0F, 0.0F));
        head.addOrReplaceChild("visor_recess",
                CubeListBuilder.create().texOffs(VENT_U, VENT_V).addBox(-4.35F, -5.75F, -4.82F, 8.7F, 2.35F, 0.65F),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_glass_center",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V).addBox(-2.45F, -5.45F, -5.05F, 4.9F, 1.65F, 0.45F),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_glass_right",
                CubeListBuilder.create().texOffs(NEON_U + 8, NEON_V).addBox(-4.45F, -5.55F, -4.92F, 2.35F, 1.55F, 0.48F),
                PartPose.rotation(0.0F, 0.24F, 0.08F));
        head.addOrReplaceChild("visor_glass_left",
                CubeListBuilder.create().texOffs(NEON_U + 16, NEON_V).addBox(2.10F, -5.55F, -4.92F, 2.35F, 1.55F, 0.48F),
                PartPose.rotation(0.0F, -0.24F, -0.08F));

        // Оптический микросенсор на правом виске
        head.addOrReplaceChild("temple_sensor_housing",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 18).addBox(-4.95F, -6.25F, -4.65F, 0.85F, 1.25F, 2.3F),
                PartPose.ZERO);
        head.addOrReplaceChild("temple_sensor_led",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V).addBox(-4.85F, -5.95F, -4.85F, 0.55F, 0.55F, 0.35F),
                PartPose.ZERO);

        // Скульптурная лицевая маска-респиратор с двойными боковыми фильтрами и решёткой
        head.addOrReplaceChild("cheek_armor_right",
                CubeListBuilder.create().texOffs(CARBON_U + 16, CARBON_V).addBox(-4.65F, -3.55F, -4.65F, 2.55F, 3.1F, 4.25F),
                PartPose.rotation(0.0F, 0.14F, 0.0F));
        head.addOrReplaceChild("cheek_armor_left",
                CubeListBuilder.create().texOffs(CARBON_U + 16, CARBON_V).addBox(2.10F, -3.55F, -4.65F, 2.55F, 3.1F, 4.25F),
                PartPose.rotation(0.0F, -0.14F, 0.0F));
        head.addOrReplaceChild("respirator_nose_bridge",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 24).addBox(-1.15F, -3.85F, -5.32F, 2.3F, 1.35F, 1.0F),
                PartPose.rotation(0.14F, 0.0F, 0.0F));
        head.addOrReplaceChild("respirator_mouth_grille",
                CubeListBuilder.create().texOffs(VENT_U + 12, VENT_V).addBox(-2.05F, -2.65F, -5.28F, 4.1F, 2.15F, 0.95F),
                PartPose.ZERO);
        head.addOrReplaceChild("respirator_chin_plate",
                CubeListBuilder.create().texOffs(TITAN_U + 16, TITAN_V + 24).addBox(-2.45F, -0.75F, -5.12F, 4.9F, 1.05F, 1.35F),
                PartPose.ZERO);
        head.addOrReplaceChild("filter_pod_right",
                CubeListBuilder.create().texOffs(COPPER_U, COPPER_V).addBox(-3.65F, -2.55F, -5.45F, 1.45F, 1.45F, 1.15F),
                PartPose.rotation(0.0F, 0.25F, 0.0F));
        head.addOrReplaceChild("filter_pod_left",
                CubeListBuilder.create().texOffs(COPPER_U, COPPER_V).addBox(2.20F, -2.55F, -5.45F, 1.45F, 1.45F, 1.15F),
                PartPose.rotation(0.0F, -0.25F, 0.0F));

        // Ушные комм-модули, неоновые кольца и двойные тактические антенны
        head.addOrReplaceChild("ear_comms_r",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 34).addBox(-5.15F, -5.65F, -1.65F, 0.9F, 3.1F, 3.1F),
                PartPose.ZERO);
        head.addOrReplaceChild("ear_comms_l",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 34).addBox(4.25F, -5.65F, -1.65F, 0.9F, 3.1F, 3.1F),
                PartPose.ZERO);
        head.addOrReplaceChild("ear_accent_r",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V).addBox(-5.32F, -4.85F, -0.85F, 0.35F, 1.5F, 1.5F),
                PartPose.ZERO);
        head.addOrReplaceChild("ear_accent_l",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V).addBox(4.97F, -4.85F, -0.85F, 0.35F, 1.5F, 1.5F),
                PartPose.ZERO);
        head.addOrReplaceChild("antenna_r",
                CubeListBuilder.create().texOffs(CHROME_U, CHROME_V).addBox(-5.02F, -9.85F, 0.55F, 0.42F, 4.75F, 0.42F),
                PartPose.rotation(-0.26F, 0.0F, 0.0F));
        head.addOrReplaceChild("antenna_l",
                CubeListBuilder.create().texOffs(CHROME_U, CHROME_V).addBox(4.60F, -9.85F, 0.55F, 0.42F, 4.75F, 0.42F),
                PartPose.rotation(-0.26F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    // =========================================================================
    // 2. ЭКЗО-КИРАСА GHOSTRUNNER: ПЛАСТИНЫ, ПОЗВОНОЧНИК, ПЕРЕВЯЗЬ, НАРУЧИ (58 деталей)
    // =========================================================================
    public static LayerDefinition createChestplateLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition rightArm = root.getChild("right_arm");
        PartDefinition leftArm = root.getChild("left_arm");

        // Рифлёный баллистический подкостюм
        body.addOrReplaceChild("ballistic_undersuit",
                CubeListBuilder.create().texOffs(KEVLAR_U, KEVLAR_V).addBox(-4.35F, 0.0F, -2.35F, 8.7F, 12.0F, 4.7F),
                PartPose.ZERO);

        // Многослойные скошенные нагрудные бронепластины (левая + правая + грудина)
        body.addOrReplaceChild("pec_plate_right",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V).addBox(-4.65F, 0.45F, -2.92F, 3.85F, 4.85F, 1.15F),
                PartPose.rotation(0.0F, 0.08F, 0.0F));
        body.addOrReplaceChild("pec_plate_left",
                CubeListBuilder.create().texOffs(CARBON_U + 12, CARBON_V).addBox(0.80F, 0.45F, -2.92F, 3.85F, 4.85F, 1.15F),
                PartPose.rotation(0.0F, -0.08F, 0.0F));
        body.addOrReplaceChild("sternum_bridge",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V).addBox(-1.65F, 0.55F, -3.08F, 3.3F, 4.6F, 0.95F),
                PartPose.ZERO);
        body.addOrReplaceChild("chest_core_neon",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V).addBox(-1.05F, 1.65F, -3.22F, 2.1F, 2.1F, 0.42F),
                PartPose.ZERO);
        body.addOrReplaceChild("chest_core_coil_l",
                CubeListBuilder.create().texOffs(COPPER_U, COPPER_V).addBox(-1.85F, 2.15F, -3.12F, 0.65F, 1.1F, 0.45F),
                PartPose.ZERO);
        body.addOrReplaceChild("chest_core_coil_r",
                CubeListBuilder.create().texOffs(COPPER_U, COPPER_V).addBox(1.20F, 2.15F, -3.12F, 0.65F, 1.1F, 0.45F),
                PartPose.ZERO);

        // Сегментированные абдоминальные (брюшные) тактические пластины и боковые рёбра
        for (int row = 0; row < 2; row++) {
            float y = 5.45F + row * 1.95F;
            body.addOrReplaceChild("ab_plate_" + row,
                    CubeListBuilder.create().texOffs(TITAN_U + row * 10, TITAN_V + 18)
                            .addBox(-3.35F, y, -2.78F, 6.7F, 1.55F, 0.78F),
                    PartPose.ZERO);
        }
        body.addOrReplaceChild("rib_armor_right",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 20).addBox(-4.68F, 1.2F, -2.2F, 0.85F, 8.2F, 4.4F),
                PartPose.ZERO);
        body.addOrReplaceChild("rib_armor_left",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 20).addBox(3.83F, 1.2F, -2.2F, 0.85F, 8.2F, 4.4F),
                PartPose.ZERO);

        // Высокий тактический броневоротник с неоновой кромкой и шейными кабелями
        body.addOrReplaceChild("collar_back_armor",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 28).addBox(-4.35F, -2.15F, 1.45F, 8.7F, 2.45F, 1.35F),
                PartPose.rotation(0.14F, 0.0F, 0.0F));
        body.addOrReplaceChild("collar_neon_trim",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V + 16).addBox(-3.95F, -2.25F, 1.55F, 7.9F, 0.35F, 1.25F),
                PartPose.rotation(0.14F, 0.0F, 0.0F));
        body.addOrReplaceChild("collar_side_r",
                CubeListBuilder.create().texOffs(CARBON_U + 20, CARBON_V).addBox(-4.65F, -1.75F, -1.95F, 0.95F, 2.05F, 3.65F),
                PartPose.rotation(0.0F, 0.0F, -0.14F));
        body.addOrReplaceChild("collar_side_l",
                CubeListBuilder.create().texOffs(CARBON_U + 20, CARBON_V).addBox(3.70F, -1.75F, -1.95F, 0.95F, 2.05F, 3.65F),
                PartPose.rotation(0.0F, 0.0F, 0.14F));

        // СПИНА: КУЛЬТОВЫЙ 5-СЕКЦИОННЫЙ КИБЕР-ПОЗВОНОЧНИК, РАДИАТОРЫ И ГИДРОТРУБКИ
        body.addOrReplaceChild("back_armor_shell",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 28).addBox(-4.45F, 0.35F, 1.95F, 8.9F, 9.2F, 0.85F),
                PartPose.ZERO);
        body.addOrReplaceChild("back_vent_right",
                CubeListBuilder.create().texOffs(VENT_U, VENT_V + 16).addBox(-3.95F, 1.15F, 2.55F, 1.95F, 3.85F, 0.65F),
                PartPose.ZERO);
        body.addOrReplaceChild("back_vent_left",
                CubeListBuilder.create().texOffs(VENT_U, VENT_V + 16).addBox(2.00F, 1.15F, 2.55F, 1.95F, 3.85F, 0.65F),
                PartPose.ZERO);
        body.addOrReplaceChild("spine_rail",
                CubeListBuilder.create().texOffs(TITAN_U + 16, TITAN_V + 28).addBox(-1.45F, 0.45F, 2.55F, 2.9F, 10.6F, 1.15F),
                PartPose.ZERO);
        for (int i = 0; i < 5; i++) {
            body.addOrReplaceChild("spine_cell_" + i,
                    CubeListBuilder.create().texOffs(NEON_U, NEON_V + i * 8)
                            .addBox(-0.85F, 0.95F + i * 1.95F, 3.55F, 1.7F, 1.05F, 0.38F),
                    PartPose.ZERO);
        }
        // Парные хромированные силовые трубки вдоль позвоночника
        body.addOrReplaceChild("spine_conduit_r",
                CubeListBuilder.create().texOffs(CHROME_U, CHROME_V).addBox(-2.15F, 1.2F, 2.95F, 0.55F, 8.4F, 0.55F),
                PartPose.ZERO);
        body.addOrReplaceChild("spine_conduit_l",
                CubeListBuilder.create().texOffs(CHROME_U, CHROME_V).addBox(1.60F, 1.2F, 2.95F, 0.55F, 8.4F, 0.55F),
                PartPose.ZERO);

        // ТАКТИЧЕСКАЯ ПЕРЕВЯЗЬ, ПОЯС С ПОДСУМКАМИ И ЗАДНИЙ ЭНЕРГОБЛОК
        body.addOrReplaceChild("cyber_harness_front",
                CubeListBuilder.create().texOffs(HARNESS_U, HARNESS_V).addBox(-1.05F, -0.15F, -3.12F, 1.65F, 12.2F, 0.52F),
                PartPose.rotation(0.0F, 0.0F, -0.50F));
        body.addOrReplaceChild("cyber_harness_buckle",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V + 16).addBox(-1.35F, 4.1F, -3.32F, 1.95F, 1.35F, 0.48F),
                PartPose.rotation(0.0F, 0.0F, -0.50F));
        body.addOrReplaceChild("chest_data_cell_1",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 40).addBox(1.95F, 5.25F, -3.18F, 0.85F, 1.85F, 0.65F),
                PartPose.rotation(0.0F, 0.0F, -0.22F));
        body.addOrReplaceChild("chest_data_led_1",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V + 24).addBox(2.15F, 5.45F, -3.32F, 0.45F, 0.45F, 0.25F),
                PartPose.rotation(0.0F, 0.0F, -0.22F));

        body.addOrReplaceChild("waist_cyber_belt",
                CubeListBuilder.create().texOffs(HARNESS_U, HARNESS_V + 16).addBox(-4.75F, 9.65F, -2.88F, 9.5F, 2.15F, 5.76F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_buckle_outer",
                CubeListBuilder.create().texOffs(TITAN_U + 24, TITAN_V).addBox(-1.55F, 9.55F, -3.22F, 3.1F, 2.25F, 0.58F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_buckle_orange",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V + 24).addBox(-0.85F, 10.15F, -3.38F, 1.7F, 1.05F, 0.35F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_pouch_r",
                CubeListBuilder.create().texOffs(HARNESS_U + 16, HARNESS_V).addBox(-4.45F, 9.45F, -3.45F, 1.95F, 2.35F, 0.95F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_pouch_l",
                CubeListBuilder.create().texOffs(HARNESS_U + 16, HARNESS_V).addBox(2.50F, 9.45F, -3.45F, 1.95F, 2.35F, 0.95F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_battery_pack",
                CubeListBuilder.create().texOffs(TITAN_U + 12, TITAN_V + 40).addBox(-2.75F, 9.25F, 2.65F, 5.5F, 2.55F, 1.35F),
                PartPose.ZERO);
        body.addOrReplaceChild("waist_battery_neon",
                CubeListBuilder.create().texOffs(NEON_U + 12, NEON_V).addBox(-1.95F, 10.15F, 3.85F, 3.9F, 0.65F, 0.32F),
                PartPose.ZERO);

        // РУКИ: СЕГМЕНТИРОВАННЫЕ НАПЛЕЧНИКИ, ГИДРОПОРШНИ, НАЛОКОТНИКИ, КРЮКОМЁТ (Л) И СТАБИЛИЗАТОР КАТАНЫ (П)
        buildDetailedCyberArm(rightArm, true);
        buildDetailedCyberArm(leftArm, false);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildDetailedCyberArm(PartDefinition arm, boolean isRight) {
        float xMin = isRight ? -3.0F : -1.0F;
        float outerSign = isRight ? -1.0F : 1.0F;
        float outerFaceX = isRight ? (xMin - 0.95F) : (xMin + 4.35F);

        // Баллистический рукав
        arm.addOrReplaceChild("sleeve_kevlar",
                CubeListBuilder.create().texOffs(KEVLAR_U, KEVLAR_V + 16).addBox(xMin - 0.36F, -2.2F, -2.36F, 4.72F, 10.55F, 4.72F),
                PartPose.ZERO);

        // Верхний и нижний многослойные карбоново-титановые наплечники
        arm.addOrReplaceChild("pauldron_upper",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 14).addBox(xMin - 0.88F, -2.68F, -2.78F, 5.76F, 2.95F, 5.56F),
                PartPose.rotation(0.0F, 0.0F, outerSign * 0.10F));
        arm.addOrReplaceChild("pauldron_lower_wing",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 14).addBox(xMin - 0.96F, 0.05F, -2.65F, 5.92F, 1.35F, 5.30F),
                PartPose.rotation(0.0F, 0.0F, outerSign * 0.14F));
        arm.addOrReplaceChild("pauldron_neon_bar",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V + 8).addBox(xMin - 1.02F, -0.35F, -2.82F, 6.04F, 0.42F, 5.64F),
                PartPose.rotation(0.0F, 0.0F, outerSign * 0.10F));
        arm.addOrReplaceChild("pauldron_orange_mark",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V).addBox(outerFaceX, -2.15F, -1.25F, 0.62F, 1.45F, 2.5F),
                PartPose.ZERO);

        // Хромированный бицепс-поршень и титановый налокотник
        arm.addOrReplaceChild("bicep_piston",
                CubeListBuilder.create().texOffs(CHROME_U, CHROME_V + 16).addBox(outerFaceX + (isRight ? 0.15F : -0.15F), 1.4F, -0.45F, 0.55F, 3.6F, 0.9F),
                PartPose.ZERO);
        arm.addOrReplaceChild("elbow_armor",
                CubeListBuilder.create().texOffs(TITAN_U + 16, TITAN_V + 14).addBox(xMin - 0.58F, 2.75F, 1.85F, 5.16F, 2.15F, 0.98F),
                PartPose.ZERO);

        // Детализированный кибер-наруч предплечья с ремнями и щитком кисти
        arm.addOrReplaceChild("gauntlet_shell",
                CubeListBuilder.create().texOffs(CARBON_U + 16, CARBON_V + 14).addBox(xMin - 0.56F, 4.95F, -2.56F, 5.12F, 4.95F, 5.12F),
                PartPose.ZERO);
        for (int s = 0; s < 2; s++) {
            float yStrap = 5.75F + s * 2.05F;
            arm.addOrReplaceChild("gauntlet_strap_" + s,
                    CubeListBuilder.create().texOffs(HARNESS_U, HARNESS_V + 32).addBox(xMin - 0.66F, yStrap, -2.66F, 5.32F, 0.62F, 5.32F),
                    PartPose.ZERO);
        }

        // Уникальное оснащение каждой руки:
        // Левая рука — встроенный крюк-кошка с медной катушкой и неоновым эмиттером
        // Правая рука — силовой стабилизатор кибер-катаны с оранжевым индикатором и защитой костяшек
        if (!isRight) {
            arm.addOrReplaceChild("grapple_launcher_body",
                    CubeListBuilder.create().texOffs(TITAN_U + 24, TITAN_V + 20).addBox(xMin + 3.85F, 5.25F, -1.25F, 1.15F, 4.15F, 2.5F),
                    PartPose.ZERO);
            arm.addOrReplaceChild("grapple_copper_coil",
                    CubeListBuilder.create().texOffs(COPPER_U, COPPER_V + 16).addBox(xMin + 4.35F, 6.05F, -0.95F, 0.85F, 1.65F, 1.9F),
                    PartPose.ZERO);
            arm.addOrReplaceChild("grapple_neon_emitter",
                    CubeListBuilder.create().texOffs(NEON_U + 16, NEON_V + 16).addBox(xMin + 4.25F, 8.85F, -0.65F, 0.75F, 0.95F, 1.3F),
                    PartPose.ZERO);
        } else {
            arm.addOrReplaceChild("katana_brace_rail",
                    CubeListBuilder.create().texOffs(CHROME_U + 16, CHROME_V).addBox(xMin - 0.92F, 5.25F, -0.75F, 0.55F, 4.35F, 1.5F),
                    PartPose.ZERO);
            arm.addOrReplaceChild("katana_brace_led",
                    CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V + 32).addBox(xMin - 1.02F, 6.55F, -0.45F, 0.35F, 2.25F, 0.9F),
                    PartPose.ZERO);
            arm.addOrReplaceChild("knuckle_guard",
                    CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 32).addBox(xMin - 0.65F, 9.25F, -1.75F, 0.55F, 1.05F, 3.5F),
                    PartPose.ZERO);
        }
    }

    // =========================================================================
    // 3. КИБЕР-ПОНОЖИ GHOSTRUNNER: БЁДРА, ГИДРОПОРШНИ, ПОДСУМКИ И НАКОЛЕННИКИ (30 деталей)
    // =========================================================================
    public static LayerDefinition createLeggingsLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition rightLeg = root.getChild("right_leg");
        PartDefinition leftLeg = root.getChild("left_leg");

        // Тазовый бронеблок и боковые стабилизаторы-крылышки
        body.addOrReplaceChild("pelvis_carbon_guard",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 32).addBox(-4.52F, 10.45F, -2.62F, 9.04F, 2.35F, 5.24F),
                PartPose.ZERO);
        body.addOrReplaceChild("groin_titanium_plate",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 32).addBox(-1.75F, 10.65F, -2.95F, 3.5F, 2.55F, 0.75F),
                PartPose.ZERO);
        body.addOrReplaceChild("hip_fin_r",
                CubeListBuilder.create().texOffs(TITAN_U + 16, TITAN_V + 32).addBox(-5.15F, 10.35F, -1.65F, 0.85F, 2.25F, 3.3F),
                PartPose.rotation(0.0F, 0.0F, 0.14F));
        body.addOrReplaceChild("hip_fin_l",
                CubeListBuilder.create().texOffs(TITAN_U + 16, TITAN_V + 32).addBox(4.30F, 10.35F, -1.65F, 0.85F, 2.25F, 3.3F),
                PartPose.rotation(0.0F, 0.0F, -0.14F));

        buildDetailedCyberLeg(rightLeg, true);
        buildDetailedCyberLeg(leftLeg, false);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildDetailedCyberLeg(PartDefinition leg, boolean isRight) {
        float outerX = isRight ? -2.78F : 2.34F;

        // Рифлёные баллистические штаны
        leg.addOrReplaceChild("leg_kevlar_base",
                CubeListBuilder.create().texOffs(KEVLAR_U, KEVLAR_V + 24).addBox(-2.26F, 0.0F, -2.26F, 4.52F, 9.1F, 4.52F),
                PartPose.ZERO);

        // Многослойные скошенные набедренные карбоновые щитки
        leg.addOrReplaceChild("thigh_front_plate",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 36).addBox(-2.45F, 0.55F, -2.65F, 4.9F, 3.95F, 0.95F),
                PartPose.rotation(-0.05F, 0.0F, 0.0F));
        leg.addOrReplaceChild("thigh_back_plate",
                CubeListBuilder.create().texOffs(CARBON_U + 12, CARBON_V + 36).addBox(-2.45F, 0.65F, 1.72F, 4.9F, 3.85F, 0.85F),
                PartPose.ZERO);

        // Двойные набедренные тактические ремни и боковой подсумок / крепление ножен
        leg.addOrReplaceChild("thigh_strap_top",
                CubeListBuilder.create().texOffs(HARNESS_U, HARNESS_V + 40).addBox(-2.52F, 1.65F, -2.52F, 5.04F, 0.72F, 5.04F),
                PartPose.ZERO);
        leg.addOrReplaceChild("thigh_strap_bot",
                CubeListBuilder.create().texOffs(HARNESS_U, HARNESS_V + 40).addBox(-2.52F, 3.25F, -2.52F, 5.04F, 0.72F, 5.04F),
                PartPose.ZERO);

        float pouchX = isRight ? -3.12F : 2.28F;
        leg.addOrReplaceChild("thigh_holster",
                CubeListBuilder.create().texOffs(HARNESS_U + 18, HARNESS_V + 24).addBox(pouchX, 1.35F, -1.15F, 0.84F, 2.85F, 2.3F),
                PartPose.ZERO);

        // Внешний хромированный гидропоршень и светящаяся неоновая энергошина
        leg.addOrReplaceChild("thigh_piston",
                CubeListBuilder.create().texOffs(CHROME_U, CHROME_V + 24).addBox(outerX, 0.85F, 0.85F, 0.44F, 5.85F, 0.58F),
                PartPose.ZERO);
        leg.addOrReplaceChild("thigh_neon_rail",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V + 32).addBox(outerX + (isRight ? -0.05F : 0.05F), 1.45F, -0.45F, 0.42F, 4.95F, 0.65F),
                PartPose.ZERO);

        // Многослойный титановый наколенник с оранжевым акцентом и медными заклёпками
        leg.addOrReplaceChild("knee_base_pad",
                CubeListBuilder.create().texOffs(HARNESS_U, HARNESS_V + 24).addBox(-2.38F, 4.55F, -2.58F, 4.76F, 2.35F, 0.85F),
                PartPose.ZERO);
        leg.addOrReplaceChild("knee_titanium_cap",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 36).addBox(-1.85F, 4.75F, -2.98F, 3.7F, 1.95F, 0.72F),
                PartPose.ZERO);
        leg.addOrReplaceChild("knee_orange_bar",
                CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V + 40).addBox(-1.25F, 5.42F, -3.14F, 2.5F, 0.48F, 0.32F),
                PartPose.ZERO);
        leg.addOrReplaceChild("knee_bolt_l",
                CubeListBuilder.create().texOffs(COPPER_U, COPPER_V + 32).addBox(-1.55F, 5.45F, -3.08F, 0.35F, 0.45F, 0.25F),
                PartPose.ZERO);
        leg.addOrReplaceChild("knee_bolt_r",
                CubeListBuilder.create().texOffs(COPPER_U, COPPER_V + 32).addBox(1.20F, 5.45F, -3.08F, 0.35F, 0.45F, 0.25F),
                PartPose.ZERO);
    }

    // =========================================================================
    // 4. ПАРКУР-САПОГИ GHOSTRUNNER: ЩИТКИ, ПОРШНИ ПЯТКИ, МАГНИТНЫЕ КАТУШКИ (26 деталей)
    // =========================================================================
    public static LayerDefinition createBootsLayer() {
        MeshDefinition mesh = createEmptyHumanoidMesh();
        PartDefinition root = mesh.getRoot();
        buildDetailedCyberBoot(root.getChild("right_leg"), true);
        buildDetailedCyberBoot(root.getChild("left_leg"), false);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void buildDetailedCyberBoot(PartDefinition leg, boolean isRight) {
        float buckleX = isRight ? -2.86F : 2.50F;

        // Высокий карбоновый каркас сапога и мягкий верхний манжет
        leg.addOrReplaceChild("boot_carbon_shaft",
                CubeListBuilder.create().texOffs(CARBON_U, CARBON_V + 18).addBox(-2.46F, 6.25F, -2.46F, 4.92F, 5.45F, 4.92F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_top_cuff",
                CubeListBuilder.create().texOffs(HARNESS_U, HARNESS_V + 16).addBox(-2.62F, 6.00F, -2.62F, 5.24F, 0.95F, 5.24F),
                PartPose.ZERO);

        // Титановый щиток голени с вентиляцией
        leg.addOrReplaceChild("boot_shin_armor",
                CubeListBuilder.create().texOffs(TITAN_U, TITAN_V + 18).addBox(-1.92F, 6.65F, -2.88F, 3.84F, 3.55F, 0.68F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_shin_vent",
                CubeListBuilder.create().texOffs(VENT_U, VENT_V + 32).addBox(-1.15F, 7.25F, -2.98F, 2.3F, 1.35F, 0.28F),
                PartPose.ZERO);

        // Двойные силовые ремни с оранжевыми замками-пряжками
        for (int i = 0; i < 2; i++) {
            float y = 7.35F + i * 1.75F;
            leg.addOrReplaceChild("boot_strap_" + i,
                    CubeListBuilder.create().texOffs(HARNESS_U + 12, HARNESS_V + 32).addBox(-2.60F, y, -2.60F, 5.20F, 0.58F, 5.20F),
                    PartPose.ZERO);
            leg.addOrReplaceChild("boot_buckle_" + i,
                    CubeListBuilder.create().texOffs(ORANGE_U, ORANGE_V + 16).addBox(buckleX, y - 0.1F, -0.45F, 0.38F, 0.78F, 0.90F),
                    PartPose.ZERO);
        }

        // Неоновая магнитная катушка для бега по стенам
        leg.addOrReplaceChild("boot_neon_coil",
                CubeListBuilder.create().texOffs(NEON_U, NEON_V + 40).addBox(-2.66F, 8.30F, -2.66F, 5.32F, 0.45F, 5.32F),
                PartPose.ZERO);

        // Задний хромированный амортизатор-поршень (гасит падения при паркуре)
        leg.addOrReplaceChild("boot_heel_piston",
                CubeListBuilder.create().texOffs(CHROME_U + 16, CHROME_V + 16).addBox(-0.65F, 6.95F, 2.35F, 1.3F, 3.65F, 0.75F),
                PartPose.rotation(-0.08F, 0.0F, 0.0F));
        leg.addOrReplaceChild("boot_heel_housing",
                CubeListBuilder.create().texOffs(TITAN_U + 16, TITAN_V + 36).addBox(-2.15F, 10.15F, 2.15F, 4.3F, 1.65F, 0.78F),
                PartPose.ZERO);

        // Усиленный скульптурный мысок и толстая магнитная подошва с неоновой вставкой
        leg.addOrReplaceChild("boot_toe_box",
                CubeListBuilder.create().texOffs(CARBON_U + 16, CARBON_V + 18).addBox(-2.42F, 10.05F, -3.45F, 4.84F, 1.75F, 1.38F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_titanium_toecap",
                CubeListBuilder.create().texOffs(TITAN_U + 24, TITAN_V + 18).addBox(-1.95F, 10.30F, -3.65F, 3.90F, 1.30F, 0.75F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_mag_sole",
                CubeListBuilder.create().texOffs(SOLE_U, SOLE_V).addBox(-2.58F, 11.45F, -3.55F, 5.16F, 0.80F, 6.25F),
                PartPose.ZERO);
        leg.addOrReplaceChild("boot_sole_neon_pad",
                CubeListBuilder.create().texOffs(NEON_U + 20, NEON_V + 40).addBox(-1.85F, 11.82F, -2.85F, 3.70F, 0.45F, 4.65F),
                PartPose.ZERO);
    }
}
