package net.emahi.utils.automation.impl;

import net.emahi.utils.automation.ITickable;
import net.emahi.utils.automation.TickTask;

public class CustomTickTask extends TickTask
{
    private ITickable tickable;
    private boolean ran = false;

    public CustomTickTask(ITickable tickable)
    {
        this.tickable = tickable;
    }

    @Override
    public void tick()
    {
        tickable.tick();

        ran = true;
    }

    @Override
    public boolean isDone()
    {
        return ran;
    }
}
