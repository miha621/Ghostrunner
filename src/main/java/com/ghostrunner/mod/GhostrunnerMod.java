package com.ghostrunner.mod;

import com.ghostrunner.mod.entity.ModEntities;
import com.ghostrunner.mod.item.ModItems;
import com.ghostrunner.mod.network.ModMessages;
import com.ghostrunner.mod.sound.ModSounds;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(GhostrunnerMod.MOD_ID)
public class GhostrunnerMod {
    public static final String MOD_ID = "ghostrunner";

    public GhostrunnerMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModSounds.register(modEventBus);
        ModItems.register(modEventBus);
        ModEntities.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::addCreative);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModMessages::register);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.CYBER_KATANA);
            event.accept(ModItems.RUNNER_HELMET);
            event.accept(ModItems.RUNNER_CHESTPLATE);
            event.accept(ModItems.RUNNER_LEGGINGS);
            event.accept(ModItems.RUNNER_BOOTS);
        }
    }
}
