package net.emahi.commands.impl;

import net.emahi.EmahiClient;
import net.emahi.commands.ICommand;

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
            EmahiClient.sendMessage("Not enough args!");
            return;
        }
    }
}
