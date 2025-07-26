package net.emahi.commands.impl;

import net.emahi.EmahiClient;
import net.emahi.commands.ICommand;
import net.minecraft.util.BlockPos;

public class TestCommand implements ICommand
{

    @Override
    public String[] getNames()
    {
        return new String[]{".test"};
    }

    @Override
    public void execute(String[] args)
    {
        BlockPos pos = EmahiClient.mc.thePlayer.getPosition();
        EmahiClient.debug("Coords: \n  (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")");
    }
}
