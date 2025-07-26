package net.emahi.modules.floor7;

import net.emahi.EmahiClient;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.modules.Module;
import net.emahi.modules.floor7.terminals.Terminal;
import net.emahi.modules.floor7.terminals.impl.RubixTerminal;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.utils.TypeUtils;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

public class DiddyTerms extends Module
{
    public NumberSetting firstClick = new NumberSetting("First Click", 400, 200, 500, 5);
    public NumberSetting delay = new NumberSetting("Delay", 111, 20, 500, 5);
    public NumberSetting addDelay = new NumberSetting("Additional", 0, 0, 100, 5);
    public BooleanSetting walkTerms = new BooleanSetting("Walk Terms", true);
    public BooleanSetting forcep3 = new BooleanSetting("Force P3", false);

    public List<Terminal> terminals = new ArrayList<>();

    public Terminal active = null;

    public DiddyTerms()
    {
        super("Diddy Terms", Category.Floor7);

        this.addSettings("General", forcep3);
        this.addSettings("Delay", firstClick, delay, addDelay);
        this.addSettings("Walk", walkTerms);

        terminals.add(new RubixTerminal());

        for (Terminal term : terminals)
            this.addSetting("Toggles", term.getEnabled());

        EmahiClient.diddyTerms = this;
    }

    @SubscribeEvent
    public void onSend(PacketReceivedEvent event)
    {
        if (!this.isToggled())
            return;

        TypeUtils.isType(event.packet, C0DPacketCloseWindow.class, (c) -> {
            if (active == null)
                return;

            active.close();
            active = null;
        });
    }

    @SubscribeEvent
    public void render(RenderGameOverlayEvent event)
    {
        if (event.type == RenderGameOverlayEvent.ElementType.HOTBAR && active != null && this.isToggled())
        {
            active.onFrame();

            if (active == null)
                return;

            active.render();
        }
    }

    @SubscribeEvent
    public void onPacket(PacketReceivedEvent event)
    {
        if (!this.isToggled())
            return;


        TypeUtils.isType(event.packet, S2FPacketSetSlot.class, (c) -> {
            if (active == null)
                return;

            active.onItem(c);
        });

        TypeUtils.isType(event.packet, S2DPacketOpenWindow.class, (c) -> {

            if (active != null)
            {
                if (active.isMatch(c.getWindowTitle().getUnformattedText()))
                    return;

                active = null;
            }

            active = terminals.stream()
                    .filter(t -> t.isMatch(c.getWindowTitle().getUnformattedText()))
                    .findFirst()
                    .orElse(null);

            if (active == null)
            {
                EmahiClient.debug("Failed to find term!");
                return;
            }

            active.onWindow(c);
        });

        TypeUtils.isType(event.packet, S2EPacketCloseWindow.class, (c) -> {
            if (active == null)
                return;

            active.close();

            active = null;
        });
    }
}
