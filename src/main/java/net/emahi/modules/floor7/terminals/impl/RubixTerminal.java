package net.emahi.modules.floor7.terminals.impl;

import net.emahi.EmahiClient;
import net.emahi.modules.floor7.terminals.Terminal;
import net.emahi.modules.floor7.terminals.TerminalItem;
import net.emahi.utils.PacketUtils;
import net.minecraft.inventory.Slot;
import net.minecraft.network.play.client.C0EPacketClickWindow;

import java.util.*;
import java.util.stream.Collectors;

public class RubixTerminal extends Terminal
{
    public RubixTerminal()
    {
        super("Rubix", 45);
    }

    @Override
    public void onOpen()
    {

    }

    @Override
    public void onClose()
    {

    }

    private boolean first = true;
    private int desiredColor = 1;

    @Override
    public void click()
    {
        TerminalItem solve = this.solve();

        if (solve == null)
        {
            return;
        }

        transactionId += 1;

        PacketUtils.sendPacket(new C0EPacketClickWindow(windowId, solve.slot, direction == ClickDirection.LEFT ? 0 : 1, 0, solve.stack, transactionId));

        setDelay();
    }

    @Override
    public TerminalItem solve()
    {
        if (first)
        {
            first = false;
            LinkedList<Integer> colors = new LinkedList<>();
            this.getItems()
                    .stream()
                    .filter((s) -> s.getValue().stack != null && isSlot(s.getKey()))
                    .forEach(c ->
                    {
                        int color = this.colorToInt(c.getValue().stack.getItemDamage());

                        colors.addLast(color);
                    });

            int totalClicks = 999;
            ClickResult[] clicks = new ClickResult[9];

            for (int color = 1; color < 6; color++)
            {
                int click = 0;
                ClickResult[] clicksLocal = new ClickResult[9];
                int count = 0;
                for (int color1 : colors)
                {
                    ClickResult result = this.clicksToColor(color1, color);

                    if (result == null)
                        continue;

                    click += result.clicks;
                    clicksLocal[count] = result;

                    count++;
                }

                if (click < totalClicks)
                {
                    totalClicks = click;
                    clicks = clicksLocal;
                    desiredColor = color;
                }
            }

            EmahiClient.debug("Clicks lowest is " + totalClicks);
        }

        List<TerminalItem> slots = this.getItems()
                .stream()
                .filter(
                        c -> c.getValue().stack != null
                                && isSlot(c.getKey())
                                && colorToInt(c.getValue().stack.getItemDamage()) != desiredColor
                )
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());

        if (slots.isEmpty())
        {
            return null;
        }

        for (TerminalItem slot : slots)
        {
            ClickResult result = clicksToColor(colorToInt(slot.stack.getItemDamage()), desiredColor);
            direction = result.direction;

            return slot;
        }

        return null;
    }

    private ClickDirection direction = ClickDirection.RIGHT;
    private static HashMap<Integer, Integer> colorMap = new HashMap<>();

    static
    {
        colorMap.put(13, 1);
        colorMap.put(11, 2);
        colorMap.put(14, 3);
        colorMap.put(1, 4);
        colorMap.put(4, 5);
    }

    public boolean isSlot(int slotNum)
    {
        return (slotNum >= 12 && slotNum <= 14) || (slotNum >= 21 && slotNum <= 23) || (slotNum >= 30 && slotNum <= 32);
    }

    public int colorToInt(int damage)
    {
        return colorMap.get(damage);
    }

    public ClickResult clicksToColor(int colorOriginal, int colorDesired)
    {
        if (colorOriginal == colorDesired)
            return new ClickResult(0, ClickDirection.LEFT);

        int originalL = colorOriginal;
        int originalR = colorOriginal;
        int clicks = 0;

        for (int i = 0; i < 5; i++)
        {
            originalL++;
            originalR--;
            clicks++;

            if (originalL > 5)
            {
                originalL = 1;
            }

            if (originalR < 1)
            {
                originalR = 5;
            }

            if (originalL == colorDesired)
            {
                return new ClickResult(clicks, ClickDirection.LEFT);
            }
            else if (originalR == colorDesired)
            {
                return new ClickResult(clicks, ClickDirection.RIGHT);
            }
        }

        return new ClickResult(0, ClickDirection.LEFT);
    }

    public class ClickResult
    {
        int clicks;
        ClickDirection direction;

        public ClickResult(int clicks, ClickDirection direction)
        {
            this.clicks = clicks;
            this.direction = direction;
        }
    }

    public enum ClickDirection
    {
        LEFT,
        RIGHT
    }



    @Override
    public boolean isMatch(String title)
    {
        return title.matches("^Change all to same color!$");
    }
}
