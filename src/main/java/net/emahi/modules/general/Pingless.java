package net.emahi.modules.general;

import net.emahi.events.PacketReceivedEvent;
import net.emahi.events.PacketSentEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.utils.TypeUtils;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Pingless extends Module
{
    // Etherwarp
    public BooleanSetting etherToggle = new BooleanSetting("Etherwarp", false);


    // etherwarp data
    boolean enoughMana = true;
    boolean soulflow = true;
    boolean updatePosition = true;
    boolean allowAny = false;
    boolean inf7boss = false;

    public EtherwarpState currentState = null;
    public LinkedList<EtherwarpState> sentStates = new LinkedList<>();
    public LinkedList<Long> fails = new LinkedList<>();

    public Pingless()
    {
        super("Pingless", Category.General);

        this.addSettings("Etherwarp", etherToggle);
    }

    @SubscribeEvent
    public void onSend(PacketSentEvent event)
    {
        TypeUtils.isType(event.packet, C08PacketPlayerBlockPlacement.class, (c) -> {
            if (etherToggle.isEnabled())
            {
                
            }
        });
    }

    @SubscribeEvent
    public void onPacket(PacketReceivedEvent event)
    {
        TypeUtils.isType(event.packet, S02PacketChat.class, (c) -> {
            String regex = "(\\d{1,3}(?:,\\d{3})*)/(\\d{1,3}(?:,\\d{3})*)✎";
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
            java.util.regex.Matcher matcher = pattern.matcher(c.getChatComponent().getUnformattedText());

            if (matcher.find()) {
                String manaStr = matcher.group(1).replace(",", "").trim();
                String maxManaStr = matcher.group(2).replace(",", "").trim();

                try {
                    float mana = Float.parseFloat(manaStr);
                    float maxMana = Float.parseFloat(maxManaStr); // You can use this if needed

                    enoughMana = mana >= 150;
                } catch (NumberFormatException e) {
                    System.out.println("Failed to parse mana values.");
                    enoughMana = false;
                }
            } else {
                System.out.println("Mana pattern not found.");
                enoughMana = false;
            }
        });
    }

    public static class EtherwarpState
    {
        public double x;
        public double y;
        public double z;
        public float yaw;
        public float pitch;
        public boolean onGround;

        public EtherwarpState(C03PacketPlayer.C06PacketPlayerPosLook state)
        {
            this.x = state.getPositionX();
            this.y = state.getPositionY();
            this.z = state.getPositionZ();
            this.yaw = state.getYaw();
            this.pitch = state.getPitch();
            this.onGround = state.isOnGround();
        }

        public EtherwarpState(double x, double y, double z, float yaw, float pitch, boolean onGround)
        {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
            this.onGround = onGround;
        }

        public C03PacketPlayer.C06PacketPlayerPosLook toPacket()
        {
            return new C03PacketPlayer.C06PacketPlayerPosLook(x, y, z, yaw, pitch, onGround);
        }
    }
}
