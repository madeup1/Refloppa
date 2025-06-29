package net.refloppa.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.refloppa.ReFloppaClient;

import java.lang.reflect.Method;

public class PlayerUtils
{
    public static void setRotation(Rotation rotation)
    {
        ReFloppaClient.mc.thePlayer.rotationYaw = rotation.yaw;
        ReFloppaClient.mc.thePlayer.rotationPitch = rotation.pitch;
    }

    public static Rotation getCurrentRotation()
    {
        return new Rotation(ReFloppaClient.mc.thePlayer.rotationYaw, ReFloppaClient.mc.thePlayer.rotationPitch);
    }

    public static void addRotation(Rotation rotation)
    {
        ReFloppaClient.mc.thePlayer.rotationYaw += rotation.yaw;
        ReFloppaClient.mc.thePlayer.rotationPitch += rotation.pitch;
    }

    public static BlockPos getPlayerPosition()
    {
        Entity entity = ReFloppaClient.mc.getRenderViewEntity();

        if (entity == null)
            return new BlockPos(0, 0, 0);

        return new BlockPos(entity.posX, entity.posY, entity.posZ);
    }

    public static void leftClick()
    {
        ReFloppaClient.mc.thePlayer.swingItem();

        if (ReFloppaClient.mc.objectMouseOver == null)
        {
            return;
        }

        switch (ReFloppaClient.mc.objectMouseOver.typeOfHit)
        {
            case ENTITY:
                ReFloppaClient.mc.playerController.attackEntity(ReFloppaClient.mc.thePlayer, ReFloppaClient.mc.objectMouseOver.entityHit);
                break;
        }
    }

    private static Method rightClickMethod = null;
    public static void rightClick()
    {
        if (rightClickMethod == null)
        {
            try
            {
                rightClickMethod = Minecraft.class.getDeclaredMethod("func_147121_ag");

                rightClickMethod.setAccessible(true);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }

        try
        {
            rightClickMethod.invoke(ReFloppaClient.mc);
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }
}
