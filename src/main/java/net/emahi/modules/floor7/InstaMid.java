package net.emahi.modules.floor7;

import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.emahi.EmahiClient;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.events.PacketSentEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.KeybindSetting;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

import java.util.LinkedList;

public class InstaMid extends Module
{
    public KeybindSetting freezeKey = new KeybindSetting("Freeze Key", Keyboard.KEY_O);
    public boolean state = false;
    public LinkedList<Packet> inPacks = new LinkedList<>();
    public Vec3 position = null;
    public float yaw = 0.0f;
    public float pitch = 0.0f;
    public double[] velocity = new double[3];
    public InstaMid()
    {
        super("Insta Mid", Category.Floor7);

        this.setDescription("Instamid, but using a method that", "(is technically) safe!");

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
            try
            {
                c.processPacket(EmahiClient.mc
                        .getNetHandler());
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        });

        inPacks.clear();

        EmahiClient.sendMessage("Flushed packets");
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event)
    {
        if (!isToggled())
            return;

        if (EmahiClient.mc.thePlayer == null || EmahiClient.mc.theWorld == null || EmahiClient.mc.currentScreen != null)
        {
            if (state)
                state = false;
        }
    }

    @SubscribeEvent
    public void onFrame(RenderGameOverlayEvent event)
    {
        if (!isToggled() || event.type != RenderGameOverlayEvent.ElementType.HOTBAR || EmahiClient.mc.currentScreen != null)
            return;

        if (state)
        {
            EmahiClient.mc.thePlayer.setPosition(position.xCoord, position.yCoord, position.zCoord);
            EmahiClient.mc.thePlayer.rotationYaw = yaw;
            EmahiClient.mc.thePlayer.rotationPitch = pitch;
            EmahiClient.mc.thePlayer.motionX = velocity[0];
            EmahiClient.mc.thePlayer.motionY = velocity[1];
            EmahiClient.mc.thePlayer.motionZ = velocity[2];


            if (!freezeKey.isPressed())
                flush();
        }
        else
        {
            if (freezeKey.isPressed())
            {
                state = true;
                position = EmahiClient.mc.thePlayer.getPositionVector();
                yaw = EmahiClient.mc.thePlayer.rotationYaw;
                pitch = EmahiClient.mc.thePlayer.rotationPitch;
                velocity[0] = EmahiClient.mc.thePlayer.motionX;
                velocity[1] = EmahiClient.mc.thePlayer.motionY;
                velocity[2] = EmahiClient.mc.thePlayer.motionZ;

                EmahiClient.sendMessage("Legit Blinking (DONT DO LONGER THAN 8s)");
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
        }
    }
}
