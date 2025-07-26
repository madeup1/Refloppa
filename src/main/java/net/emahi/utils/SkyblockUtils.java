package net.emahi.utils;

import net.emahi.events.PacketChatEvent;
import net.emahi.events.ServerTickEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.emahi.EmahiClient;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.events.WorldChangeEvent;

import java.util.Optional;

public class SkyblockUtils
{
    private static String location = "";
    private static boolean inDungeon = false;
    private static boolean inMaster = false;
    private static int currentFloor = -1;
    private static boolean inSkyblock = false;
    private static boolean inBoss = false;

    public static int serverTicks = 0;
    public static int clientTicks = 0;

    @SubscribeEvent
    public void onServerTick(PacketReceivedEvent event)
    {
        if (event.packet instanceof S32PacketConfirmTransaction)
        {
            MinecraftForge.EVENT_BUS.post(new ServerTickEvent());
            serverTicks++;
        }

        TypeUtils.isType(event.packet, S02PacketChat.class, (c) -> {
            MinecraftForge.EVENT_BUS.post(new PacketChatEvent(c));
        });
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event)
    {
        clientTicks++;

        if (EmahiClient.screen != null)
        {
            EmahiClient.mc.displayGuiScreen(EmahiClient.screen);
            EmahiClient.screen = null;
        }

        if (EmahiClient.mc.thePlayer == null || EmahiClient.mc.theWorld == null)
            return;

        ScoreboardUtils.getLines()
                .stream()
                .filter(c -> c.startsWith(" ⏣ "))
                .findFirst().ifPresent(SkyblockUtils::parseLocation);


    }

    @SubscribeEvent
    public void onPacket(PacketReceivedEvent event)
    {
        if (event.packet instanceof S02PacketChat)
        {
            S02PacketChat packet = (S02PacketChat) event.packet;
            String message = packet.getChatComponent().getUnformattedText();
            if (!inBoss && message.startsWith("[BOSS]") && message.contains(":")) {
                String bossName = message.substring(message.indexOf("[BOSS] "), message.indexOf(":")).trim();
                inBoss = SkyblockUtils.checkBossRoom(bossName);
            }
        }
        else if (event.packet instanceof S2DPacketOpenWindow)
        {
            S2DPacketOpenWindow window = (S2DPacketOpenWindow) event.packet;
            windowId = window.getWindowId();
        }
        else if (event.packet instanceof S01PacketJoinGame)
        {
            serverTicks = 0;
            clientTicks = 0;
        }
    }


    private static boolean checkBossRoom(String bossName) {
        if (!inDungeon) {
            return false;
        }

        return bossName.endsWith(dungeonBoss[currentFloor - 1]);
    }

    @SubscribeEvent
    public void onWorldChange(WorldEvent.Load event)
    {
        location = "";
        inDungeon = false;
        inMaster = false;
        currentFloor = -1;
        inSkyblock = false;
        inBoss = false;
    }

    public static void parseLocation(String line)
    {
        location = line;

        if (location != null && !inDungeon && line.startsWith("The Catacombs"))
        {
            inDungeon = true;
            switch (location.charAt(15)) {
                case 'M': {
                    inMaster = true;
                    break;
                }
                case 'E':
                case 'F': {
                    inMaster = false;
                    break;
                }
                default: {
                    inMaster = false;
                }
            }
            currentFloor = Character.getNumericValue(location.charAt(16));
        }

        // System.out.println("Data:\n  " + location);
    }

    public static boolean inDungeon()
    {
        return inDungeon;
    }

    public static int getCurrentFloor()
    {
        return currentFloor;
    }

    public static boolean inMasterMode()
    {
        return inMaster;
    }

    public static String getLocationRaw()
    {
        return location;
    }

    public static boolean isInSkyblock()
    {
        return inSkyblock;
    }

    public static boolean isInBoss()
    {
        return inBoss;
    }


    private static final String[] dungeonBoss = new String[]{"Bonzo", "Scarf", "The Professor", "Thorn", "Livid", "Sadan", "Maxor"};

    private static int windowId = 0;

    public static int getNextWindowId()
    {
        return windowId + 1;
    }

    public static String getSkyblockId(ItemStack stack)
    {
        if (stack == null || !stack.hasTagCompound())
            return null;

        Optional<String> sbId = Optional.of(stack)
                .map(ItemStack::getTagCompound)
                .filter(c -> c.hasKey("tag"))
                .map(obj -> obj.getCompoundTag("tag"))
                .filter(tag -> tag instanceof NBTTagCompound && tag.hasKey("ExtraAttributes"))
                .map(tag -> tag.getCompoundTag("ExtraAttributes"))
                .filter(extra -> extra instanceof NBTTagCompound && extra.hasKey("id"))
                .map(extra -> extra.getString("id"))
                .filter(id -> id instanceof String);

        return sbId.orElse(null);
    }

    @SubscribeEvent
    public void worldChange(WorldChangeEvent event)
    {
        windowId = 0;
    }
}
