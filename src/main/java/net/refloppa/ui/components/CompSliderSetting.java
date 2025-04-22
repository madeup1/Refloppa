package net.refloppa.ui.components;

import net.refloppa.ReFloppaClient;
import net.refloppa.settings.impl.NumberSetting;
import net.refloppa.themes.ITheme;
import net.refloppa.ui.ReFloppaGui;
import net.refloppa.ui.windows.ModuleWindow;
import net.refloppa.utils.MathUtils;
import net.refloppa.utils.font.Fonts;
import net.refloppa.utils.render.RenderUtils;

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
        ITheme theme = ReFloppaClient.themes.getActiveTheme();
        double min = numberSetting.getMin();
        double max = numberSetting.getMax();
        double width = ReFloppaGui.getWidth() - x - 5;

        double renderWidthMin = (width) * (numberSetting.getValue() - min) / (max - min);
        double diff = Math.min(width, Math.max(0, mouseX - (ReFloppaGui.getX() + x)));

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

        RenderUtils.drawBorderedRoundedRect((float) (ReFloppaGui.getX() + x), (float) (ReFloppaGui.getY() + y + 13), (float) width, 2, 1, 2, theme.getSecondaryColor().getRGB(), theme.getSecondaryColor().getRGB());
        RenderUtils.drawBorderedRoundedRect((float) (ReFloppaGui.getX() + x + renderWidthMin), (float) (ReFloppaGui.getY() + y + 13), (float) (width - renderWidthMin), 2, 1, 1, theme.getSecondaryColor().getRGB(), theme.getSecondaryColor().getRGB());
        RenderUtils.drawBorderedRoundedRect((float) (ReFloppaGui.getX() + x + renderWidthMin - 3), (float) (ReFloppaGui.getY() + y + 10.75), 6, 6, 2.5f, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

        Fonts.getPrimary().drawString(numberSetting.name + ": " + numberSetting.getValue(), ReFloppaGui.getX() + x, ReFloppaGui.getY() + y, Color.WHITE.getRGB());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
        if (isHovered(mouseX, mouseY, ReFloppaGui.getX() + x - 2, ReFloppaGui.getY() + y + 10, ReFloppaGui.getWidth() - x - 5, 10) && mouseButton == 0)
        {
            ModuleWindow.selectedNumber = numberSetting;
        }
    }
}
