package net.refloppa.ui.hud.impl;

import net.refloppa.ReFloppaClient;
import net.refloppa.ui.hud.IHud;

public class DungeonMap implements IHud
{
    @Override
    public boolean isEnabled()
    {
        return ReFloppaClient.betterMap.isToggled();
    }

    @Override
    public void render()
    {
        
    }
}
