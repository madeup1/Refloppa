package net.emahi.utils;

import net.minecraft.util.BlockPos;

public class BlockUtils
{
    public static String readable(BlockPos pos)
    {
        return "x: " + pos.getX() + ", y: " + pos.getY() + ", " + pos.getZ();
    }
}
