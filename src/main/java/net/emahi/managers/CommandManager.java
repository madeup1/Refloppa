
package net.emahi.managers;

import net.emahi.commands.ICommand;
import net.emahi.commands.impl.*;

import java.util.concurrent.CopyOnWriteArrayList;

public class CommandManager
{
    public static CopyOnWriteArrayList<ICommand> commands = new CopyOnWriteArrayList<>();
    public static void init()
    {
        commands.add(new WardrobeCommand());
        commands.add(new PetCommand());
        commands.add(new EmahiCommand());
        commands.add(new ScriptCommand());
        commands.add(new TestCommand());
        commands.add(new DiddyCommand());
    }

    public static boolean handle(String message)
    {
        String[] args = message.split(" ");

        if (message.startsWith("/pc "))
        {
            if (message.length() == 4)
                return false;
            args = message.substring(4).split(" ");
        }

        if (args[0].isEmpty())
            return false;

        if (args[0].charAt(0) != '.')
            return false;

        System.out.println("Checking commands for " + args[0]);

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
