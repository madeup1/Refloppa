package net.emahi.scripting.actions;

import net.emahi.EmahiClient;
import net.emahi.scripting.Action;
import net.emahi.scripting.ScriptValue;
import net.emahi.scripting.ValueType;
import net.emahi.utils.SkyblockUtils;

public class WaitAction extends Action
{
    // delay in ticks
    @ScriptValue(ValueType.Int)
    public int delay = 3;
    // "server" or "client"
    @ScriptValue(ValueType.String)
    public String tick = "server";

    private int start = -1;
    private int end = -1;

    @Override
    public String getName()
    {
        return "Wait Action";
    }

    @Override
    public void execute()
    {
        if (start == -1)
        {
            if (tick.equals("server"))
            {
                start = SkyblockUtils.serverTicks;
            }
            else
            {
                start = SkyblockUtils.clientTicks;
            }

            end = start + delay;
        }
    }

    @Override
    public void reset()
    {
        start = -1;
        end = -1;
    }

    @Override
    public boolean isDone()
    {
        if (tick.equals("server"))
        {
            EmahiClient.sendMessage("server ticks: " + SkyblockUtils.clientTicks + " end: " + end);
            return SkyblockUtils.serverTicks - start >= delay;
        }
        else
        {

            EmahiClient.sendMessage("client ticks: " + SkyblockUtils.clientTicks + " end: " + end);
            return SkyblockUtils.clientTicks - start >= delay;
        }
    }

    @Override
    public String id()
    {
        return "wait";
    }
}
