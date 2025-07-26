package net.emahi.modules.floor7.terminals;

import net.emahi.EmahiClient;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.utils.MathUtils;
import net.emahi.utils.MilliTimer;
import net.emahi.utils.PacketUtils;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S2FPacketSetSlot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public abstract class Terminal
{
    private BooleanSetting enabled;
    private int size;
    public static HashMap<Integer, TerminalItem> items = new HashMap<Integer, TerminalItem>();
    private String name;

    public static MilliTimer lastClick;
    private static long nextDelay = -1;
    public static int windowId = -1;
    public static short transactionId = 0;

    public Terminal(String name, int size)
    {
        this.name = name;
        this.enabled = new BooleanSetting(name, false);
        lastClick = new MilliTimer();
        this.size = size;
    }

    public void open()
    {
        init();

        this.onOpen();
    }

    public ArrayList<Map.Entry<Integer, TerminalItem>> getItems()
    {
        return new ArrayList<>(items.entrySet());
    }

    public void click()
    {
        TerminalItem solve = this.solve();

        if (solve == null)
        {
            return;
        }

        transactionId += 1;

        PacketUtils.sendPacket(new C0EPacketClickWindow(windowId, solve.slot, 0, 0, solve.stack, transactionId));
        willClickReject = true;

        EmahiClient.debug("Clicked " + solve.slot + "!");

        lastClick.reset();
        setDelay();
    }

    public void init()
    {
        double extra = EmahiClient.diddyTerms.addDelay.getValue();
        double delay = EmahiClient.diddyTerms.firstClick.getValue();

        nextDelay = (long) (MathUtils.getRandomInRange(extra, 0) + delay);

        lastClick.reset();
    }

    public void setDelay()
    {
        double extra = EmahiClient.diddyTerms.addDelay.getValue();
        double delay = EmahiClient.diddyTerms.delay.getValue();

        nextDelay = (long) (MathUtils.getRandomInRange(extra, 0) + delay);

        lastClick.reset();
    }

    public abstract void onOpen();
    public abstract void onClose();
    public abstract TerminalItem solve();

    public void onItem(S2FPacketSetSlot slot)
    {
        willClickReject = false;
        items.put(slot.func_149173_d(), new TerminalItem(slot.func_149174_e(), slot.func_149173_d()));

        if (items.size() < size)
            return;

        this.open();
    }

    public void onFrame()
    {
        if (lastClick.hasTimePassed(nextDelay))
        {
            this.click();
        }

        // render maybe

    }

    public void close()
    {
        items.clear();

        windowId = 0;
        transactionId = 0;
    }

    public void onWindow(S2DPacketOpenWindow window)
    {
        this.close();

        windowId = window.getWindowId();

        EmahiClient.sendMessage("Opened " + this.name);
    }

    public void render()
    {

    }

    public boolean willClickReject = false;


    public abstract boolean isMatch(String title);
    public BooleanSetting getEnabled()
    {
        return enabled;
    }
}
