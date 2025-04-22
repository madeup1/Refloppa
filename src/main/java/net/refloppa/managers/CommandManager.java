package net.refloppa.managers;

import net.refloppa.commands.ICommand;
import net.refloppa.commands.impl.PetCommand;
import net.refloppa.commands.impl.WardrobeCommand;

import java.util.concurrent.CopyOnWriteArrayList;

public class CommandManager
{
    public static CopyOnWriteArrayList<ICommand> commands = new CopyOnWriteArrayList<>();
    public static void init()
    {
        commands.add(new WardrobeCommand());
        commands.add(new PetCommand());
    }

    public static boolean handle(String message)
    {
        String[] args = message.split(" ");

        if (message.charAt(0) != '.')
            return false;

        System.out.println("Checking commands for " + args[0]);

        boolean ret = false;

        for (ICommand command : commands)
        {
            for (String alias : command.getNames())
            {
                if (alias.equals(args[0]))
                {
                    command.execute(args);
                }
            }
        }

        return true;
    }
}
