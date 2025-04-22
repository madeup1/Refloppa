package net.refloppa.modules.render;

import net.refloppa.ReFloppaClient;
import net.refloppa.modules.Module;
import net.refloppa.settings.impl.NumberSetting;
import net.refloppa.ui.ReFloppaGui;
import org.lwjgl.input.Keyboard;

public class Gui extends Module
{
    public NumberSetting test = new NumberSetting("Test", 1.0, 0, 2, 0.1);

    public Gui()
    {
        super("Gui", Keyboard.KEY_INSERT, Category.Render);

        this.setDescription("Gui for Re:Floppa");

        ReFloppaClient.clickGui = this;

        this.addSettings(test);
    }

    @Override
    public void onEnable()
    {
        ReFloppaClient.mc.displayGuiScreen(new ReFloppaGui());
    }
}
