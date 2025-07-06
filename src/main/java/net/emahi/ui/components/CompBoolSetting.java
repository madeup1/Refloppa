package net.emahi.ui.components;

import net.emahi.EmahiClient;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.themes.ITheme;
import net.emahi.ui.EmahiGui;
import net.emahi.utils.font.Fonts;
import net.emahi.utils.render.RenderUtils;

import java.awt.*;

public class CompBoolSetting extends Comp {
    private final BooleanSetting booleanSetting;

    public CompBoolSetting(double x, double y, BooleanSetting tickSetting) {
        this.x = x;
        this.y = y;
        this.booleanSetting = tickSetting;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, double scrollY) {
        ITheme theme = EmahiClient.themes.getActiveTheme();
        int insideC = this.booleanSetting.isEnabled() ? theme.getSecondaryColor().getRGB() : theme.getPrimaryColor().getRGB();
        RenderUtils.drawBorderedRoundedRect((float) (EmahiGui.getX() + this.x), (float) (EmahiGui.getY() + this.y), 10.0f, 10.0f, 3, 2, insideC, EmahiClient.themes.getActiveTheme().getSecondaryColor().getRGB());

        if (booleanSetting.isEnabled())
            Fonts.icon.drawString("D", EmahiGui.getX() + x, (EmahiGui.getY() + y + 3), Color.WHITE.getRGB());

        Fonts.getPrimary().drawString(this.booleanSetting.name, EmahiGui.getX() + this.x + 15.0, EmahiGui.getY() + this.y + 2.0, Color.WHITE.getRGB());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (this.isHovered(mouseX, mouseY, EmahiGui.getX() + this.x, EmahiGui.getY() + this.y, 10.0, 10.0) && mouseButton == 0) {
            this.booleanSetting.toggle();
        }
    }
}
