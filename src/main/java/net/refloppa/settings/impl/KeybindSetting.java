package net.refloppa.settings.impl;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import net.refloppa.modules.Module;
import net.refloppa.settings.Setting;
import org.lwjgl.input.Keyboard;

import java.util.function.Predicate;

public class KeybindSetting extends Setting
{
    @Expose
    @SerializedName("value")
    private int keyCode;

    public KeybindSetting(String name, int keyCode)
    {
        super(name, null);

        this.keyCode = keyCode;
    }

    public KeybindSetting(String name, int keyCode, Predicate<Boolean> predicate)
    {
        super(name, predicate);

        this.keyCode = keyCode;
    }

    public boolean isPressed()
    {
        return Keyboard.isKeyDown(keyCode);
    }

    public void setKeyCode(int keyCode)
    {
        this.keyCode = keyCode;
    }

    public int getKeyCode()
    {
        return this.keyCode;
    }
}
