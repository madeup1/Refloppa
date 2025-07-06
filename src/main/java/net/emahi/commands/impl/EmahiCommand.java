package net.emahi.commands.impl;

import net.emahi.EmahiClient;
import net.emahi.commands.ICommand;
import net.emahi.ui.EmahiGui;

public class EmahiCommand implements ICommand
{
    @Override
    public String[] getNames()
    {
        return new String[]{".emahi"};
    }

    @Override
    public void execute(String[] args)
    {
        EmahiClient.screen = new EmahiGui();
    }
}
