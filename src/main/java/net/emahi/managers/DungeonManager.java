package net.emahi.managers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.emahi.dungeons.DungeonRoomData;
import net.emahi.dungeons.RoomType;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DungeonManager
{
    private static Set<DungeonRoomData> roomData = new HashSet<>();
    private static boolean init = false;



    public static void init()
    {
        if (init)
            return;

        init = true;

        InputStream input = DungeonManager.class.getResourceAsStream("/rooms.json");
        if (input == null) {
            throw new IllegalStateException("rooms.json not found in resources");
        }
        JsonElement element = new JsonParser().parse(new InputStreamReader(input));

        if (element == null || !element.isJsonArray())
            throw new IllegalStateException("element is not jsonarray!");

        JsonArray array = element.getAsJsonArray();

        array.forEach(room -> {
            if (!room.isJsonObject())
            {
                System.out.println("Wth its not a object??");

                return;
            }

            JsonObject obj = room.getAsJsonObject();

            loadRoom(obj);
        });
    }

    public static void loadRoom(JsonObject obj)
    {
        DungeonRoomData data = new DungeonRoomData();

        data.name = obj.get("name").getAsString();
        data.type = RoomType.valueOf(obj.get("type").getAsString());

        JsonArray arr = obj.get("cores").getAsJsonArray();
        int[] cores = new int[arr.size()];

        for (int i = 0; i < arr.size(); i++)
            cores[i] = arr.get(i).getAsInt();

        data.cores = cores;
        data.crypts = 0;
        if (obj.has("crypts"))
            data.crypts = obj.get("crypts").getAsInt();

        data.secrets = 0;
        if (obj.has("secrets"))
            data.secrets = obj.get("secrets").getAsInt();

        if (obj.has("trappedChests"))
            data.trappedChests = obj.get("trappedChests").getAsInt();

        roomData.add(data);
    }
}
