package net.emahi;

import net.emahi.modules.ClientSettings;
import net.emahi.modules.floor7.DiddyTerms;
import net.emahi.modules.floor7.FrickSS;
import net.emahi.modules.kuudra.DiddyCycle;
import net.emahi.modules.misc.CustomTitle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.emahi.managers.*;
import net.emahi.modules.Module;
import net.emahi.modules.general.AutoWardrobe;
import net.emahi.modules.render.Gui;
import net.emahi.utils.BlurUtils;
import net.emahi.utils.SkyblockUtils;
import net.emahi.utils.font.Fonts;
import sun.font.Script;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Mod(
        modid = EmahiClient.MODID,
        name = "Emahi Client"
)
public class EmahiClient
{
    public static final String NAME = "Emahi";
    public static final String MODID = "emahi";
    public static final String VERSION = "pub-0.1.2";
    public static Minecraft mc;

    public static ModuleManager moduleManager = new ModuleManager();
    public static ConfigManager configManager;
    public static ThemeManager themes = new ThemeManager();
    public static HudManager hudManager = new HudManager();
    public static AddonManager addonManager = new AddonManager();

    public static List<String> changelog = new ArrayList<>();

    public static boolean showBlatant = true;
    public static Gui clickGui;
    public static AutoWardrobe autoWardrobe;
    public static CustomTitle customTitle;
    public static DiddyTerms diddyTerms;
    public static DiddyCycle diddyCycle;
    public static FrickSS frickSS;

    public static GuiScreen screen = null;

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

        ScriptManager.init();
        DungeonManager.init();

        new Thread(() -> {
            try
            {
                URL url = new URL("https://raw.githubusercontent.com/madeup1/SkipGrind-REPO/main/changelog"); // corrected URL
                BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream()));
                String line;
                while ((line = reader.readLine()) != null)
                {
                    changelog.add(line);
                }
                reader.close();
            }
            catch (Exception e)
            {
                e.printStackTrace();
                changelog.add("Failed to fetch changelog :(");
                changelog.add("Please report to emzeppelin");
            }
        }).start();

        Runtime.getRuntime().addShutdownHook(new Thread(ScriptManager::save));
    }

    public static void init()
    {
        mc = Minecraft.getMinecraft();
    }

    public static void handleKey(int keyCode)
    {
        // sendMessage("Pressed key " + keyCode);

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

    public static void debug(String message)
    {
        if (ClientSettings.debug.isEnabled())
            sendMessage("DEBUG > " + message);
    }
}
