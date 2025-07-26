package net.emahi.commands.impl;

import net.emahi.EmahiClient;
import net.emahi.commands.ICommand;

public class SetPosCommand implements ICommand
{
    @Override
    public String[] getNames()
    {
        return new String[]{".setpos"};
    }

    @Override
    public void execute(String[] args)
    {
        if (args.length < 4)
        {
            return;
        }

        EmahiClient.mc.thePlayer.setPosition(Double.parseDouble(args[1]), Double.parseDouble(args[2]), Double.parseDouble(args[3]));
        EmahiClient.sendMessage("teleport");
    }
}
