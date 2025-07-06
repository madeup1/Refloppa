package net.emahi.ui.windows;

import net.emahi.EmahiClient;
import net.emahi.ui.EmahiGui;
import net.emahi.utils.MouseUtils;
import net.emahi.utils.animation.AnimationUtils;
import net.emahi.utils.font.Fonts;

import java.awt.*;

public class HomeWindow extends Window {
    public static AnimationUtils scroll = new AnimationUtils(0.0);
    public int scrollY;
    public HomeWindow() {
        super("Home");
    }

    @Override
    public void initGui() {
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int yOffset = (int) (35 + scroll.getValue());
        for (String str : EmahiClient.changelog) {
            Fonts.getPrimary().drawString(str, EmahiGui.getX() + 100.0, EmahiGui.getY() + (double)yOffset, Color.WHITE.getRGB());
            yOffset += 12;
        }

        MouseUtils.Scroll scrol = MouseUtils.scroll();

        if (scrol != null)
        {
            switch (scrol)
            {
                case DOWN:
                    if ((scrollY > (EmahiGui.getHeight() - 25) - getHeight()))
                    {
                        scrollY -= 10;
                    }
                    break;
                case UP:
                    scrollY += 10;
                    if (scrollY >= 0)
                    {
                        scrollY = 0;
                    }

                    if (getHeight() < (EmahiGui.getHeight() - 25))
                        scrollY = 0;
            }
        }

        scroll.setAnimation(scrollY, 12);
    }

    public int getHeight()
    {
        return 12 * EmahiClient.changelog.size() + 8;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
    }
}
