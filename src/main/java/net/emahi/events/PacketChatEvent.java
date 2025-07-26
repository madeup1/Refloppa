package net.emahi.events;

import net.minecraft.network.play.server.S02PacketChat;
import net.minecraftforge.fml.common.eventhandler.Event;

public class PacketChatEvent extends Event
{
    public S02PacketChat chat;

    public PacketChatEvent(S02PacketChat chat)
    {
        this.chat = chat;
    }
}
