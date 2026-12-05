package com.ghostrunner.mod.item;

import com.ghostrunner.mod.GhostrunnerMod;
import com.ghostrunner.mod.client.armor.ModModelLayers;
import com.ghostrunner.mod.client.armor.RunnerArmorModel;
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
        return GhostrunnerMod.MOD_ID + ":textures/models/armor/runner_armor.png";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        switch (this.getType()) {
            case HELMET -> tooltip.add(Component.literal("Кибер-шлем Джека с V-визором и капюшоном ниндзя").withStyle(ChatFormatting.GOLD));
            case CHESTPLATE -> tooltip.add(Component.literal("Асимметричная техно-куртка, золотая перевязь и кибер-рука").withStyle(ChatFormatting.RED));
            case LEGGINGS -> tooltip.add(Component.literal("Чёрные штаны кибер-ниндзя с полами ткани и пряжкой").withStyle(ChatFormatting.GRAY));
            case BOOTS -> tooltip.add(Component.literal("Обтекаемые стелс-сапоги с амортизаторами падения").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.literal("Полный сет Ghostrunner: +скорость, защита, неразрушимость").withStyle(ChatFormatting.AQUA));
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
