package net.emahi.modules.floor7;

import net.emahi.EmahiClient;
import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;

public class FrickSS extends Module
{
    private BooleanSetting wideButtons = new BooleanSetting("Wide Buttons", true);
    public FrickSS()
    {
        super("Frick SS", Category.Floor7);

        this.addSettings(wideButtons);

        this.setDescription("QOL for 1st device", "in P3 within floor 7");

        EmahiClient.frickSS = this;
    }

    public boolean isWideButtons()
    {
        return this.isToggled() && wideButtons.isEnabled();
    }

}
