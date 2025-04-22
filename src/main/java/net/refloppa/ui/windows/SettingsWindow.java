package net.refloppa.ui.windows;

import net.refloppa.ReFloppaClient;
import net.refloppa.modules.ClientSettings;
import net.refloppa.settings.Setting;
import net.refloppa.ui.ReFloppaGui;
import net.refloppa.ui.components.Comp;
import net.refloppa.utils.MouseUtils;
import net.refloppa.utils.render.StencilUtils;

import java.util.ArrayList;
import java.util.List;

public class SettingsWindow extends Window {
    public List<Setting> settingList = new ArrayList<>();

    public SettingsWindow() {
        super("Settings");

        this.settingList.addAll(ClientSettings.settings);
    }

    @Override
    public void initGui() {

    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        for (Comp comp : ModuleWindow.updateComps(this.settingList))
        {
            comp.drawScreen(mouseX, mouseY, (double)partialTicks);
        }

        MouseUtils.Scroll scroll = MouseUtils.scroll();

        if (scroll != null)
        {
            switch (scroll)
            {
                case DOWN: {
                    if ((ModuleWindow.scrollYsettings > (ReFloppaGui.getHeight()) - ModuleWindow.settingsHeight))
                        ModuleWindow.scrollYsettings -= 10;
                    break;
                }
                case UP: {
                    ModuleWindow.scrollYsettings += 10;
                    if (ModuleWindow.scrollYsettings >= 0)
                    {
                        ModuleWindow.scrollYsettings = 0;
                    }
                    if (ModuleWindow.settingsHeight < (ReFloppaGui.getHeight() - 25))
                        ModuleWindow.scrollYsettings = 0.0;
                }
            }
        }
        ModuleWindow.scrollAnimation.setAnimation(ModuleWindow.scrollY, 16.0);
        ModuleWindow.settingsAnimation.setAnimation(ModuleWindow.scrollYsettings, 16);
        StencilUtils.disableStencilBuffer();
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        for (Comp comp : ModuleWindow.updateComps(this.settingList))
        {
            comp.mouseClicked(mouseX, mouseY, mouseButton);
        }

        // ReFloppaClient.themes.setTheme(ReFloppaClient.clickGui.colorMode.getSelected());
        ReFloppaClient.configManager.saveConfig();
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton)
    {
        ReFloppaClient.configManager.saveConfig();
        for (Comp comp : ModuleWindow.updateComps(this.settingList))
        {
            comp.mouseReleased(mouseX, mouseY, mouseButton);
        }

        if (ModuleWindow.selectedNumber != null)
        {
            ModuleWindow.selectedNumber = null;
        }
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        if (ModuleWindow.selectedString != null)
        {
            ModuleWindow.selectedString = null;
        }

        for (Comp comp : ModuleWindow.updateComps(this.settingList))
        {
            comp.keyTyped(typedChar, keyCode);
        }
    }
}
