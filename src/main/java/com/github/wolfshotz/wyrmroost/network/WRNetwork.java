package com.github.wolfshotz.wyrmroost.network;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.github.wolfshotz.wyrmroost.network.packets.AddPassengerPacket;
import com.github.wolfshotz.wyrmroost.network.packets.AnimationPacket;
import com.github.wolfshotz.wyrmroost.network.packets.KeybindPacket;
import com.github.wolfshotz.wyrmroost.network.packets.RenameEntityPacket;
import com.github.wolfshotz.wyrmroost.network.packets.SGGlidePacket;
import com.github.wolfshotz.wyrmroost.network.packets.StaffActionPacket;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class WRNetwork
{
    private static final String PROTOCOL = "1.0";

    public static final SimpleChannel INSTANCE = NetworkRegistry.ChannelBuilder
            .named(Wyrmroost.rl("main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();

    private WRNetwork() {}

    public static void register()
    {
        int id = 0;
        INSTANCE.registerMessage(id++, AddPassengerPacket.class,
                AddPassengerPacket::encode, AddPassengerPacket::decode, AddPassengerPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(id++, AnimationPacket.class,
                AnimationPacket::encode, AnimationPacket::decode, AnimationPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(id++, KeybindPacket.class,
                KeybindPacket::encode, KeybindPacket::decode, KeybindPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        INSTANCE.registerMessage(id++, RenameEntityPacket.class,
                RenameEntityPacket::encode, RenameEntityPacket::decode, RenameEntityPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        INSTANCE.registerMessage(id++, SGGlidePacket.class,
                SGGlidePacket::encode, SGGlidePacket::decode, SGGlidePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        INSTANCE.registerMessage(id++, StaffActionPacket.class,
                StaffActionPacket::encode, StaffActionPacket::decode, StaffActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}
