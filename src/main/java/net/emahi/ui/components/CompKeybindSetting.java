package net.emahi.ui.components;

import net.emahi.EmahiClient;
import net.emahi.settings.impl.KeybindSetting;
import net.emahi.themes.ITheme;
import net.emahi.ui.EmahiGui;
import net.emahi.ui.windows.ModuleWindow;
import net.emahi.utils.font.Fonts;
import net.emahi.utils.render.RenderUtils;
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
        ITheme theme = EmahiClient.themes.getActiveTheme();

        RenderUtils.drawBorderedRoundedRect((float) (EmahiGui.getX() + x), (float) (EmahiGui.getY() + y), (float) (EmahiGui.getWidth() - x - 5), 15, 5, 1, theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

        String value = ModuleWindow.selectedKeybind == setting ? "[...]" : setting.name + ": " + Keyboard.getKeyName(setting.getKeyCode());
        Fonts.getPrimary().drawCenteredString(value, (float) (EmahiGui.getX() + x + (EmahiGui.getWidth() - x)/2), (float) (EmahiGui.getY() + y + 3), Color.WHITE.getRGB());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
        if (this.isHovered(mouseX, mouseY, EmahiGui.getX() + x, EmahiGui.getY() + y, EmahiGui.getWidth() - x - 5, 15)) {
            ModuleWindow.selectedKeybind = setting;
        }
    }
}
