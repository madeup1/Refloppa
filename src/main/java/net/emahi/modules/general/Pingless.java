package net.emahi.modules.general;

import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;

public class Pingless extends Module
{
    // Etherwarp
    public BooleanSetting etherToggle = new BooleanSetting("Etherwarp", false);

    public Pingless()
    {
        super("Pingless", Category.General);

        this.addSettings("Etherwarp", etherToggle);
    }

    
}
