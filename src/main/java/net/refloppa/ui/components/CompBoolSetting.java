package net.refloppa.ui.components;

import net.refloppa.ReFloppaClient;
import net.refloppa.settings.impl.BooleanSetting;
import net.refloppa.themes.ITheme;
import net.refloppa.ui.ReFloppaGui;
import net.refloppa.utils.font.Fonts;
import net.refloppa.utils.render.RenderUtils;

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
        ITheme theme = ReFloppaClient.themes.getActiveTheme();
        int insideC = this.booleanSetting.isEnabled() ? theme.getSecondaryColor().getRGB() : theme.getPrimaryColor().getRGB();
        RenderUtils.drawBorderedRoundedRect((float) (ReFloppaGui.getX() + this.x), (float) (ReFloppaGui.getY() + this.y), 10.0f, 10.0f, 3, 2, insideC, ReFloppaClient.themes.getActiveTheme().getSecondaryColor().getRGB());

        if (booleanSetting.isEnabled())
            Fonts.icon.drawString("D", ReFloppaGui.getX() + x, (ReFloppaGui.getY() + y + 3), Color.WHITE.getRGB());

        Fonts.getPrimary().drawString(this.booleanSetting.name, ReFloppaGui.getX() + this.x + 15.0, ReFloppaGui.getY() + this.y + 2.0, Color.WHITE.getRGB());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (this.isHovered(mouseX, mouseY, ReFloppaGui.getX() + this.x, ReFloppaGui.getY() + this.y, 10.0, 10.0) && mouseButton == 0) {
            this.booleanSetting.toggle();
        }
    }
}
