package net.refloppa.modules.misc;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.*;
import net.refloppa.modules.Module;

public class PacketReader extends Module
{
    /*private Class<? extends Packet<?>>[] packetClassesOut = new Class[]
            {
                    C00PacketKeepAlive.class,
                    C01PacketChatMessage.class,
                    C02PacketUseEntity.class,
                    C03PacketPlayer.class,
                    C03PacketPlayer.C04PacketPlayerPosition.class,
                    C03PacketPlayer.C05PacketPlayerLook.class,
                    C03PacketPlayer.C06PacketPlayerPosLook.class,
                    C07PacketPlayerDigging.class,
                    C08PacketPlayerBlockPlacement.class,
                    C09PacketHeldItemChange.class,
                    C0APacketAnimation.class,
                    C0BPacketEntityAction.class,
                    C0CPacketInput.class,
                    C0DPacketCloseWindow.class,
                    C0E
                    C10PacketCreativeInventoryAction.class,

            }*/
    public PacketReader()
    {
        super("Packet Reader", Category.Misc);

        // packet classes i want to see
    }
}
