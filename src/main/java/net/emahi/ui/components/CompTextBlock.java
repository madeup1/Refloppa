package net.emahi.ui.components;

import net.emahi.EmahiClient;
import net.emahi.settings.impl.TextBlockSetting;
import net.emahi.themes.ITheme;
import net.emahi.ui.EmahiGui;
import net.emahi.utils.font.Fonts;
import net.emahi.utils.render.RenderUtils;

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
        ITheme theme = EmahiClient.themes.getActiveTheme();
        RenderUtils.drawBorderedRoundedRect((float) (EmahiGui.getX() + x), (float) (EmahiGui.getY() + y), (float) (EmahiGui.getWidth() - x - 5), this.getHeight() - 4, 5, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

        int yOffset = 5;
        for (String value : setting.getDescription())
        {
            Fonts.getPrimary().drawString(value, (float) (EmahiGui.getX() + x + 5), (float) (EmahiGui.getY() + y + yOffset), Color.WHITE.getRGB());
            yOffset += 12;
        }
    }
}
