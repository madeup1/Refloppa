package net.emahi.modules.actions;

import net.emahi.EmahiClient;
import net.emahi.modules.Module;

public class AddAction extends Module
{
    public AddAction()
    {
        super("Add Action", Category.Actions);
    }

    @Override
    public void onEnable()
    {
        this.setToggled(false);

        EmahiClient.moduleManager.add();

        this.setDevOnly(true);
    }
}
