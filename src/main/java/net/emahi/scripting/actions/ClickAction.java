package net.emahi.scripting.actions;

import net.emahi.scripting.Action;
import net.emahi.scripting.ScriptValue;
import net.emahi.scripting.ValueType;
import net.emahi.utils.PlayerUtils;

public class ClickAction extends Action
{
    // "left" or "right"
    @ScriptValue(ValueType.String)
    public String click = "left";

    @Override
    public String getName()
    {
        return "Click Action";
    }

    @Override
    public void execute()
    {
        if (click.equals("left"))
        {
            PlayerUtils.leftClick();
        }
        else
        {
            PlayerUtils.rightClick();
        }
    }

    @Override
    public void reset()
    {

    }

    @Override
    public String id()
    {
        return "click";
    }
}
