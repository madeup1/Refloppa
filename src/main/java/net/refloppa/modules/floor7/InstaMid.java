package net.refloppa.modules.floor7;

import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.refloppa.ReFloppaClient;
import net.refloppa.events.KeyboardEvent;
import net.refloppa.events.PacketReceivedEvent;
import net.refloppa.events.PacketSentEvent;
import net.refloppa.modules.Module;
import net.refloppa.settings.impl.KeybindSetting;
import org.lwjgl.input.Keyboard;

import java.util.LinkedList;

public class InstaMid extends Module
{
    public KeybindSetting freezeKey = new KeybindSetting("Freeze Key", Keyboard.KEY_O);
    public boolean state = false;
    public LinkedList<Packet> inPacks = new LinkedList<>();
    public InstaMid()
    {
        super("Insta Mid", Category.Floor7);

        this.setDescription("Instamid, but using a method that", " (is technically) safe!");

        this.addSettings(freezeKey);
    }

    @Override
    public void onDisable()
    {
        flush();
    }

    public void flush()
    {
        state = false;

        inPacks.forEach(c -> {
            c.processPacket(ReFloppaClient.mc
                    .getNetHandler());
        });

        inPacks.clear();

        ReFloppaClient.sendMessage("Flushed packets");
    }

    @SubscribeEvent
    public void onFrame(RenderGameOverlayEvent event)
    {
        if (!isToggled() || event.type != RenderGameOverlayEvent.ElementType.HOTBAR)
            return;

        if (state)
        {
            if (!freezeKey.isPressed())
            {
                flush();
            }
        }
        else
        {
            if (freezeKey.isPressed())
            {
                state = true;

                ReFloppaClient.sendMessage("Legit Blinking (DONT DO LONGER THAN 8s)");
            }
        }
    }

    @SubscribeEvent
    public void sendPacket(PacketSentEvent event)
    {
        if (!isToggled() || !state)
            return;

        event.setCanceled(true);
    }

    @SubscribeEvent
    public void receivePacket(PacketReceivedEvent event)
    {
        if (!isToggled() || !state)
            return;

        if (!(event.packet instanceof S02PacketChat))
        {
            inPacks.addLast(event.packet);
            event.setCanceled(false);
        }
    }
}
