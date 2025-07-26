package net.emahi.scripting.actions;

import net.emahi.modules.general.AutoWardrobe;
import net.emahi.scripting.Action;
import net.emahi.scripting.ScriptValue;
import net.emahi.scripting.ValueType;

public class WardrobeAction extends Action
{
    // 1 - 9
    @ScriptValue(ValueType.Int)
    public int slot = 1;

    @Override
    public String getName()
    {
        return "Wardrobe Action";
    }

    @Override
    public void execute()
    {
        AutoWardrobe.openSlot(slot);
    }

    @Override
    public void reset()
    {

    }

    @Override
    public String id()
    {
        return "wardrobe";
    }
}
