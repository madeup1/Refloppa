package net.refloppa.ui.components;

import net.refloppa.ReFloppaClient;
import net.refloppa.settings.impl.StringSetting;
import net.refloppa.themes.ITheme;
import net.refloppa.ui.ReFloppaGui;
import net.refloppa.ui.windows.ModuleWindow;
import net.refloppa.utils.font.Fonts;
import net.refloppa.utils.render.RenderUtils;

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
        ITheme theme = ReFloppaClient.themes.getActiveTheme();
        if (ModuleWindow.selectedString != null)
        {
            RenderUtils.drawBorderedRoundedRect((float) (ReFloppaGui.getX() + x), (float) (ReFloppaGui.getY() + y), (float) (ReFloppaGui.getWidth() - x - 5), 15, 5, 1, theme.getPrimaryColor().getRGB(), Color.white.getRGB());

            Fonts.getPrimary().drawString(stringSetting.name, ReFloppaGui.getX() + x + 5, ReFloppaGui.getY() + y + 3, Color.WHITE.getRGB());
            int width = (int) Fonts.getPrimary().getStringWidth(stringSetting.getValue());

            Fonts.getPrimary().drawString(stringSetting.getValue(), ReFloppaGui.getX() + ReFloppaGui.getWidth() - 10 - width, ReFloppaGui.getY() + y + 3, Color.WHITE.getRGB());
        }
        else
        {
            RenderUtils.drawBorderedRoundedRect((float) (ReFloppaGui.getX() + x), (float) (ReFloppaGui.getY() + y), (float) (ReFloppaGui.getWidth() - x - 5), 15, 5, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

            Fonts.getPrimary().drawString(stringSetting.name, ReFloppaGui.getX() + x + 5, ReFloppaGui.getY() + y + 3, Color.WHITE.getRGB());
            int width = (int) Fonts.getPrimary().getStringWidth(stringSetting.getValue());

            Fonts.getPrimary().drawString(stringSetting.getValue(), ReFloppaGui.getX() + ReFloppaGui.getWidth() - 10 - width, ReFloppaGui.getY() + y + 3, Color.WHITE.getRGB());
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
        if (isHovered(mouseX, mouseY, ReFloppaGui.getX() + x, ReFloppaGui.getY() + y, (ReFloppaGui.getWidth() - x - 5), 15))
        {
            if (mouseButton == 0 && ReFloppaGui.selectedWindow instanceof ModuleWindow)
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
