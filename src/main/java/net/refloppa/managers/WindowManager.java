package net.refloppa.managers;

import net.refloppa.modules.Module;
import net.refloppa.ui.windows.HomeWindow;
import net.refloppa.ui.windows.ModuleWindow;
import net.refloppa.ui.windows.SettingsWindow;
import net.refloppa.ui.windows.Window;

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
