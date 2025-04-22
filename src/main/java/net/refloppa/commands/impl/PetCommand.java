package net.refloppa.commands.impl;

import net.refloppa.ReFloppaClient;
import net.refloppa.commands.ICommand;

public class PetCommand implements ICommand
{
    @Override
    public String[] getNames()
    {
        return new String[]{".pet"};
    }

    @Override
    public void execute(String[] args)
    {
        if (args.length == 1)
        {
            ReFloppaClient.sendMessage("Not enough args!");
            return;
        }
    }
}
