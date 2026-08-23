package com.github.wolfshotz.wyrmroost;

import com.github.wolfshotz.wyrmroost.client.ClientEvents;
import com.github.wolfshotz.wyrmroost.network.WRNetwork;
import com.github.wolfshotz.wyrmroost.registry.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Wyrmroost.MOD_ID)
public class Wyrmroost
{
    public static final String MOD_ID = "wyrmroost";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    public Wyrmroost()
    {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        WRBlocks.REGISTRY.register(bus);
        WRIO.REGISTRY.register(bus);
        WRSounds.REGISTRY.register(bus);
        WRCreativeModeTab.REGISTRY.register(bus);
        WREntities.Attributes.REGISTRY.register(bus);
        WREntities.REGISTRY.register(bus);
        WRItems.REGISTRY.register(bus);

        CommonEvents.load(bus);
        if (FMLLoader.getDist() == Dist.CLIENT) ClientEvents.load(bus);

        WRNetwork.register();

        ModLoadingContext ctx = ModLoadingContext.get();
        ctx.registerConfig(ModConfig.Type.COMMON, WRConfig.Common.SPEC);
        ctx.registerConfig(ModConfig.Type.CLIENT, WRConfig.Client.SPEC);
        ctx.registerConfig(ModConfig.Type.SERVER, WRConfig.Server.SPEC);
    }

    public static ResourceLocation rl(String path) { return new ResourceLocation(MOD_ID, path); }
}
