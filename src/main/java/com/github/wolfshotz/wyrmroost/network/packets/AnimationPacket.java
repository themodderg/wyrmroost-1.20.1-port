package com.github.wolfshotz.wyrmroost.network.packets;

import com.github.wolfshotz.wyrmroost.client.ClientEvents;
import com.github.wolfshotz.wyrmroost.network.WRNetwork;
import com.github.wolfshotz.wyrmroost.util.animation.Animation;
import com.github.wolfshotz.wyrmroost.util.animation.IAnimatable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import org.apache.commons.lang3.ArrayUtils;

import java.util.function.Supplier;

public class AnimationPacket
{
    private final int entityID;
    private final int animationIndex;

    public AnimationPacket(int entityID, int animationIndex)
    {
        this.entityID = entityID;
        this.animationIndex = animationIndex;
    }

    public static void encode(AnimationPacket msg, FriendlyByteBuf buf)
    {
        buf.writeInt(msg.entityID);
        buf.writeInt(msg.animationIndex);
    }

    public static AnimationPacket decode(FriendlyByteBuf buf)
    {
        return new AnimationPacket(buf.readInt(), buf.readInt());
    }

    public static void handle(AnimationPacket msg, Supplier<NetworkEvent.Context> ctxSup)
    {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() ->
        {
            if (FMLLoader.getDist() == Dist.CLIENT)
                ClientEvents.handleAnimationPacket(msg.entityID, msg.animationIndex);
        });
        ctx.setPacketHandled(true);
    }

    public static <T extends Entity & IAnimatable> void send(T entity, Animation animation)
    {
        if (!entity.level().isClientSide())
        {
            entity.setAnimation(animation);
            WRNetwork.INSTANCE.send(
                    PacketDistributor.ALL.noArg(),
                    new AnimationPacket(entity.getId(), ArrayUtils.indexOf(entity.getAnimations(), animation)));
        }
    }
}
