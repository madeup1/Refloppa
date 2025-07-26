package net.emahi.scripting.actions;

import net.emahi.scripting.Action;
import net.emahi.scripting.ScriptValue;
import net.emahi.scripting.ValueType;

public class PetAction extends Action
{
    @ScriptValue(ValueType.Int)
    public int slot;
    @Override
    public String getName()
    {
        return "Pet Action";
    }

    @Override
    public void execute()
    {

    }

    @Override
    public void reset()
    {

    }

    @Override
    public String id()
    {
        return "pet";
    }
}
