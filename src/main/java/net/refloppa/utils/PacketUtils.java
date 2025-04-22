package net.refloppa.utils;

import net.minecraft.network.Packet;
import net.refloppa.ReFloppaClient;

public class PacketUtils
{
    public static void sendPacket(Packet<?> packet)
    {
        ReFloppaClient.mc.getNetHandler().getNetworkManager().sendPacket(packet);
    }
}
