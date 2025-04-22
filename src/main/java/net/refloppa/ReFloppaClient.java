package net.refloppa;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.refloppa.managers.*;
import net.refloppa.modules.Module;
import net.refloppa.modules.dungeons.BetterMap;
import net.refloppa.modules.general.AutoWardrobe;
import net.refloppa.modules.misc.BetterPing;
import net.refloppa.modules.misc.GamePatches;
import net.refloppa.modules.misc.NoCarpet;
import net.refloppa.modules.render.Gui;
import net.refloppa.utils.BlurUtils;
import net.refloppa.utils.SkyblockUtils;
import net.refloppa.utils.font.Fonts;

import java.util.ArrayList;
import java.util.List;

@Mod(
        modid = ReFloppaClient.MODID,
        name = "Re:Floppa Client"
)
public class ReFloppaClient
{
    public static final String MODID = "refloppa";
    public static final String VERSION = "pre-0.1";
    public static Minecraft mc;

    public static ModuleManager moduleManager = new ModuleManager();
    public static ConfigManager configManager;
    public static ThemeManager themes = new ThemeManager();
    public static HudManager hudManager = new HudManager();
    public static AddonManager addonManager = new AddonManager();

    public static List<String> changelog = new ArrayList<>();

    public static boolean showBlatant = true;
    public static Gui clickGui;
    public static BetterMap betterMap;
    public static NoCarpet noCarpet;
    public static AutoWardrobe autoWardrobe;
    public static BetterPing betterPing;
    public static GamePatches gamePatches;

    @Mod.EventHandler
    public void fmlPreInit(FMLPreInitializationEvent event)
    {
        mc = Minecraft.getMinecraft();

        Fonts.init();
        moduleManager.init();
        CommandManager.init();
        addonManager.init();

        configManager = new ConfigManager();
        configManager.loadConfig();

        MinecraftForge.EVENT_BUS.register(new BlurUtils());
        MinecraftForge.EVENT_BUS.register(hudManager);
        MinecraftForge.EVENT_BUS.register(new SkyblockUtils());
    }

    public static void init()
    {
        mc = Minecraft.getMinecraft();
    }

    public static void handleKey(int keyCode)
    {
        for (Module module : moduleManager.getModules())
        {
            if (module.getKeycode() == keyCode)
            {
                module.toggle();
                // sendMessage(module.getName() + ": " + (module.isToggled() ? "Enabled" : "Disabled"));
            }
        }
    }

    public static void sendMessage(String message)
    {
        if (mc.thePlayer == null || mc.theWorld == null)
            return;

        mc.thePlayer.addChatMessage(new ChatComponentText(message));
    }
}
