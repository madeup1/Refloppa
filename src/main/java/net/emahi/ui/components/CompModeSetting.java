package net.emahi.ui.components;

import net.emahi.EmahiClient;
import net.emahi.settings.impl.ModeSetting;
import net.emahi.themes.ITheme;
import net.emahi.ui.EmahiGui;
import net.emahi.utils.font.Fonts;
import net.emahi.utils.render.RenderUtils;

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
        ITheme theme = EmahiClient.themes.getActiveTheme();
        RenderUtils.drawBorderedRoundedRect((float) (EmahiGui.getX() + x), (float) (EmahiGui.getY() + y), (float) (EmahiGui.getWidth() - x - 5), 15, 5, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

        String value = modeSetting.name + ": " + modeSetting.getSelected();

        Fonts.getPrimary().drawCenteredString(value, (float) (EmahiGui.getX() + x + (EmahiGui.getWidth() - x)/2), (float) (EmahiGui.getY() + y + 3), Color.WHITE.getRGB());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (this.isHovered(mouseX, mouseY, EmahiGui.getX() + x, EmahiGui.getY() + y, EmahiGui.getWidth() - x - 5, 15)) {
            this.modeSetting.cycle(mouseButton);
        }
    }
}
