package net.emahi.ui.components;

import net.emahi.EmahiClient;
import net.emahi.settings.impl.StringSetting;
import net.emahi.themes.ITheme;
import net.emahi.ui.EmahiGui;
import net.emahi.ui.windows.ModuleWindow;
import net.emahi.utils.font.Fonts;
import net.emahi.utils.render.RenderUtils;

import java.awt.*;

public class CompStringSetting extends Comp {
    public static boolean in = false;
    public StringSetting stringSetting;
    public CompStringSetting(double x, double y, StringSetting stringSetting)
    {
        this.x = x;
        this.y = y;
        this.stringSetting = stringSetting;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, double scrollY)
    {
        ITheme theme = EmahiClient.themes.getActiveTheme();
        if (ModuleWindow.selectedString != null)
        {
            RenderUtils.drawBorderedRoundedRect((float) (EmahiGui.getX() + x), (float) (EmahiGui.getY() + y), (float) (EmahiGui.getWidth() - x - 5), 15, 5, 1, theme.getPrimaryColor().getRGB(), Color.white.getRGB());

            Fonts.getPrimary().drawString(stringSetting.name, EmahiGui.getX() + x + 5, EmahiGui.getY() + y + 3, Color.WHITE.getRGB());
            int width = (int) Fonts.getPrimary().getStringWidth(stringSetting.getValue());

            Fonts.getPrimary().drawString(stringSetting.getValue(), EmahiGui.getX() + EmahiGui.getWidth() - 10 - width, EmahiGui.getY() + y + 3, Color.WHITE.getRGB());
        }
        else
        {
            RenderUtils.drawBorderedRoundedRect((float) (EmahiGui.getX() + x), (float) (EmahiGui.getY() + y), (float) (EmahiGui.getWidth() - x - 5), 15, 5, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

            Fonts.getPrimary().drawString(stringSetting.name, EmahiGui.getX() + x + 5, EmahiGui.getY() + y + 3, Color.WHITE.getRGB());
            int width = (int) Fonts.getPrimary().getStringWidth(stringSetting.getValue());

            Fonts.getPrimary().drawString(stringSetting.getValue(), EmahiGui.getX() + EmahiGui.getWidth() - 10 - width, EmahiGui.getY() + y + 3, Color.WHITE.getRGB());
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
        if (isHovered(mouseX, mouseY, EmahiGui.getX() + x, EmahiGui.getY() + y, (EmahiGui.getWidth() - x - 5), 15))
        {
            if (mouseButton == 0 && EmahiGui.selectedWindow instanceof ModuleWindow)
            {
                ModuleWindow.selectedString = stringSetting;
                in = true;
            }
        }
        else
        {
            ModuleWindow.selectedString = null;
        }
    }
}
