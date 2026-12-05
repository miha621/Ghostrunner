package com.ghostrunner.mod.item;

import com.ghostrunner.mod.GhostrunnerMod;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GhostrunnerMod.MOD_ID);

    public static final RegistryObject<Item> CYBER_KATANA =
            ITEMS.register("cyber_katana", CyberKatanaItem::new);

    public static final RegistryObject<Item> RUNNER_HELMET =
            ITEMS.register("runner_helmet", () -> new RunnerArmorItem(ArmorItem.Type.HELMET));

    public static final RegistryObject<Item> RUNNER_CHESTPLATE =
            ITEMS.register("runner_chestplate", () -> new RunnerArmorItem(ArmorItem.Type.CHESTPLATE));

    public static final RegistryObject<Item> RUNNER_LEGGINGS =
            ITEMS.register("runner_leggings", () -> new RunnerArmorItem(ArmorItem.Type.LEGGINGS));

    public static final RegistryObject<Item> RUNNER_BOOTS =
            ITEMS.register("runner_boots", () -> new RunnerArmorItem(ArmorItem.Type.BOOTS));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
