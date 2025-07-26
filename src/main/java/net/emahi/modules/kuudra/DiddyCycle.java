package net.emahi.modules.kuudra;

import net.emahi.EmahiClient;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.utils.*;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class DiddyCycle extends Module
{

    // 100 for 1 fireball, 55 for full party
    public BlockPos[] piles = new BlockPos[]
            {
                new BlockPos(-108, 78, -114), new BlockPos(-112, 78, -106), new BlockPos(-107, 78, -98),
                    new BlockPos(-97, 78, -98), new BlockPos(-93, 78, -107), new BlockPos(-98, 78, -115)
            };

    public NumberSetting ticks = new NumberSetting("Ticks", 4, 2, 10, 1);
    public NumberSetting cycles = new NumberSetting("Cycles", 100, 50, 100, 5);


    public DiddyCycle()
    {
        super("Diddy Cycle", Category.Kuudra);

        this.setDescription("Fireball but diddy");

        this.addSettings("General", ticks, cycles);

        EmahiClient.diddyCycle = this;
    }

    public int delay = 0;
    public int index = 0;
    public int remaining = -1;
    public DiddyCycleStatus status = DiddyCycleStatus.NONE;

    @Override
    public void onDisable()
    {
        status = DiddyCycleStatus.NONE;
        remaining = -1;
        index = 0;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event)
    {
        if (!this.isToggled() || nullCheck())
            return;

        if (event.phase != TickEvent.Phase.END)
            return;

        // EmahiClient.debug("Status: " + status);

        if (status == DiddyCycleStatus.CYCLING)
        {
            // cycle();
        }
    }

    private Runnable nextTick = null;
    private Vec3 predicted = null;

    public void cycle()
    {
        if (remaining == -1)
        {
            remaining = (int) cycles.getValue();
            delay = 0;
            index = 0;

            PlayerUtils.setSneaking(true);

            EmahiClient.debug("Starting Diddy Cycle");

            return;
        }

        if (delay > 0)
        {
            delay--;

            if (nextTick != null)
                nextTick.run();

            nextTick = null;

            return;
        }

        BlockPos pPos = PlayerUtils.getPlayerPosition();
        BlockPos current = piles[index % 6];

        EmahiClient.debug("player: (" + BlockUtils.readable(pPos.add(0, -1, 0)) + ")");
        EmahiClient.debug("current: (" + BlockUtils.readable(current) + ")");

        if (!pPos.add(0, -1, 0).equals(current))
            return;

        BlockPos next = piles[(index + 1) % 6];
        BlockPos next2 = piles[(index + 2) % 6];

        Rotation rot = RotationUtils.getRotationToBlock(new Vec3(next.getX() + 0.5, next.getY() + 1, next.getZ() + 0.5));
        PacketUtils.sendPacket(new C03PacketPlayer.C05PacketPlayerLook(rot.yaw, rot.pitch, EmahiClient.mc.thePlayer.onGround));
        PlayerUtils.setRotation(rot);

        nextTick = () -> {
            PacketUtils.sendPacket(new C08PacketPlayerBlockPlacement(EmahiClient.mc.thePlayer.getHeldItem()));
            PacketUtils.sendPacket(new C03PacketPlayer.C05PacketPlayerLook(rot.yaw, rot.pitch, EmahiClient.mc.thePlayer.onGround));
        };

        // zpew thing

        index++;
        remaining--;

        EmahiClient.sendMessage("Cycles Remaining: " + remaining);

        if (remaining == 0)
        {
            stop();

            return;
        }

        delay = (int) ticks.getValue();
    }

    @SubscribeEvent
    public void packet(PacketReceivedEvent event)
    {
        if (!this.isToggled() || nullCheck() || status != DiddyCycleStatus.CYCLING)
            return;

        TypeUtils.isType(event.packet, S08PacketPlayerPosLook.class, (c) -> {
            if (predicted == null)
                return;

            if (c.getX() == predicted.xCoord && c.getY() == predicted.yCoord && c.getZ() == predicted.zCoord)
            {
                event.setCanceled(true);
            }
        });
    }

    public void stop()
    {
        this.onDisable();
    }

    public enum DiddyCycleStatus
    {
        NONE,
        READY,
        CYCLING;
    }
}
