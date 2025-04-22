package net.refloppa.ui.components;

import net.refloppa.ReFloppaClient;
import net.refloppa.settings.impl.TextBlockSetting;
import net.refloppa.themes.ITheme;
import net.refloppa.ui.ReFloppaGui;
import net.refloppa.utils.font.Fonts;
import net.refloppa.utils.render.RenderUtils;

import java.awt.*;

public class CompTextBlock extends Comp
{
    private TextBlockSetting setting;

    public CompTextBlock(int x, int y, TextBlockSetting setting)
    {
        this.setting = setting;
        this.x = x;
        this.y = y;
    }

    public int getHeight()
    {
        return 8 + this.setting.length() * 12;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, double scrollY)
    {
        ITheme theme = ReFloppaClient.themes.getActiveTheme();
        RenderUtils.drawBorderedRoundedRect((float) (ReFloppaGui.getX() + x), (float) (ReFloppaGui.getY() + y), (float) (ReFloppaGui.getWidth() - x - 5), this.getHeight() - 4, 5, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

        int yOffset = 5;
        for (String value : setting.getDescription())
        {
            Fonts.getPrimary().drawString(value, (float) (ReFloppaGui.getX() + x + 5), (float) (ReFloppaGui.getY() + y + yOffset), Color.WHITE.getRGB());
            yOffset += 12;
        }
    }
}
