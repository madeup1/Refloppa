package net.emahi.modules.misc;

import net.emahi.EmahiClient;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.events.PacketSentEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.reflections.Reflections;

import java.util.Arrays;
import java.util.HashMap;

public class PacketReader extends Module
{
    public HashMap<Class<?>, BooleanSetting> readerMap = new HashMap<>();
    public PacketReader()
    {
        super("Packet Reader", Category.Misc);

        add(S32PacketConfirmTransaction.class);
        add(C0FPacketConfirmTransaction.class);

        readerMap.forEach((k, v) -> {
            this.addSetting(v);
        });
    }

    private void add(Class<?> clz)
    {
        readerMap.put(clz, new BooleanSetting(clz.getSimpleName(), false));
    }

    @SubscribeEvent
    public void onPacketIn(PacketReceivedEvent event)
    {
        log(true, event.packet);
    }

    @SubscribeEvent
    public void onPacketOut(PacketSentEvent event)
    {
        log(false, event.packet);
    }

    public void log(boolean in, Packet<?> packet)
    {
        if (!readerMap.containsKey(packet.getClass()) || !readerMap.get(packet.getClass()).isEnabled() || !isToggled())
            return;
        EmahiClient.sendMessage("Packet: " + packet.getClass().getSimpleName() + " " + (in ? "(S->C)" : "(C->S)"));
        EmahiClient.sendMessage("Fields:");

        Arrays.stream(packet.getClass()
                .getDeclaredFields())
                .forEach(c -> {
                    c.setAccessible(true);
                    try
                    {
                        EmahiClient.sendMessage(c.getName() + ": " + c.get(packet));
                    } catch (IllegalAccessException e)
                    {
                        EmahiClient.sendMessage(c.getName() + ": (FAILED)");
                    }
                });
    }
}
