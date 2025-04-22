package net.refloppa.utils.automation.impl;

import net.refloppa.utils.automation.TickTask;

public class EmptyTickTask extends TickTask
{
    private int ticksRemaining;

    public EmptyTickTask(int ticks)
    {
        this.ticksRemaining = ticks;
    }

    @Override
    public void tick()
    {
        ticksRemaining--;
    }

    @Override
    public boolean isDone()
    {
        return ticksRemaining == 0;
    }
}
