package net.emahi.scripting;

public class EmahiScriptContext
{
    public EmahiScript script;
    public int index = 0;

    public EmahiScriptContext(EmahiScript script)
    {
        this.script = script;
    }

    public Action get()
    {
        if (!this.isDone())
            return this.script.actions.get(index);
        return null;
    }

    public void advance()
    {
        index++;
    }

    public boolean isDone()
    {
        return this.index >= this.script.actions.size();
    }
}
