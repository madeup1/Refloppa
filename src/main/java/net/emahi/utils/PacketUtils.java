package net.emahi.utils;

import net.minecraft.network.Packet;
import net.emahi.EmahiClient;

public class PacketUtils
{
    public static void sendPacket(Packet<?> packet)
    {
        EmahiClient.mc.getNetHandler().getNetworkManager().sendPacket(packet);
    }
}
