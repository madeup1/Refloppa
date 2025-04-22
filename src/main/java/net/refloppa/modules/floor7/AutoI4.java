package net.refloppa.modules.floor7;

import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.refloppa.ReFloppaClient;
import net.refloppa.modules.Module;
import net.refloppa.settings.impl.BooleanSetting;
import net.refloppa.settings.impl.ModeSetting;
import net.refloppa.settings.impl.NumberSetting;
import net.refloppa.utils.*;
import net.refloppa.utils.automation.TickScheduler;
import net.refloppa.utils.render.RenderUtils;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AutoI4 extends Module
{
    public NumberSetting rotateSpeed = new NumberSetting("Rotate Speed", 2, 0.1, 5, 0.1);
    public NumberSetting yAdjust = new NumberSetting("Y Adjust", 0.5, -1.5, 1.5, 0.1);
    public BooleanSetting terminator = new BooleanSetting("Terminator", true);
    public BooleanSetting drawSpot = new BooleanSetting("Draw Spot", true);
    public BooleanSetting useAnywhere = new BooleanSetting("Anywhere", false);

    private final List<BlockPos> emeraldBlocks = new ArrayList<>(9);

    public AutoI4()
    {
        super("Auto I4", Category.Floor7);

        for (int x = 64; x <= 68; x += 2) {
            for (int y = 126; y <= 130; y += 2) {
                this.emeraldBlocks.add(new BlockPos(x, y, 50));
            }
        }

        this.setDescription("Automatically does 4th device", "in P3 within floor 7");

        this.addSettings(rotateSpeed, yAdjust, terminator, drawSpot, useAnywhere);
    }

    @Override
    public void onDisable()
    {
        smoothR = null;
        ini4 = false;
        BindingUtils.setRightClick(false);
    }

    @Override
    public void onEnable()
    {
        smoothR = null;
        ini4 = false;
    }

    private static boolean ini4 = false;
    private static SmoothRotation smoothR = null;
    private static TickScheduler scheduler = null;
    private static final BlockPos i4pos = new BlockPos(63, 127, 35);

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event)
    {
        if (!this.isToggled() || ReFloppaClient.mc.thePlayer == null || ReFloppaClient.mc.theWorld == null)
            return;

        if (scheduler == null)
            return;


    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent event)
    {
        if (!this.isToggled())
            return;

        if (drawSpot.isEnabled())
        {
            RenderUtils.drawFilledEspBox(i4pos, ReFloppaClient.themes.getActiveTheme().getPrimaryColor());
        }

        if (this.checkInI4())
        {
            if (!ini4)
            {
                ReFloppaClient.sendMessage("Starting i4");

                BindingUtils.setRightClick(true);

                ini4 = true;
                smoothR = null;
            }

            BlockPos pos = emeraldBlocks
                    .stream()
                    .filter(c -> ReFloppaClient.mc.theWorld.getBlockState(c).getBlock() == Blocks.emerald_block)
                    .findFirst()
                    .orElse(emeraldBlocks.get(4));

            if (terminator.isEnabled())
            {
                // pos = pos.getX() > 66 ? pos.add(-1, 0, 0) : pos.add(1, 0, 0);
                pos = pos.getX() == 66 ? pos : pos.add((pos.getX() > 66 ? -1 : 1), 0, 0);
            }

            if (smoothR == null)
            {
                Rotation start = PlayerUtils.getCurrentRotation();
                Rotation end = RotationUtils.getRotationToBlock(new Vec3(pos).addVector(0.5, 1 + yAdjust.getValue(), 0.5));

                if (!end.equals(PlayerUtils.getCurrentRotation()))
                    smoothR = new SmoothRotation(start, end, (float) rotateSpeed.getValue() / 8);
            }

            if (smoothR != null)
            {
                Rotation rotation = smoothR.interpolate();
                PlayerUtils.setRotation(rotation);

                if (smoothR.isDone())
                    smoothR = null;
            }

            int lastSlot = ReFloppaClient.mc.thePlayer.inventory.currentItem;
            scheduler = new TickScheduler()
                    .addWait(3)
                    .addTask(() -> {
                        ReFloppaClient.mc.thePlayer.inventory.currentItem = 3;
                    })
                    .addWait(2)
                    .addTask(PlayerUtils::rightClick)
                    .addWait(2)
                    .addTask(() -> {
                        ReFloppaClient.mc.thePlayer.inventory.currentItem = lastSlot;
                    });


            if (this.checkDone())
            {
                ini4 = false;
                smoothR = null;

                BindingUtils.setRightClick(false);

                ReFloppaClient.sendMessage("I4 complete!");
            }
        }
        else
        {
            this.onDisable();
        }
    }

    private boolean checkInI4()
    {
        BlockPos playerPos = PlayerUtils.getPlayerPosition();
        return playerPos.equals(i4pos) || useAnywhere.isEnabled();
    }

    private boolean checkDone()
    {
        EntityArmorStand stand = (EntityArmorStand) ReFloppaClient.mc.theWorld.loadedEntityList
                .stream()
                .filter(c -> c instanceof EntityArmorStand && c.getName().equals("§aDevice"))
                .findFirst()
                .orElse(null);

        return stand != null && !(stand.getDistanceSqToEntity(ReFloppaClient.mc.thePlayer) > 25.00);
    }
}
