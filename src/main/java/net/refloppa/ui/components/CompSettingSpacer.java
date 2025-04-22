package net.refloppa.ui.components;

import net.refloppa.ui.ReFloppaGui;
import net.refloppa.utils.font.Fonts;

import java.awt.*;

public class CompSettingSpacer extends Comp {

    public String category;

    public CompSettingSpacer(double x, double y, String category)
    {
        this.x = x;
        this.y = y;
        this.category = category;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, double scrollY)
    {
        Fonts.newIcons.drawString("||||||", 5 + Fonts.getPrimary().drawString(category, 5 + Fonts.newIcons.drawString("|", (float) (ReFloppaGui.getX() + x), (float) (ReFloppaGui.getY() + y + 2), Color.WHITE.getRGB()), (float) (ReFloppaGui.getY() + y + 2), Color.WHITE.getRGB()), (float) (ReFloppaGui.getY() + y + 2), Color.WHITE.getRGB());
    }
}
