package com.github.wolfshotz.wyrmroost.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class RenameEntityPacket
{
    private final UUID entity;
    private final Component text;

    public RenameEntityPacket(UUID entity, Component text)
    {
        this.entity = entity;
        this.text = text;
    }

    public RenameEntityPacket(Entity entity, Component text)
    {
        this(entity.getUUID(), text);
    }

    public static void encode(RenameEntityPacket msg, FriendlyByteBuf buf)
    {
        buf.writeUUID(msg.entity);
        buf.writeComponent(msg.text);
    }

    public static RenameEntityPacket decode(FriendlyByteBuf buf)
    {
        return new RenameEntityPacket(buf.readUUID(), buf.readComponent());
    }

    public static void handle(RenameEntityPacket msg, Supplier<NetworkEvent.Context> ctxSup)
    {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() ->
        {
            ServerPlayer sender = ctx.getSender();
            if (sender == null) return;
            Entity e = sender.serverLevel().getEntity(msg.entity);
            if (e != null) e.setCustomName(msg.text);
        });
        ctx.setPacketHandled(true);
    }
}
