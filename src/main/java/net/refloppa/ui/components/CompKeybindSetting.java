package net.refloppa.ui.components;

import net.refloppa.ReFloppaClient;
import net.refloppa.settings.impl.KeybindSetting;
import net.refloppa.themes.ITheme;
import net.refloppa.ui.ReFloppaGui;
import net.refloppa.ui.windows.ModuleWindow;
import net.refloppa.utils.font.Fonts;
import net.refloppa.utils.render.RenderUtils;
import org.lwjgl.input.Keyboard;

import java.awt.*;

public class CompKeybindSetting extends Comp
{
    public KeybindSetting setting;
    public CompKeybindSetting(int x, int y, KeybindSetting setting)
    {
        this.x = x;
        this.y = y;
        this.setting = setting;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, double scrollY)
    {
        ITheme theme = ReFloppaClient.themes.getActiveTheme();

        RenderUtils.drawBorderedRoundedRect((float) (ReFloppaGui.getX() + x), (float) (ReFloppaGui.getY() + y), (float) (ReFloppaGui.getWidth() - x - 5), 15, 5, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

        String value = ModuleWindow.selectedKeybind == setting ? "[...]" : setting.name + ": " + Keyboard.getKeyName(setting.getKeyCode());
        Fonts.getPrimary().drawCenteredString(value, (float) (ReFloppaGui.getX() + x + (ReFloppaGui.getWidth() - x)/2), (float) (ReFloppaGui.getY() + y + 3), Color.WHITE.getRGB());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
        if (this.isHovered(mouseX, mouseY, ReFloppaGui.getX() + x, ReFloppaGui.getY() + y, ReFloppaGui.getWidth() - x - 5, 15)) {
            ModuleWindow.selectedKeybind = setting;
        }
    }
}
