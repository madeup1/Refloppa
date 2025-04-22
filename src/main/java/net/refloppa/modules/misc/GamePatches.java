package net.refloppa.modules.misc;

import net.refloppa.ReFloppaClient;
import net.refloppa.modules.Module;
import net.refloppa.settings.impl.BooleanSetting;

public class GamePatches extends Module
{
    private BooleanSetting disablePlayerSmooth = new BooleanSetting("No Smooth Players", false);
    private BooleanSetting disableEntityLighting = new BooleanSetting("No Entity Lighting", true);

    public GamePatches()
    {
        super("Game Patches", Category.Misc);

        this.setDescription("Various minor game patches", "that benefit the end user.");
        this.addSettings("Render", disablePlayerSmooth, disableEntityLighting);

        ReFloppaClient.gamePatches = this;
    }

    public boolean noSmoothPlayers()
    {
        return this.isToggled() && disablePlayerSmooth.isEnabled();
    }

    public boolean noEntityLighting()
    {
        return this.isToggled() && disablePlayerSmooth.isEnabled();
    }
}
