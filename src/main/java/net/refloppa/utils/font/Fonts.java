package net.refloppa.utils.font;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.refloppa.ReFloppaClient;

import java.awt.*;
import java.io.*;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;

public class Fonts
{
    public static FontRenderer tenacity, tenacityBold, icon, newIcons, tenacityBold30;

    public static FontRenderer getPrimary()
    {
        return tenacity;
    }

    public static FontRenderer getSecondary()
    {
        return tenacityBold;
    }

    public static FontRenderer getIcon()
    {
        return icon;
    }

    private static Font getFont(String location, int size)
    {
        Font font;

        try
        {
            InputStream stream = downloadFont(location);

            font = Font.createFont(0, stream);
            font = font.deriveFont(0, (float) size);

            if (font == null)
            {
                throw new RuntimeException("Font is null!");
            }

            return font;
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private static final String ASSET_URL = "https://github.com/madeup1/SkipGrind-REPO/raw/refs/heads/main/";
    private static InputStream downloadFont(String location) throws IOException
    {
        return Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation("refloppa", "fonts/" + location)).getInputStream();
    }

    public static void init()
    {
        new File(ReFloppaClient.mc.mcDataDir + "/config/ReFloppaClient/assets/").mkdirs();

        tenacity = new FontRenderer(getFont("rubik-medium.ttf", 19), true, false);
        tenacityBold = new FontRenderer(getFont("tenacity-bold.ttf", 19), true, false);
        icon = new FontRenderer(getFont("icon.ttf", 20), true, false);
        newIcons = new FontRenderer(getFont("new_icons.ttf", 24), true, false);
        tenacityBold30 = new FontRenderer(getFont("tenacity-bold.ttf", 30), true, false);
    }
}
