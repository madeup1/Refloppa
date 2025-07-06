package net.emahi.utils.automation.impl;

import net.emahi.utils.automation.ITickPredicate;
import net.emahi.utils.automation.TickTask;

public class PredicateTickTask extends TickTask
{
    private ITickPredicate predicate;
    private boolean done = false;

    public PredicateTickTask(ITickPredicate predicate)
    {
        this.predicate = predicate;
    }

    @Override
    public void tick()
    {
        this.done = this.predicate.check();
    }

    @Override
    public boolean isDone()
    {
        return done;
    }
}
