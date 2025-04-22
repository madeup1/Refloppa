package net.refloppa.utils.automation.impl;

import net.refloppa.utils.automation.ITickPredicate;
import net.refloppa.utils.automation.TickTask;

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
