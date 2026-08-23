package com.github.wolfshotz.wyrmroost.network.packets;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.github.wolfshotz.wyrmroost.client.ClientEvents;
import com.github.wolfshotz.wyrmroost.network.WRNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class AddPassengerPacket
{
    private final int passengerID;
    private final int vehicleID;

    public AddPassengerPacket(int passengerID, int vehicleID)
    {
        this.passengerID = passengerID;
        this.vehicleID = vehicleID;
    }

    public AddPassengerPacket(Entity passenger, Entity vehicle)
    {
        this(passenger.getId(), vehicle.getId());
    }

    public static void encode(AddPassengerPacket msg, FriendlyByteBuf buf)
    {
        buf.writeInt(msg.passengerID);
        buf.writeInt(msg.vehicleID);
    }

    public static AddPassengerPacket decode(FriendlyByteBuf buf)
    {
        return new AddPassengerPacket(buf.readInt(), buf.readInt());
    }

    public static void handle(AddPassengerPacket msg, Supplier<NetworkEvent.Context> ctxSup)
    {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() ->
        {
            if (FMLLoader.getDist() == Dist.CLIENT) msg.handleClient();
        });
        ctx.setPacketHandled(true);
    }

    @OnlyIn(Dist.CLIENT)
    private void handleClient()
    {
        Level world = ClientEvents.getLevel();
        Entity passenger = world.getEntity(passengerID);
        Entity vehicle = world.getEntity(vehicleID);
        if (passenger == null || vehicle == null || !passenger.startRiding(vehicle, true))
        {
            Wyrmroost.LOG.warn("Could not add passenger on client...");
        }
    }

    public static void send(Entity passenger, Entity vehicle)
    {
        WRNetwork.INSTANCE.send(PacketDistributor.ALL.noArg(), new AddPassengerPacket(passenger, vehicle));
    }
}
