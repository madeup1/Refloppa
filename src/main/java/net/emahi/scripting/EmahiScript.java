package net.emahi.scripting;

import java.util.ArrayList;

public class EmahiScript
{
    public ArrayList<Action> actions = new ArrayList<>();
    public String name;
    public EmahiScript(String name)
    {
        this.name = name;
    }

    public String getName()
    {
        return this.name;
    }

    public void clear()
    {
        actions.clear();
    }

    public void reset()
    {
        actions.forEach(Action::reset);
    }

    public void add(Action action)
    {
        actions.add(action);
    }
}
