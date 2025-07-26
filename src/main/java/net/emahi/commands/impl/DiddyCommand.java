package net.emahi.commands.impl;

import net.emahi.EmahiClient;
import net.emahi.commands.ICommand;
import net.emahi.modules.kuudra.DiddyCycle;

public class DiddyCommand implements ICommand
{
    @Override
    public String[] getNames()
    {
        return new String[]{".diddy"};
    }

    @Override
    public void execute(String[] args)
    {
        EmahiClient.diddyCycle.status = DiddyCycle.DiddyCycleStatus.CYCLING;
    }
}
