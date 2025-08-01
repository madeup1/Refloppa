package net.emahi.utils;

import funnymap.core.RoomData;
import funnymap.features.dungeon.ScanUtils;
import funnymap.utils.Location;
import kotlin.Pair;

import java.util.Optional;

import static net.emahi.EmahiClient.mc;

public class DungeonUtils
{
    public static boolean inDungeon()
    {
        return Location.INSTANCE.getInDungeons();
    }

    public static Optional<RoomData> getCurrentRoom()
    {
        Pair<Integer, Integer> pos = ScanUtils.INSTANCE.getRoomCentre((int) mc.thePlayer.posX, (int) mc.thePlayer.posZ);
        RoomData data = ScanUtils.INSTANCE.getRoomData(pos.getFirst(), pos.getSecond());

        return Optional.ofNullable(data);
    }
}
