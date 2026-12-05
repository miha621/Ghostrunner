package com.ghostrunner.mod.item;

import com.ghostrunner.mod.GhostrunnerMod;
import com.ghostrunner.mod.client.armor.ModModelLayers;
import com.ghostrunner.mod.client.armor.RunnerArmorModel;
import com.ghostrunner.mod.client.armor.RunnerArmorTexture;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class RunnerArmorItem extends ArmorItem {

    public RunnerArmorItem(Type type) {
        super(ModArmorMaterials.EXOSUIT, type, new Properties()
                .stacksTo(1)
                .fireResistant()
                .rarity(Rarity.EPIC));
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return GhostrunnerMod.MOD_ID + ":runner_armor_dynamic";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        switch (this.getType()) {
            case HELMET -> tooltip.add(Component.literal("Боевой кибер-визор с тактической подсветкой HUD").withStyle(ChatFormatting.AQUA));
            case CHESTPLATE -> tooltip.add(Component.literal("Карбоновый экзоскелет со спинным энергоядром").withStyle(ChatFormatting.GRAY));
            case LEGGINGS -> tooltip.add(Component.literal("Сервоприводы ног для подката и бега по стенам").withStyle(ChatFormatting.GRAY));
            case BOOTS -> tooltip.add(Component.literal("Магнитные паркур-сапоги с амортизаторами падения").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.literal("Полный сет Ghostrunner: +скорость, защита, неразрушимость").withStyle(ChatFormatting.GOLD));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private RunnerArmorModel armorModel;

            private ModelLayerLocation getLayerForType() {
                return switch (RunnerArmorItem.this.getType()) {
                    case HELMET -> ModModelLayers.RUNNER_HELMET;
                    case CHESTPLATE -> ModModelLayers.RUNNER_CHESTPLATE;
                    case LEGGINGS -> ModModelLayers.RUNNER_LEGGINGS;
                    case BOOTS -> ModModelLayers.RUNNER_BOOTS;
                };
            }

            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(
                    LivingEntity livingEntity, ItemStack itemStack,
                    EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                RunnerArmorTexture.ensureRegistered();
                if (this.armorModel == null) {
                    this.armorModel = new RunnerArmorModel(
                            Minecraft.getInstance().getEntityModels().bakeLayer(getLayerForType())
                    );
                }
                return this.armorModel;
            }
        });
    }
}
