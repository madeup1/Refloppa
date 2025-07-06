package net.emahi.ui.components;

import net.emahi.EmahiClient;
import net.emahi.settings.impl.RunnableSetting;
import net.emahi.themes.ITheme;
import net.emahi.ui.EmahiGui;
import net.emahi.utils.font.Fonts;
import net.emahi.utils.render.RenderUtils;

import java.awt.*;

public class CompRunnableSetting extends Comp {
    public RunnableSetting runnableSetting;
    public CompRunnableSetting(int x, int y, RunnableSetting runnableSetting)
    {
        this.x = x;
        this.y = y;
        this.runnableSetting = runnableSetting;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, double scrollY)
    {
        ITheme theme = EmahiClient.themes.getActiveTheme();
        RenderUtils.drawBorderedRoundedRect((float) (EmahiGui.getX() + x), (float) (EmahiGui.getY() + y), (float) (EmahiGui.getWidth() - x - 5), 15, 5, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

        Fonts.getPrimary().drawCenteredString(runnableSetting.name, (float) (EmahiGui.getX() + x + (EmahiGui.getWidth() - x)/2), (float) (EmahiGui.getY() + y + 3), Color.WHITE.getRGB());
    }
}
