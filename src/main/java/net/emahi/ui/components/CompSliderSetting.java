package net.emahi.ui.components;

import net.emahi.EmahiClient;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.themes.ITheme;
import net.emahi.ui.EmahiGui;
import net.emahi.ui.windows.ModuleWindow;
import net.emahi.utils.MathUtils;
import net.emahi.utils.font.Fonts;
import net.emahi.utils.render.RenderUtils;

import java.awt.*;

public class CompSliderSetting extends Comp {
    public NumberSetting numberSetting;
    public CompSliderSetting(int x, int y, NumberSetting numberSetting)
    {
        this.x = x;
        this.y = y;
        this.numberSetting = numberSetting;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, double scrollY)
    {
        ITheme theme = EmahiClient.themes.getActiveTheme();
        double min = numberSetting.getMin();
        double max = numberSetting.getMax();
        double width = EmahiGui.getWidth() - x - 5;

        double renderWidthMin = (width) * (numberSetting.getValue() - min) / (max - min);
        double diff = Math.min(width, Math.max(0, mouseX - (EmahiGui.getX() + x)));

        if (ModuleWindow.selectedNumber != null && ModuleWindow.selectedNumber == numberSetting)
        {
            if (diff == 0)
            {
                numberSetting.setValue(numberSetting.getMin());
            }
            else
            {
                double newValue = MathUtils.round(((diff / width) * (max - min) + min), 2);
                numberSetting.setValue(newValue);
            }
        }

        RenderUtils.drawBorderedRoundedRect((float) (EmahiGui.getX() + x), (float) (EmahiGui.getY() + y + 13), (float) width, 2, 1, 2, theme.getSecondaryColor().getRGB(), theme.getSecondaryColor().getRGB());
        RenderUtils.drawBorderedRoundedRect((float) (EmahiGui.getX() + x + renderWidthMin), (float) (EmahiGui.getY() + y + 13), (float) (width - renderWidthMin), 2, 1, 1, theme.getSecondaryColor().getRGB(), theme.getSecondaryColor().getRGB());
        RenderUtils.drawBorderedRoundedRect((float) (EmahiGui.getX() + x + renderWidthMin - 3), (float) (EmahiGui.getY() + y + 10.75), 6, 6, 2.5f, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

        Fonts.getPrimary().drawString(numberSetting.name + ": " + numberSetting.getValue(), EmahiGui.getX() + x, EmahiGui.getY() + y, Color.WHITE.getRGB());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
        if (isHovered(mouseX, mouseY, EmahiGui.getX() + x - 2, EmahiGui.getY() + y + 10, EmahiGui.getWidth() - x - 5, 10) && mouseButton == 0)
        {
            ModuleWindow.selectedNumber = numberSetting;
        }
    }
}
