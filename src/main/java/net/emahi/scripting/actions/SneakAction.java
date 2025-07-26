package net.emahi.scripting.actions;

import net.emahi.EmahiClient;
import net.emahi.scripting.Action;
import net.emahi.scripting.ScriptValue;
import net.emahi.scripting.ValueType;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

public class SneakAction extends Action
{
    // sneak state
    @ScriptValue(ValueType.Boolean)
    public boolean state = false;
    @Override
    public String getName()
    {
        return "Sneak Action";
    }

    @Override
    public void execute()
    {
        KeyBinding.setKeyBindState(EmahiClient.mc.gameSettings.keyBindSneak.getKeyCode(), state);
    }

    @Override
    public void reset()
    {

    }

    @Override
    public String id()
    {
        return "sneak";
    }
}
