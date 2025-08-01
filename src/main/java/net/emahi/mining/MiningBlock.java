package net.emahi.mining;

import net.emahi.settings.impl.BooleanSetting;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;

public class MiningBlock
{
    public int id;
    public int metadata;
    public BooleanSetting enabled;
    public String name;

    public MiningBlock(int id, String name)
    {
        this(id, 0, name);
    }

    public MiningBlock(int id, int metadata, String name)
    {
        this.id = id;
        this.metadata = metadata;
        this.name = name;

        this.enabled = new BooleanSetting(name, true);
    }

    public boolean test(IBlockState state)
    {
        return Block.getIdFromBlock(state.getBlock()) == id && state.getBlock().getMetaFromState(state) == metadata;
    }

    public BooleanSetting getEnabled()
    {
        return enabled;
    }

    public boolean isEnabled()
    {
        return enabled.isEnabled();
    }
}
