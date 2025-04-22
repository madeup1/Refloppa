package net.refloppa.utils;

import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.refloppa.ReFloppaClient;

public class RotationUtils
{
    public static float wrapAngleTo180(double angle) {
        return (float) (angle - Math.floor(angle / 360.0f + 0.5) * 360.0);
    }

    public static Rotation getRotationToBlock(Vec3 pos)
    {
        final double x = pos.xCoord - ReFloppaClient.mc.thePlayer.posX;
        final double y = pos.yCoord - (ReFloppaClient.mc.thePlayer.posY + ReFloppaClient.mc.thePlayer.getEyeHeight());
        final double z = pos.zCoord - ReFloppaClient.mc.thePlayer.posZ;
        final double dist = MathHelper.sqrt_double(x * x + z * z);
        float yaw = wrapAngleTo180((float)(Math.atan2(z, x) * 180.0 / 3.141592653589793) - 90.0f);
        float pitch = wrapAngleTo180((float)(-(Math.atan2(y, dist) * 180.0 / 3.141592653589793)));

        /*final double diffX = vec.xCoord - PlayerUtils.playerPosVec().xCoord;
        final double diffY = vec.yCoord - PlayerUtils.playerPosVec().yCoord - PlayerUtils.playerEyeHeight();
        final double diffZ = vec.zCoord - PlayerUtils.playerPosVec().zCoord;
        final double dist = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float pitch = (float)(-Math.atan2(dist, diffY));
        float yaw = (float)Math.atan2(diffZ, diffX);
        pitch = (float)AngleUtils.wrapAngleTo180((pitch * 180.0f / 3.141592653589793 + 90.0) * -1.0);
        yaw = (float)AngleUtils.wrapAngleTo180(yaw * 180.0f / 3.141592653589793 - 90.0);
        return Pair.of(yaw, pitch);*/

        return new Rotation(yaw, pitch);
    }
}
