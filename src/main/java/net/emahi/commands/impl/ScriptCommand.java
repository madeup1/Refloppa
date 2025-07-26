package net.emahi.commands.impl;

import net.emahi.EmahiClient;
import net.emahi.commands.ICommand;
import net.emahi.managers.ScriptManager;
import net.emahi.scripting.Action;
import net.emahi.scripting.EmahiScript;
import net.emahi.scripting.IActionFactory;
import net.emahi.scripting.ScriptValue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

public class ScriptCommand implements ICommand
{
    @Override
    public String[] getNames()
    {
        return new String[]{".script"};
    }

    @Override
    public void execute(String[] args)
    {
        if (args.length < 2)
        {
            EmahiClient.sendMessage(".script <saveall/loadall/save/load/set/execute/select/add/remove/clear/list/new/actions>");
            return;
        }

        // remove

        if (args[1].equals("saveall"))
        {
            ScriptManager.save();
        }

        if (args[1].equals("loadall"))
        {
            ScriptManager.load();
        }

        if (args[1].equals("save"))
        {
            if (ScriptManager.selected == null)
            {
                EmahiClient.sendMessage("Select a script first!");

                return;
            }

            EmahiScript script = ScriptManager.selected;

            try
            {
                ScriptManager.saveFile(script);
            } catch (IOException e)
            {
                throw new RuntimeException(e);
            }

            EmahiClient.sendMessage("Saved " + script.name + "!");
        }

        if (args[1].equals("load"))
        {
            if (ScriptManager.selected == null)
            {
                if (args.length < 3)
                {
                    EmahiClient.sendMessage(".script load <name>");
                    return;
                }

                try
                {
                    ScriptManager.loadScript(args[2]);

                    EmahiClient.sendMessage("Loaded script " + args[2]);
                } catch (Exception e)
                {
                    throw new RuntimeException(e);
                }
            }
            else
            {
                try
                {
                    ScriptManager.loadScript(ScriptManager.selected.name);

                    EmahiClient.sendMessage("Loaded script " + ScriptManager.selected.name);
                } catch (Exception e)
                {
                    throw new RuntimeException(e);
                }
            }
        }

        if (args[1].equals("execute"))
        {
            if (args.length < 3)
            {
                EmahiClient.sendMessage(".script execute <name>");
                return;
            }

            if (!ScriptManager.execute(args[2]))
            {
                EmahiClient.sendMessage("Failed to execute script! Is that the right name?");
            }
        }

        if (args[1].equals("select"))
        {
            if (args.length < 3)
            {
                EmahiClient.sendMessage(".script select <name>");
                return;
            }

            EmahiScript script = ScriptManager.get(args[2]);

            if (script == null)
            {
                EmahiClient.sendMessage("Script doesn't exist! Create it first.");
                return;
            }

            ScriptManager.selected = script;

            EmahiClient.sendMessage("Selected script " + args[2]);
        }

        if (args[1].equals("new"))
        {
            if (args.length < 3)
            {
                EmahiClient.sendMessage(".script new <name>");
                return;
            }

            EmahiScript script = new EmahiScript(args[2]);

            ScriptManager.put(args[2], script);

            EmahiClient.sendMessage("Created " + args[2]);
        }

        if (args[1].equals("list"))
        {
            EmahiClient.sendMessage("----------");
            ScriptManager.scripts.forEach((k , v) -> {
                EmahiClient.sendMessage(k + " (" + v.actions.size() + " actions)");
            });
            EmahiClient.sendMessage("----------");
        }

        if (args[1].equals("actions"))
        {
            if (ScriptManager.selected == null)
            {
                EmahiClient.sendMessage("Select a script first!");

                return;
            }

            EmahiScript script = ScriptManager.selected;
            AtomicInteger integer = new AtomicInteger(0);

            script.actions.forEach(c -> {
                EmahiClient.sendMessage("----------");
                EmahiClient.sendMessage("Index: " + integer.getAndAdd(1));
                EmahiClient.sendMessage("Name: " + c.getName());
                EmahiClient.sendMessage("Fields:");

                Arrays.stream(c.getClass()
                        .getFields())
                        .filter(v -> v.isAnnotationPresent(ScriptValue.class))
                        .forEach(v -> {
                            ScriptValue value = v.getAnnotation(ScriptValue.class);

                            try
                            {
                                EmahiClient.sendMessage("  " + v.getName() + ": " + v.get(c));
                            } catch (IllegalAccessException e)
                            {
                                throw new RuntimeException(e);
                            }
                        });

                EmahiClient.sendMessage("----------");
            });
        }

        if (args[1].equals("clear"))
        {
            if (ScriptManager.selected == null)
            {
                EmahiClient.sendMessage("Select a script first!");

                return;
            }

            EmahiScript script = ScriptManager.selected;

            script.clear();

            EmahiClient.sendMessage("Successfully cleared script!");
        }

        if (args[1].equals("add"))
        {
            /*
                    factories.put("chat", ChatAction::new);
        factories.put("click", ClickAction::new);
        factories.put("hotbar", HotbarAction::new);
        factories.put("pet", PetAction::new);
        factories.put("sneak", SneakAction::new);
        factories.put("wait", WaitAction::new);
        factories.put("wardrobe", WardrobeAction::new);
             */

            if (ScriptManager.selected == null)
            {
                EmahiClient.sendMessage("Select a script first!");

                return;
            }

            if (args.length < 3)
            {
                EmahiClient.sendMessage(".script add <type>");

                return;
            }

            EmahiScript script = ScriptManager.selected;

            IActionFactory factory = ScriptManager.factories.get(args[2]);

            if (factory == null)
            {
                EmahiClient.sendMessage("Invalid type!");
                return;
            }

            script.add(factory.make());

            EmahiClient.sendMessage("Added action type " + args[2]);
        }

        if (args[1].equals("remove"))
        {
            if (ScriptManager.selected == null)
            {
                EmahiClient.sendMessage("Select a script first!");

                return;
            }

            if (args.length < 3)
            {
                EmahiClient.sendMessage(".script remove <index>");

                return;
            }

            EmahiScript script = ScriptManager.selected;

            int index;
            try
            {
                index = Integer.parseInt(args[2]);
            } catch (Exception e)
            {
                e.printStackTrace();

                EmahiClient.sendMessage("Failed to parse index!");
                return;
            }

            if (script.actions.size() < index || index < 0)
            {
                EmahiClient.sendMessage("Invalid index!");

                return;
            }

            script.actions.remove(index);

            EmahiClient.sendMessage("Removed action index of " + index);
        }

        if (args[1].equals("set"))
        {
            // .script set key value
            if (ScriptManager.selected == null)
            {
                EmahiClient.sendMessage("Select a script first!");

                return;
            }

            if (args.length < 5)
            {
                EmahiClient.sendMessage(".script set <index> <key> <value>");

                return;
            }

            EmahiScript script = ScriptManager.selected;

            int index;
            try
            {
                index = Integer.parseInt(args[2]);
            } catch (Exception e)
            {
                e.printStackTrace();

                EmahiClient.sendMessage("Invalid index!");

                return;
            }

            if (index < 0 || script.actions.size() < index)
            {
                EmahiClient.sendMessage("Invalid index!");

                return;
            }

            String key = args[3];
            String value = args[4];

            Action action = script.actions.get(index);

            if (action == null)
            {
                EmahiClient.sendMessage("Action null? wtf");
                return;
            }

            try
            {
                Field field = action.getClass().getField(key);

                Object v = null;
                ScriptValue sValue = field.getAnnotation(ScriptValue.class);

                switch (sValue.value())
                {
                    case String:
                        String total = value;

                        for (int i = 5; i < args.length; i++)
                            total += " " + args[i];

                        v = total;
                        break;
                    case Boolean:
                        v = value.toLowerCase().equals("true");
                        break;
                    case Int:
                        try
                        {
                            v = Integer.parseInt(value);
                        } catch (Exception e)
                        {
                            e.printStackTrace();

                            v = 0;
                        }
                        break;
                }

                field.set(action, v);

                EmahiClient.sendMessage("Set " + key + " to " + value);
            }
            catch (Exception e)
            {
                e.printStackTrace();

                EmahiClient.sendMessage("Failed to set value! Try again or open console and report to racesim");

                return;
            }
        }

        if (ScriptManager.selected != null)
        {
            ScriptManager.selected = ScriptManager.get(ScriptManager.selected.name);
        }
    }
}
