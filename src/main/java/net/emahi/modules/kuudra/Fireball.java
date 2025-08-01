package net.emahi.modules.kuudra;

import net.emahi.EmahiClient;
import net.emahi.events.PacketChatEvent;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.utils.*;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import static net.emahi.EmahiClient.mc;

public class Fireball extends Module
{

    // 100 for 1 fireball, 55 for full party
    public BlockPos[] piles = new BlockPos[]
            {
                new BlockPos(-108, 78, -114), new BlockPos(-112, 78, -106), new BlockPos(-107, 78, -98),
                    new BlockPos(-97, 78, -98), new BlockPos(-93, 78, -107), new BlockPos(-98, 78, -115)
            };

    public NumberSetting ticks = new NumberSetting("Ticks", 4, 2, 10, 1);
    public NumberSetting cycles = new NumberSetting("Cycles", 100, 50, 100, 5);


    public Fireball()
    {
        super("Fireball", Category.Kuudra);

        this.setDescription("Your favorite pitbull song", "in skyblock");

        this.addSettings("General", ticks, cycles);
        this.setDevOnly(true);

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
    public void world(WorldEvent.Load event)
    {
        this.onDisable();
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
            cycle();
        }
    }

    private static final String ELLE_MESSAGE = "[NPC] Elle: It's time to build the Ballista again! Cover me!";
    @SubscribeEvent
    public void packetChat(PacketChatEvent event)
    {
        if (!this.isToggled())
            return;

        if (event.chat.getChatComponent().getUnformattedText().equals(ELLE_MESSAGE))
        {
            status = DiddyCycleStatus.CYCLING;


        }
    }

    private Runnable nextTick = null;
    private Vec3 predicted = null;

    public void start()
    {

    }

    public void cycle()
    {
        if (remaining == -1)
        {
            remaining = (int) cycles.getValue();
            delay = 0;
            index = 0;

            PlayerUtils.setSneaking(true);

            EmahiClient.debug("Starting Fireball");

            return;
        }

        if (delay > 0)
        {
            delay--;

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

        MovingObjectPosition mop = mc.thePlayer.rayTrace(61, 0);
        if (mop.getBlockPos() == null || !mop.getBlockPos().equals(next))
        {
            EmahiClient.debug("mop: no block");
            return;
        }

        Rotation rot = RotationUtils.getRotationToBlock(new Vec3(next2.getX() + 0.5, next2.getY() + 1, next2.getZ() + 0.5));

        PacketUtils.sendPacket(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
        PlayerUtils.setRotation(rot);
        PacketUtils.sendPacket(new C03PacketPlayer.C05PacketPlayerLook(rot.yaw, rot.pitch, mc.thePlayer.onGround));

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
