package net.emahi.commands.impl;

import net.emahi.EmahiClient;
import net.emahi.commands.ICommand;
import net.emahi.modules.general.AutoWardrobe;

public class WardrobeCommand implements ICommand
{
    @Override
    public String[] getNames()
    {
        return new String[]{".wd"};
    }

    @Override
    public void execute(String[] args)
    {
        if (args.length == 1)
        {
            EmahiClient.sendMessage("Not enough args! .wd (slot)");
            return;
        }
        int slot;
        try
        {
            slot = Integer.parseInt(args[1]);
        }
        catch (Exception e)
        {
            e.printStackTrace();

            return;
        }

        if (slot > 18 || slot < 1)
        {
            EmahiClient.sendMessage("Invalid slot " + slot);
            return;
        }

        AutoWardrobe.openSlot(slot);
    }
}
