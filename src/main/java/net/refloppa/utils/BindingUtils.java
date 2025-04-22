package net.refloppa.utils;

import net.minecraft.client.settings.KeyBinding;
import net.refloppa.ReFloppaClient;

public class BindingUtils
{
    private static KeyBinding key;
    public static void setRightClick(boolean state)
    {
        if (key == null)
            key = ReFloppaClient.mc.gameSettings.keyBindUseItem;

        KeyBinding.setKeyBindState(key.getKeyCode(), state);
    }
}
