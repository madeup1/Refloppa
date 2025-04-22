package net.refloppa.ui.components;

import net.refloppa.ReFloppaClient;
import net.refloppa.settings.impl.RunnableSetting;
import net.refloppa.themes.ITheme;
import net.refloppa.ui.ReFloppaGui;
import net.refloppa.utils.font.Fonts;
import net.refloppa.utils.render.RenderUtils;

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
        ITheme theme = ReFloppaClient.themes.getActiveTheme();
        RenderUtils.drawBorderedRoundedRect((float) (ReFloppaGui.getX() + x), (float) (ReFloppaGui.getY() + y), (float) (ReFloppaGui.getWidth() - x - 5), 15, 5, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

        Fonts.getPrimary().drawCenteredString(runnableSetting.name, (float) (ReFloppaGui.getX() + x + (ReFloppaGui.getWidth() - x)/2), (float) (ReFloppaGui.getY() + y + 3), Color.WHITE.getRGB());
    }
}
