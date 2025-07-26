package net.emahi.modules.floor7.terminals;

import net.minecraft.item.ItemStack;

public class TerminalItem
{
    public ItemStack stack;
    public int slot;

    public TerminalItem(ItemStack stack, int slot)
    {
        this.stack = stack;
        this.slot = slot;
    }
}
