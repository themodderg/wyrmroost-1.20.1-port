package com.github.wolfshotz.wyrmroost.registry;

import com.github.wolfshotz.wyrmroost.client.ClientEvents;
import com.github.wolfshotz.wyrmroost.network.packets.KeybindPacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import com.github.wolfshotz.wyrmroost.network.WRNetwork;
import org.lwjgl.glfw.GLFW;

/**
 * @see GLFW
 */
// RegisterKeyMappingsEvent is a MOD-bus event; must set bus = Bus.MOD explicitly since
// EventBusSubscriber defaults to FORGE.
@Mod.EventBusSubscriber(modid = com.github.wolfshotz.wyrmroost.Wyrmroost.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class WRKeybind extends KeyMapping
{
    private final byte id;
    private boolean prevIsPressed;

    public WRKeybind(String name, int keyCode, byte packetKeyID)
    {
        super(name, KeyConflictContext.IN_GAME, KeyModifier.NONE, InputConstants.Type.KEYSYM.getOrCreate(keyCode), "keyCategory.wyrmroost");
        this.id = packetKeyID;
    }

    @Override
    public void setDown(boolean pressed)
    {
        super.setDown(pressed);

        if (ClientEvents.getPlayer() != null && prevIsPressed != pressed)
        {
            byte mods = 0;
            if (Screen.hasAltDown()) mods |= GLFW.GLFW_MOD_ALT;
            if (Screen.hasControlDown()) mods |= GLFW.GLFW_MOD_CONTROL;
            if (Screen.hasShiftDown()) mods |= GLFW.GLFW_MOD_SHIFT;
            WRNetwork.INSTANCE.sendToServer(new KeybindPacket(id, mods, pressed));
        }
        prevIsPressed = pressed;
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event)
    {
        event.register(new WRKeybind("key.genericAttack", GLFW.GLFW_KEY_V, KeybindPacket.MOUNT_KEY1));
        event.register(new WRKeybind("key.specialAttack", GLFW.GLFW_KEY_G, KeybindPacket.MOUNT_KEY2));
    }
}
