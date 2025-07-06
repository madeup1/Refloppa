package net.emahi.utils;

import net.minecraft.client.settings.KeyBinding;
import net.emahi.EmahiClient;

public class BindingUtils
{
    private static KeyBinding key;
    public static void setRightClick(boolean state)
    {
        if (key == null)
            key = EmahiClient.mc.gameSettings.keyBindUseItem;

        KeyBinding.setKeyBindState(key.getKeyCode(), state);
    }
}
