package net.emahi.modules.floor7;

import net.emahi.EmahiClient;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.KeybindSetting;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.utils.ChatUtils;
import net.emahi.utils.PlayerUtils;
import net.emahi.utils.font.Fonts;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

import java.awt.*;

import static net.emahi.EmahiClient.mc;

public class LavaClip extends Module
{
    public NumberSetting clipDistance = new NumberSetting("Distance", 15, 0, 50, 1);
    public KeybindSetting clipKey = new KeybindSetting("Key", Keyboard.KEY_NONE);

    public LavaClip()
    {
        super("Lava Clip", Category.Floor7);

        this.addSettings(clipDistance, clipKey);
    }

    private boolean lavaClipping = false;
    private boolean veloCancelled = false;
    private Double adjustedDistance = null; // nullable like Kotlin's Double?

    private boolean wasKeyPressed = false;

    @SubscribeEvent
    public void frame(RenderWorldLastEvent event)
    {
        if (mc.currentScreen != null && !this.isToggled())
            return;

        boolean isPressed = clipKey.isPressed();

        if (isPressed && !wasKeyPressed)
        {
            // Key was just pressed this frame
            this.lavaClipToggle(clipDistance.getValue(), false);
        }
        else if (!isPressed)
        {

        }

        wasKeyPressed = isPressed;  // update previous state for next frame
    }


    public void lavaClipToggle(double distance, boolean onlyToggle) {
        lavaClipping = !lavaClipping;
        veloCancelled = !lavaClipping && !onlyToggle;
        if (!veloCancelled) {
            adjustedDistance = distance;
        }
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (mc.thePlayer == null || !isInLava(mc.thePlayer) || !lavaClipping) return;

        lavaClipping = false;

        if (adjustedDistance == null || adjustedDistance == 0.0) {
            adjustedDistance = findDistanceToAirBlocksLegacy();
        }

        if (adjustedDistance != null) {
            relativeClip(0.0, -Math.abs(adjustedDistance), 0.0);
        } else {
            veloCancelled = true;
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        GuiIngame gui = mc.ingameGUI;
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR || !lavaClipping || gui == null) return;

        String text = (adjustedDistance == null || adjustedDistance == 0.0)
                ? "Lava clipping"
                : "Lava clipping " + adjustedDistance;
        renderText(text);
    }

    @SubscribeEvent
    public void onPacket(PacketReceivedEvent event) {
        if (veloCancelled) return;

        Packet<?> packet = event.packet;
        if (!(packet instanceof S12PacketEntityVelocity)) return;

        S12PacketEntityVelocity vel = (S12PacketEntityVelocity) packet;
        if (vel.getEntityID() != mc.thePlayer.getEntityId()) return;

        if (vel.getMotionY() == 28000) {
            event.setCanceled(true);
            veloCancelled = true;
        }
    }

    /* ------------------------- helpers / stubs ------------------------- */

    private boolean isInLava(Entity entity) {
        try {
            return entity.isInLava();
        } catch (Throwable t) {
            // fallback for older mappings where it's a field
            try {
                return (boolean) entity.getClass().getField("isInLava").get(entity);
            } catch (Exception ignored) {
                return false;
            }
        }
    }

    public Double findDistanceToAirBlocksLegacy() {
        World world = mc.theWorld;
        if (mc.thePlayer == null || world == null) return null;

        BlockPos startPos = PlayerUtils.getPlayerBlockPos();
        int airCount = 0;

        // Loop from startPos.y down to 0, counting distance as index
        int startY = startPos.getY();
        for (int y = startY, distance = 0; y >= 0; y--, distance++) {
            BlockPos pos = new BlockPos(startPos.getX(), y, startPos.getZ());
            Block block = world.getBlockState(pos).getBlock();

            if (block instanceof BlockAir) {
                airCount++;
                if (airCount == 2) {
                    return (double)(distance * -1) - 1.0;
                }
            } else {
                airCount = 0;
            }
        }
        return null;
    }

    private void relativeClip(double x, double y, double z) {
        EmahiClient.debug("Clipping");

        double posX = mc.thePlayer.posX + x;
        double posY = mc.thePlayer.posY + y;
        double posZ = mc.thePlayer.posZ + z;

        mc.thePlayer.setPosition(posX, posY, posZ);
    }

    private void renderText(String s) {
        ScaledResolution res = new ScaledResolution(mc);
        Fonts.tenacityBold30.drawCenteredString(
                ChatUtils.format(
                        "Lava Clipping"
                ),
                (float) res.getScaledWidth() / 2,
                ((float) res.getScaledHeight() / 2) + 20,
                Color.GREEN.getRGB());
    }
}
