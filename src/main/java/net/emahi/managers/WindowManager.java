package net.emahi.managers;

import net.emahi.modules.Module;
import net.emahi.ui.windows.HomeWindow;
import net.emahi.ui.windows.ModuleWindow;
import net.emahi.ui.windows.SettingsWindow;
import net.emahi.ui.windows.Window;

import java.util.ArrayList;
import java.util.List;

public class WindowManager
{
    public List<Window> windows = new ArrayList<Window>();

    public WindowManager() {
        this.windows.add(new HomeWindow());
        for (Module.Category category : Module.Category.values()) {
            this.windows.add(new ModuleWindow(category));
        }

        this.windows.add(new SettingsWindow());
    }

    public Window getDefaultWindow() {
        return this.windows.get(0);
    }
}
