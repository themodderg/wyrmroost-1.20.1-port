package com.github.wolfshotz.wyrmroost.client;

import com.github.wolfshotz.wyrmroost.client.screen.DragonInvScreen;
import com.github.wolfshotz.wyrmroost.entities.dragon.AbstractDragonEntity;
import com.github.wolfshotz.wyrmroost.registry.WRBlocks;
import com.github.wolfshotz.wyrmroost.registry.WRIO;
import com.github.wolfshotz.wyrmroost.util.animation.IAnimatable;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/**
 * EventBus listeners on CLIENT distribution
 * Also a client helper class because yes.
 */
@SuppressWarnings("unused")
@Mod.EventBusSubscriber(modid = com.github.wolfshotz.wyrmroost.Wyrmroost.MOD_ID, value = Dist.CLIENT)
public class ClientEvents
{
    public static final List<Runnable> CALLBACKS = new ArrayList<>();
    public static final Collection<Pair<ResourceLocation, Function<EntityRendererProvider.Context, EntityRenderer>>> RENDERERS = new ArrayList<>();

    public static void load(IEventBus bus) {

        bus.addListener(ClientEvents::clientSetup);
        bus.addListener(ClientEvents::registerEntityRenderers);
    }

    // ====================
    //       Mod Bus
    // ====================

    public static void clientSetup(final FMLClientSetupEvent event)
    {
        event.enqueueWork(() -> {
            MenuScreens.register(WRIO.DRAGON_INVENTORY.get(), DragonInvScreen::new);
            ItemBlockRenderTypes.setRenderLayer(WRBlocks.ROYAL_FIRE.get(), RenderType.cutout());
        });
        CALLBACKS.forEach(Runnable::run);
        CALLBACKS.clear();
    }

    // =====================
    //      Forge Bus
    // =====================

    @SubscribeEvent
    public static void cameraPerspective(ViewportEvent.ComputeCameraAngles event)
    {
        Minecraft mc = getClient();
        Entity entity = mc.player.getVehicle();
        if (!(entity instanceof AbstractDragonEntity)) return;
        CameraType view = mc.options.getCameraType();

        if (view != CameraType.FIRST_PERSON)
            ((AbstractDragonEntity) entity).setMountCameraAngles(view == CameraType.THIRD_PERSON_BACK, event);
    }

    // =====================

    // for class loading issues
    public static Minecraft getClient()
    {
        return Minecraft.getInstance();
    }

    public static ClientLevel getLevel()
    {
        return getClient().level;
    }

    public static Player getPlayer()
    {
        return getClient().player;
    }

    public static Vec3 getProjectedView()
    {
        return getClient().gameRenderer.getMainCamera().getPosition();
    }

    public static float getPartialTicks()
    {
        return getClient().getPartialTick();
    }

    public static boolean handleAnimationPacket(int entityID, int animationIndex)
    {
        Level world = ClientEvents.getLevel();

        if (world.getEntity(entityID) instanceof IAnimatable entity) {
            if (animationIndex < 0) entity.setAnimation(IAnimatable.NO_ANIMATION);
            else entity.setAnimation(entity.getAnimations()[animationIndex]);
        }
        return true;
    }

     // on the mod event bus only on the physical client
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        RENDERERS.forEach((pair) -> {
            event.registerEntityRenderer(EntityType.byString(pair.getFirst().toString()).orElseThrow(),
                    // Pass the context to an empty (default) constructor call
                    context -> pair.getSecond().apply(context)
            );
        });
    }

}
