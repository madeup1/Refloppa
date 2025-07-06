package net.emahi.modules.misc;

import net.emahi.EmahiClient;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.events.ServerTickEvent;
import net.emahi.modules.Module;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AutoHarp extends Module
{

    public AutoHarp()
    {
        super("Auto Harp", Category.Misc);
    }

    private int lastHash = 0;

    @SubscribeEvent
    public void onServerTick(ServerTickEvent event)
    {
        if (!isToggled() || EmahiClient.mc.thePlayer == null)
            return;

        if (EmahiClient.mc.thePlayer.openContainer == null)
            return;

        if (!(EmahiClient.mc.thePlayer.openContainer instanceof ContainerChest))
            return;

        ContainerChest chest = (ContainerChest) EmahiClient.mc.thePlayer.openContainer;

        String name = chest.getLowerChestInventory().getDisplayName().getUnformattedText();
        if (!name.startsWith("Harp -") || chest.inventorySlots.size() < 54) return;
        StringBuilder builder = new StringBuilder();

        chest.inventorySlots.stream()
                .filter(c -> c != null && c.getStack() != null && c.getStack().hasDisplayName())
                .forEach(c -> builder.append(c.getStack().getDisplayName()));

        int hash = builder.toString().hashCode();

        if (hash == lastHash)
            return;

        lastHash = hash;
        for (int i = 0; i < 7; i++)
        {
            Slot slot = chest.inventorySlots.get(37 + i);

            if (slot.getStack() != null && slot.getStack().getItem() instanceof ItemBlock)
            {
                Block block = ((ItemBlock) slot.getStack().getItem()).getBlock();

                if (block == Blocks.quartz_block)
                {
                    EmahiClient.mc.playerController.windowClick(chest.windowId, slot.slotNumber, 2, 3, EmahiClient.mc.thePlayer);
                }
            }
        }
    }
}
