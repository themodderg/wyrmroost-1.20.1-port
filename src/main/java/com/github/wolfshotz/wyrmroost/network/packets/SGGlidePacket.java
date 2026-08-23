package com.github.wolfshotz.wyrmroost.network.packets;

import com.github.wolfshotz.wyrmroost.entities.dragon.SilverGliderEntity;
import com.github.wolfshotz.wyrmroost.network.WRNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SGGlidePacket
{
    private final boolean gliding;

    public SGGlidePacket(boolean gliding)
    {
        this.gliding = gliding;
    }

    public static void encode(SGGlidePacket msg, FriendlyByteBuf buf)
    {
        buf.writeBoolean(msg.gliding);
    }

    public static SGGlidePacket decode(FriendlyByteBuf buf)
    {
        return new SGGlidePacket(buf.readBoolean());
    }

    public static void handle(SGGlidePacket msg, Supplier<NetworkEvent.Context> ctxSup)
    {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() ->
        {
            Player receiver = ctx.getSender();
            if (receiver != null && !receiver.getPassengers().isEmpty())
            {
                Entity entity = receiver.getFirstPassenger();
                if (entity instanceof SilverGliderEntity)
                {
                    ((SilverGliderEntity) entity).isGliding = msg.gliding;
                }
            }
        });
        ctx.setPacketHandled(true);
    }

    public static void send(boolean gliding)
    {
        WRNetwork.INSTANCE.sendToServer(new SGGlidePacket(gliding));
    }
}
