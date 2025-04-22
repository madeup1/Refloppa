package net.refloppa.utils.automation;

import net.refloppa.utils.automation.impl.CustomTickTask;
import net.refloppa.utils.automation.impl.EmptyTickTask;
import net.refloppa.utils.automation.impl.PredicateTickTask;

import java.util.Iterator;
import java.util.LinkedList;

public class TickScheduler implements ITickable
{
    private LinkedList<TickTask> tasks = new LinkedList<>();
    private Iterator<TickTask> iterator = null;
    private TickTask currentTask = null;
    public TickScheduler()
    {

    }

    @Override
    public void tick()
    {
        if (iterator == null)
            iterator = tasks.iterator();

        if (currentTask == null && iterator.hasNext())
            currentTask = iterator.next();

        if (currentTask == null)
            return;

        currentTask.tick();

        if (currentTask.isDone())
            currentTask = null;
    }

    public boolean isDone()
    {
        return !iterator.hasNext();
    }

    public TickScheduler addWait(int tickLength)
    {
        tasks.add(new EmptyTickTask(tickLength));

        return this;
    }

    public TickScheduler addTask(ITickable tickable)
    {
        tasks.add(new CustomTickTask(tickable));

        return this;
    }

    public TickScheduler addCondition(ITickPredicate predicate, int wait, ITickable tickable)
    {
        tasks.add(new PredicateTickTask(predicate));

        if (wait > 0)
            tasks.add(new EmptyTickTask(wait));

        tasks.add(new CustomTickTask(tickable));

        return this;
    }

    public void clear()
    {
        this.tasks.clear();
    }
}
