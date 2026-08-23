package com.github.wolfshotz.wyrmroost.network.packets;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.github.wolfshotz.wyrmroost.entities.dragon.AbstractDragonEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class KeybindPacket
{
    public static final byte MOUNT_KEY1 = 1;
    public static final byte MOUNT_KEY2 = 2;

    private final byte key;
    private final int mods;
    private final boolean pressed;

    public KeybindPacket(byte key, int mods, boolean pressed)
    {
        this.key = key;
        this.mods = mods;
        this.pressed = pressed;
    }

    public static void encode(KeybindPacket msg, FriendlyByteBuf buf)
    {
        buf.writeByte(msg.key);
        buf.writeInt(msg.mods);
        buf.writeBoolean(msg.pressed);
    }

    public static KeybindPacket decode(FriendlyByteBuf buf)
    {
        return new KeybindPacket(buf.readByte(), buf.readInt(), buf.readBoolean());
    }

    public static void handle(KeybindPacket msg, Supplier<NetworkEvent.Context> ctxSup)
    {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() ->
        {
            Player player = ctx.getSender();
            if (player != null) msg.process(player);
        });
        ctx.setPacketHandled(true);
    }

    private boolean process(Player player)
    {
        switch (key)
        {
            case MOUNT_KEY1:
            case MOUNT_KEY2:
                Entity vehicle = player.getVehicle();
                if (vehicle instanceof AbstractDragonEntity)
                {
                    AbstractDragonEntity dragon = ((AbstractDragonEntity) vehicle);
                    if (dragon.isTame() && dragon.getControllingPlayer() == player)
                        dragon.recievePassengerKeybind(key, mods, pressed);
                }
                break;
            default:
                Wyrmroost.LOG.warn(String.format("Recieved invalid keybind code: %s How tf did u break this", key));
                return false;
        }
        return true;
    }
}
