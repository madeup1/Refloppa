package net.emahi.modules.misc;

import net.emahi.EmahiClient;
import net.emahi.events.PacketSentEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.utils.PacketUtils;
import net.emahi.utils.TypeUtils;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AntiAfk extends Module
{
    public NumberSetting waitTime = new NumberSetting("Delay", 50, 20, 100, 2);
    public AntiAfk()
    {
        super("Anti Afk", Category.Misc);

        this.addSettings(waitTime);

        this.setDescription("Stops the server from thinking", "you are afk!");
    }

    private int ticks = 0;

    @SubscribeEvent
    public void onPacket(PacketSentEvent event)
    {
        if (!this.isToggled() || nullCheck())
            return;

        TypeUtils.isType(event.packet, C03PacketPlayer.class, (c) -> {
            ticks++;

            if (ticks >= waitTime.getValue())
            {
                event.setCanceled(true);

                this.preventAfk(c);
            }
        });

        TypeUtils.isType(event.packet, C03PacketPlayer.C04PacketPlayerPosition.class, (c) -> {
            ticks = 0;
        });

        TypeUtils.isType(event.packet, C03PacketPlayer.C05PacketPlayerLook.class, (c) -> {
            ticks = 0;
        });

        TypeUtils.isType(event.packet, C03PacketPlayer.C06PacketPlayerPosLook.class, (c) -> {
            ticks = 0;
        });
    }

    private boolean toggle = false;

    public void preventAfk(C03PacketPlayer player)
    {
        EntityPlayerSP p = EmahiClient.mc.thePlayer;

        // Alternate X movement by ±1.0E-8
        double jitter = toggle ? 1.0E-8 : -1.0E-8;
        toggle = !toggle;

        double x = p.posX + jitter;
        double y = p.posY;
        double z = p.posZ;

        float yaw = p.rotationYaw;
        float pitch = p.rotationPitch;
        boolean onGround = player.isOnGround();

        PacketUtils.sendPacket(new C03PacketPlayer.C06PacketPlayerPosLook(x, y, z, yaw, pitch, onGround));
    }
}
