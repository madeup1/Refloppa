package net.refloppa.events;

import net.minecraftforge.fml.common.eventhandler.Cancelable;
import net.minecraftforge.fml.common.eventhandler.Event;

@Cancelable
public class KeyboardEvent extends Event
{
    private int keyCode;

    public KeyboardEvent(int keyCode)
    {
        this.keyCode = keyCode;
    }

    public int getKeyCode()
    {
        return this.keyCode;
    }
}
