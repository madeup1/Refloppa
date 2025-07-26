package net.emahi.scripting;

public abstract class Action
{
    public abstract String getName();
    public abstract void execute();
    public abstract void reset();
    public abstract String id();

    public boolean isDone()
    {
        return true;
    }
}
