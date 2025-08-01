package net.emahi.modules.mining;

import net.emahi.events.PacketReceivedEvent;
import net.emahi.events.PacketSentEvent;
import net.emahi.events.ServerTickEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.utils.TypeUtils;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.util.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static net.emahi.EmahiClient.mc;

public class BetterMining extends Module
{
    public NumberSetting ticks = new NumberSetting("Ticks", 5, 2, 10, 1);
    public BetterMining()
    {
        super("Better Mining", Category.Mining);

        this.setDescription("Sets block to bedrock", "after ticks delay");

        this.addSetting(ticks);
    }

    private void reset()
    {
        ticksLeft = (int) ticks.getValue();
        mining = null;
    }

    private int ticksLeft = -1;
    private BlockPos mining = null;

    @SubscribeEvent
    public void serverTick(ServerTickEvent event)
    {
        if (!this.isToggled())
            return;

        if (mining == null)
            return;

        ticksLeft--;

        if (ticksLeft == 0)
        {
            mc.theWorld.setBlockState(mining, Blocks.bedrock.getDefaultState());
            reset();
        }
    }

    @SubscribeEvent
    public void packetSent(PacketSentEvent event)
    {
        if (!this.isToggled())
            return;

        TypeUtils.isType(event.packet, C07PacketPlayerDigging.class, (c) -> {
            if (mc.theWorld.getBlockState(c.getPosition()).getBlock() != Blocks.diamond_block)
                return;

            if (c.getStatus() == C07PacketPlayerDigging.Action.START_DESTROY_BLOCK)
            {
                reset();
                mining = c.getPosition();
            }
        });
    }
}
