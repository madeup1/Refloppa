package net.emahi.modules.render;

import net.emahi.EmahiClient;
import net.emahi.modules.Module;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.ui.EmahiGui;
import org.lwjgl.input.Keyboard;

public class Gui extends Module
{
    public NumberSetting test = new NumberSetting("Test", 1.0, 0, 2, 0.1);

    public Gui()
    {
        super("Gui", Keyboard.KEY_INSERT, Category.Render);

        this.setDescription("Gui for Emahi");

        EmahiClient.clickGui = this;

        this.addSettings(test);
    }

    @Override
    public void onEnable()
    {
        EmahiClient.mc.displayGuiScreen(new EmahiGui());
    }
}
