package net.refloppa.commands.impl;

import net.refloppa.ReFloppaClient;
import net.refloppa.commands.ICommand;
import net.refloppa.modules.general.AutoWardrobe;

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
            ReFloppaClient.sendMessage("Not enough args! .wd (slot)");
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
            ReFloppaClient.sendMessage("Invalid slot " + slot);
            return;
        }

        AutoWardrobe.openSlot(slot);
    }
}
