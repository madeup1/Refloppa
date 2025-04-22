package net.refloppa.modules.combat;

import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.refloppa.ReFloppaClient;
import net.refloppa.modules.Module;
import net.refloppa.settings.impl.ModeSetting;
import net.refloppa.settings.impl.NumberSetting;
import net.refloppa.utils.MathUtils;
import net.refloppa.utils.MilliTimer;
import net.refloppa.utils.PlayerUtils;

public class AutoClicker extends Module
{
    public static final NumberSetting maxCps;
    public static final NumberSetting minCps;
    public static final ModeSetting mode;
    private MilliTimer timer;
    private double nextDelay;

    public AutoClicker() {
        super("Auto Clicker", Category.Combat);
        this.timer = new MilliTimer();
        this.nextDelay = 10.0;

        this.setDescription("Automatically left clicks for you.");

        this.addSettings(AutoClicker.minCps, AutoClicker.maxCps, AutoClicker.mode);
    }

    @Override
    public String suffix()
    {
        return minCps.getValue() + " - " + maxCps.getValue();
    }

    @SubscribeEvent
    public void onTick(final RenderWorldLastEvent event) {
        if (this.isToggled() && ReFloppaClient.mc.thePlayer != null && this.isPressed() && !ReFloppaClient.mc.thePlayer.isUsingItem() && ReFloppaClient.mc.currentScreen == null && this.timer.hasTimePassed((long)(1000.0 / this.nextDelay))) {
            this.timer.reset();
            this.nextDelay = MathUtils.getRandomInRange(AutoClicker.maxCps.getValue(), AutoClicker.minCps.getValue());
            PlayerUtils.leftClick();
        }
    }

    @Override
    public boolean isPressed() {
        final String selected = AutoClicker.mode.getSelected();
        switch (selected) {
            case "Toggle": {
                return this.isToggled();
            }
            default: {
                return ReFloppaClient.mc.gameSettings.keyBindAttack.isKeyDown();
            }
        }
    }

    static {
        maxCps = new NumberSetting("Max CPS", 12.0, 1.0, 20.0, 1.0) {
            @Override
            public void setValue(final double value) {
                super.setValue(value);
                AutoClicker.minCps.setMax(AutoClicker.maxCps.getValue());
                if (AutoClicker.minCps.getValue() > AutoClicker.minCps.getMax()) {
                    AutoClicker.minCps.setValue(AutoClicker.minCps.getMin());
                }
            }
        };
        minCps = new NumberSetting("Min CPS", 10.0, 1.0, 20.0, 1.0) {
            @Override
            public void setValue(final double value) {
                super.setValue(value);
                AutoClicker.maxCps.setMin(AutoClicker.minCps.getValue());
                if (AutoClicker.maxCps.getValue() < AutoClicker.maxCps.getMin()) {
                    AutoClicker.maxCps.setValue(AutoClicker.maxCps.getMin());
                }
            }
        };

        mode = new ModeSetting("Mode", "Attack held", new String[] { "Toggle", "Attack held" });
    }
}
