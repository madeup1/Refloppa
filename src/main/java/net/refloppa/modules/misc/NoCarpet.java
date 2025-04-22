package net.refloppa.modules.misc;

import net.refloppa.ReFloppaClient;
import net.refloppa.modules.Module;

public class NoCarpet extends Module
{
    public NoCarpet()
    {
        super("No Carpet", Category.Misc);

        ReFloppaClient.noCarpet = this;
    }

    @Override
    public boolean isToggled()
    {
        return true;
    }
}
