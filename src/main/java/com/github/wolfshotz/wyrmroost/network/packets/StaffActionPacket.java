package com.github.wolfshotz.wyrmroost.network.packets;

import com.github.wolfshotz.wyrmroost.items.staff.DragonStaffItem;
import com.github.wolfshotz.wyrmroost.items.staff.StaffAction;
import com.github.wolfshotz.wyrmroost.registry.WRItems;
import com.github.wolfshotz.wyrmroost.util.ModUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class StaffActionPacket
{
    private final StaffAction action;

    public StaffActionPacket(StaffAction action)
    {
        this.action = action;
    }

    public static void encode(StaffActionPacket msg, FriendlyByteBuf buf)
    {
        buf.writeInt(msg.action.ordinal());
    }

    public static StaffActionPacket decode(FriendlyByteBuf buf)
    {
        return new StaffActionPacket(StaffAction.VALUES[buf.readInt()]);
    }

    public static void handle(StaffActionPacket msg, Supplier<NetworkEvent.Context> ctxSup)
    {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() ->
        {
            Player player = ctx.getSender();
            if (player == null) return;
            ItemStack stack = ModUtils.getHeldStack(player, WRItems.DRAGON_STAFF.get());
            if (stack != null) DragonStaffItem.setAction(msg.action, player, stack);
        });
        ctx.setPacketHandled(true);
    }
}
