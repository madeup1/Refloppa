package net.emahi.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.emahi.EmahiClient;
import net.minecraft.util.Vec3;

import java.lang.reflect.Method;

public class PlayerUtils
{
    public static void setSneaking(boolean value)
    {
        KeyBinding.setKeyBindState(EmahiClient.mc.gameSettings.keyBindSneak.getKeyCode(), value);
    }

    public static void setRotation(Rotation rotation)
    {
        EmahiClient.mc.thePlayer.rotationYaw = rotation.yaw;
        EmahiClient.mc.thePlayer.rotationPitch = rotation.pitch;
    }

    public static Rotation getCurrentRotation()
    {
        return new Rotation(EmahiClient.mc.thePlayer.rotationYaw, EmahiClient.mc.thePlayer.rotationPitch);
    }

    public static void addRotation(Rotation rotation)
    {
        EmahiClient.mc.thePlayer.rotationYaw += rotation.yaw;
        EmahiClient.mc.thePlayer.rotationPitch += rotation.pitch;
    }

    public static BlockPos getPlayerPosition()
    {
        Entity entity = EmahiClient.mc.getRenderViewEntity();

        if (entity == null)
            return new BlockPos(0, 0, 0);

        return new BlockPos(entity.posX, entity.posY, entity.posZ);
    }

    public static BlockPos getPlayerBlockPos()
    {
        return EmahiClient.mc.thePlayer.getPosition();
    }

    public static void leftClick()
    {
        EmahiClient.mc.thePlayer.swingItem();

        if (EmahiClient.mc.objectMouseOver == null)
        {
            return;
        }

        switch (EmahiClient.mc.objectMouseOver.typeOfHit)
        {
            case ENTITY:
                EmahiClient.mc.playerController.attackEntity(EmahiClient.mc.thePlayer, EmahiClient.mc.objectMouseOver.entityHit);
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
            rightClickMethod.invoke(EmahiClient.mc);
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public static void setPosition(Vec3 vec)
    {
        EmahiClient.mc.thePlayer.setPosition(vec.xCoord, vec.yCoord, vec.zCoord);
    }
}
