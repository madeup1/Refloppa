package net.emahi.scripting.actions;

import net.emahi.EmahiClient;
import net.emahi.scripting.Action;
import net.emahi.scripting.ScriptValue;
import net.emahi.scripting.ValueType;

public class HotbarAction extends Action
{
    // 0 - 8
    @ScriptValue(ValueType.Int)
    public int slot = 0;
    @Override
    public String getName()
    {
        return "Hotbar Action";
    }

    @Override
    public void execute()
    {
        EmahiClient.mc.thePlayer.inventory.currentItem = slot;
    }

    @Override
    public void reset()
    {

    }

    @Override
    public String id()
    {
        return "hotbar";
    }
}
