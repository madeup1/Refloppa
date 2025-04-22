package net.refloppa.modules.dungeons;

import net.refloppa.ReFloppaClient;
import net.refloppa.modules.Module;

public class BetterMap extends Module
{
    public BetterMap()
    {
        super("Better Map", Category.Dungeons);

        this.setDescription("Shows the entire map early", "and gives special info");

        ReFloppaClient.betterMap = this;
    }
}
