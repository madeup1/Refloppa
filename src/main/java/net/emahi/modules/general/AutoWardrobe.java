package net.emahi.modules.general;

import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.emahi.EmahiClient;
import net.emahi.events.GuiEvent;
import net.emahi.events.KeyboardEvent;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.settings.impl.KeybindSetting;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.utils.*;
import net.emahi.utils.font.Fonts;
import org.lwjgl.input.Keyboard;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AutoWardrobe extends Module
{
    private KeybindSetting altKey = new KeybindSetting("Alt Key", Keyboard.KEY_LCONTROL);
    private BooleanSetting hideGui = new BooleanSetting("Hide Gui", false);
    public BooleanSetting instant = new BooleanSetting("Instant Swap", false);
    private BooleanSetting preventSwap = new BooleanSetting("Prevent Naked", true);
    private static BooleanSetting noAlert = new BooleanSetting("No Alert", false);
    private NumberSetting delay = new NumberSetting("Click Delay", 300, 50, 1000, 10, a -> instant.isEnabled());
    private List<WardrobeKeybind> keybinds = new ArrayList<>();
    private static int lastSwap = -1;
    public AutoWardrobe()
    {
        super("Auto Wardrobe", Category.General);

        for (int i = 1; i <= 9; i++)
        {
            keybinds.add(new WardrobeKeybind(i));
        }

        this.setDescription("Automatically swaps wardrobe slots", "from keypresses.");

        this.addSettings("General", delay, altKey, hideGui, instant, preventSwap, noAlert);

        keybinds.forEach(c -> {
            this.addSetting("Keybinds", c.keybind);
        });

        EmahiClient.autoWardrobe = this;
    }

    @Override
    public void onDisable()
    {
        state = WardrobeState.NONE;
        slot = -1;
        nextPage = false;
    }

    private static WardrobeState state = WardrobeState.NONE;
    private static int slot = -1;
    private static boolean nextPage = false;

    public static WardrobeState getState()
    {
        return state;
    }

    public static void openSlot(int slota)
    {
        if (slota > 9)
        {
            nextPage = true;
            slota -= 9;
        }

        slot = slota;
        state = WardrobeState.OPENING;

        PacketUtils.sendPacket(new C01PacketChatMessage("/wd"));
        if (!noAlert.isEnabled())
            EmahiClient.sendMessage("Swapping to slot " + slot);

        lastSwap = slot;

        _instant = EmahiClient.autoWardrobe.instant.isEnabled();
        timer.reset();
        windowId = -1;
    }

    @SubscribeEvent
    public void keyboard(KeyboardEvent event)
    {
        if (!this.isToggled() || EmahiClient.mc.thePlayer == null || EmahiClient.mc.theWorld == null)
            return;

        WardrobeKeybind keybind = keybinds.stream()
                .filter(c -> c.keybind.getKeyCode() == event.getKeyCode() && (!preventSwap.isEnabled() || c.slot != lastSwap))
                .findFirst()
                .orElse(null);

        if (keybind == null)
            return;

        openSlot(keybind.slot + (altKey.isPressed() ? 9 : 0));
    }

    private static boolean _instant = false;
    private static MilliTimer timer = new MilliTimer();
    private static int windowId = -1;

    private static void reset()
    {
        _instant = false;
        state = WardrobeState.NONE;
        slot = -1;
        nextPage = false;
        timer.reset();
    }

    @SubscribeEvent
    public void packet(PacketReceivedEvent event)
    {
        if (!this.isToggled())
            return;

        if (event.packet instanceof S2DPacketOpenWindow && state == WardrobeState.OPENING)
        {
            S2DPacketOpenWindow packet = (S2DPacketOpenWindow) event.packet;

            if (!packet.getWindowTitle().getUnformattedText().startsWith("Wardrobe ("))
                return;
            if (instant.isEnabled() && _instant)
            {
                PacketUtils.sendPacket(new C0EPacketClickWindow(packet.getWindowId(), 35 + slot, 0, 0, null, (short) 1));
                PacketUtils.sendPacket(new C0DPacketCloseWindow(packet.getWindowId()));
                event.setCanceled(true);

                reset();

                return;
            }

            state = WardrobeState.CLICKING;
            timer.reset();

            windowId = packet.getWindowId();
        }
    }

    @SubscribeEvent
    public void renderBack(GuiEvent.DrawBackground event)
    {
        if (!this.isToggled() || state == WardrobeState.NONE || !hideGui.isEnabled())
            return;

        ScaledResolution res = new ScaledResolution(EmahiClient.mc);

        Fonts.tenacityBold30.drawCenteredString(
                ChatUtils.format(
                        String.format(state.state, slot)
                ),
                (float) res.getScaledWidth() / 2,
                ((float) res.getScaledHeight() / 2) + 20,
                Color.GREEN.getRGB());

        event.setCanceled(true);
    }

    @SubscribeEvent
    public void render(RenderGameOverlayEvent event)
    {
        if (this.isToggled() && event.type == RenderGameOverlayEvent.ElementType.HOTBAR)
        {
            if (timer.hasTimePassed(1000) && state == WardrobeState.OPENING)
            {
                EmahiClient.sendMessage("Failed to open wardrobe!");

                reset();
                return;
            }

            if (timer.hasTimePassed((long) delay.getValue()) && state == WardrobeState.CLICKING)
            {
                if (nextPage)
                {
                    short short1 = EmahiClient.mc.thePlayer.openContainer.getNextTransactionID(EmahiClient.mc.thePlayer.inventory);
                    ItemStack stack = EmahiClient.mc.thePlayer.openContainer.getSlot(53).getStack();
                    PacketUtils.sendPacket(new C0EPacketClickWindow(windowId, 53, 0, 0, stack, short1));

                    state = WardrobeState.OPENING;
                    nextPage = false;
                    timer.reset();

                    return;
                }

                short short1 = EmahiClient.mc.thePlayer.openContainer.getNextTransactionID(EmahiClient.mc.thePlayer.inventory);
                ItemStack stack = EmahiClient.mc.thePlayer.openContainer.getSlot(35 + slot).getStack();
                PacketUtils.sendPacket(new C0EPacketClickWindow(windowId, 35 + slot, 0, 0, stack, short1));

                state = WardrobeState.CLOSING;
                timer.reset();
            }
            else if (timer.hasTimePassed((long) delay.getValue()) && state == WardrobeState.CLOSING)
            {
                EmahiClient.mc.thePlayer.closeScreen();
                state = WardrobeState.NONE;
            }
        }
    }

    public static class WardrobeKeybind
    {
        public KeybindSetting keybind;
        public int slot;

        public WardrobeKeybind(int slot)
        {
            this.keybind = new KeybindSetting("Slot " + slot, Keyboard.KEY_NONE);
            this.slot = slot;
        }
    }

    public enum WardrobeState
    {
        NONE(""),
        OPENING("Opening Wardrobe"),
        CLICKING("Clicking Slot [%d]"),
        CLOSING("Closing Wardrobe");

        public String state;
        WardrobeState(String state)
        {
            this.state = state;
        }
    }
}
