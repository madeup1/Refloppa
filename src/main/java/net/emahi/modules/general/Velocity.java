package net.emahi.modules.general;

import net.emahi.EmahiClient;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.events.PacketSentEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.utils.MilliTimer;
import net.emahi.utils.SkyblockUtils;
import net.emahi.utils.TypeUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.reflect.Field;
import java.util.Random;

import static net.emahi.EmahiClient.mc;

public class Velocity extends Module
{
    public NumberSetting chance = new NumberSetting("Chance", 100, 1, 100, 1);
    public Velocity()
    {
        super("Velocity", Category.General);

        this.addSettings("General", chance);
        this.addSettings("Jerry", jerry.getToggle(), jerry.getX(), jerry.getY(), jerry.getZ());
    }

    // jerry data
    public VelocityVec3 jerry = new VelocityVec3("Jerry", 1, 1, 1);
    public MilliTimer lastJerry = new MilliTimer();

    public Random random = new Random();

    @SubscribeEvent
    public void packetRecv(PacketReceivedEvent event)
    {
        if (!this.isToggled())
            return;

        TypeUtils.isType(event.packet, S12PacketEntityVelocity.class, (c) -> {
            if (c.getEntityID() != mc.thePlayer.getEntityId()) return;
            // if (chance.getValue() != 100 && random.nextFloat() * 100 >= chance.getValue()) return;

            EmahiClient.debug("nerd info velo:\n " + "motionY: " + c.getMotionY() + "\n " + lastJerry.getTimePassed());

            if (jerry.getToggle().isEnabled()
                    && !lastJerry.hasTimePassed(1000)
                    && c.getMotionY() == 4800)
            {
                // jerry code
                handleVelocity(c, jerry.getX().getValue(), jerry.getY().getValue(), jerry.getZ().getValue());

                EmahiClient.debug("modified jerry");
            }
        });
    }

    public void handleVelocity(S12PacketEntityVelocity velo, double xMulti, double yMulti, double zMulti)
    {
        // motionX, motionY, motionZ;

        try
        {
            setField(velo, velo.getClass().getDeclaredField("field_149415_b"), velo.getMotionX(), xMulti);
            setField(velo, velo.getClass().getDeclaredField("field_149416_c"), velo.getMotionY(), yMulti);
            setField(velo, velo.getClass().getDeclaredField("field_149414_d"), velo.getMotionZ(), zMulti);
        }
        catch (NoSuchFieldException e)
        {
            throw new RuntimeException(e);
        }
    }

    private void setField(Object obj, Field field, double original, double value)
    {
        field.setAccessible(true);

        try
        {
            field.set(obj, (int) (original * value));
        }
        catch (IllegalAccessException e)
        {
            throw new RuntimeException(e);
        }
    }

    @SubscribeEvent
    public void packetSend(PacketSentEvent event)
    {
        TypeUtils.isType(event.packet, C08PacketPlayerBlockPlacement.class, (c) -> {
            ItemStack stack = c.getStack();

            String id = SkyblockUtils.getSkyblockId(stack);

            if (stack != null && "JERRY_STAFF".equals(id))
                lastJerry.reset();

            EmahiClient.debug("Clicked " + id);
        });
    }

    public static class VelocityVec3
    {
        public NumberSetting x;
        public NumberSetting y;
        public NumberSetting z;
        public BooleanSetting toggle = new BooleanSetting("Enabled", false);
        public VelocityVec3(String name, double x, double y, double z)
        {
            this.x = new NumberSetting("X", x, 0, 3, 0.02);
            this.y = new NumberSetting("Y", y, 0, 3, 0.02);
            this.z = new NumberSetting("Z", z, 0, 3, 0.02);
        }

        public BooleanSetting getToggle()
        {
            return toggle;
        }

        public NumberSetting getX()
        {
            return x;
        }

        public NumberSetting getY()
        {
            return y;
        }

        public NumberSetting getZ()
        {
            return z;
        }
    }
}
