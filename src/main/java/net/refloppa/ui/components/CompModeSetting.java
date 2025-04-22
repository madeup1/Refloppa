package net.refloppa.ui.components;

import net.refloppa.ReFloppaClient;
import net.refloppa.settings.impl.ModeSetting;
import net.refloppa.themes.ITheme;
import net.refloppa.ui.ReFloppaGui;
import net.refloppa.utils.font.Fonts;
import net.refloppa.utils.render.RenderUtils;

import java.awt.*;

public class CompModeSetting extends Comp {
    public ModeSetting modeSetting;
    public CompModeSetting(double x, double y, ModeSetting modeSetting)
    {
        this.x = x;
        this.y = y;
        this.modeSetting = modeSetting;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, double scrollY)
    {
        ITheme theme = ReFloppaClient.themes.getActiveTheme();
        RenderUtils.drawBorderedRoundedRect((float) (ReFloppaGui.getX() + x), (float) (ReFloppaGui.getY() + y), (float) (ReFloppaGui.getWidth() - x - 5), 15, 5, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

        String value = modeSetting.name + ": " + modeSetting.getSelected();

        Fonts.getPrimary().drawCenteredString(value, (float) (ReFloppaGui.getX() + x + (ReFloppaGui.getWidth() - x)/2), (float) (ReFloppaGui.getY() + y + 3), Color.WHITE.getRGB());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (this.isHovered(mouseX, mouseY, ReFloppaGui.getX() + x, ReFloppaGui.getY() + y, ReFloppaGui.getWidth() - x - 5, 15)) {
            this.modeSetting.cycle(mouseButton);
        }
    }
}
