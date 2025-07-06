package net.emahi.modules.misc;

import net.emahi.EmahiClient;
import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.settings.impl.StringSetting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.Display;

public class CustomTitle extends Module
{
    public BooleanSetting username = new BooleanSetting("Show Name", true);
    public BooleanSetting censorName = new BooleanSetting("Censor Name", true, a -> !username.isEnabled());
    public BooleanSetting showClientName = new BooleanSetting("Show Client Name", true);
    public StringSetting clientName = new StringSetting("Title Name", EmahiClient.NAME, a -> !showClientName.isEnabled());
    public BooleanSetting showVersion = new BooleanSetting("Show Version", true);
    public CustomTitle()
    {
        super("Custom Title", Category.Misc);

        this.setDescription("Minecraft Title Bar");

        this.addSettings(username, censorName, showClientName, showVersion, clientName);

        EmahiClient.customTitle = this;
    }

    private int ticks = 0;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event)
    {
        if (ticks % 200 == 0)
        {
            this.updateBar();
        }

        ticks++;
    }

    public void updateBar()
    {
        StringBuilder title = new StringBuilder();

        if (showClientName.isEnabled())
        {
            title.append(clientName.getValue());
            title.append(" | ");
        }

        if (username.isEnabled())
        {
            String name = EmahiClient.mc.getSession().getUsername();

            if (censorName.isEnabled())
            {
                int len = name.length();
                name = name.substring(0, Math.min(len / 2, 4)) + "*";
            }

            title.append(name);
            title.append(" | ");
        }

        if (showVersion.isEnabled())
        {
            title.append(EmahiClient.VERSION);
            title.append(" | ");
        }

        String n = title.toString();
        n = n.substring(0, n.length() - 3);

        Display.setTitle(n);
    }

    @Override
    public boolean isToggled()
    {
        return true;
    }
}
