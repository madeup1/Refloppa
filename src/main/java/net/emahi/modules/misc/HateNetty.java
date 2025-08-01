package net.emahi.modules.misc;

import net.emahi.EmahiClient;
import net.emahi.modules.Module;
import net.emahi.settings.impl.EnumSetting;

public class HateNetty extends Module
{
    public EnumSetting<PollingType> pollingType = new EnumSetting<>("Polling Type", PollingType.NonThreaded);
    public HateNetty()
    {
        super("Hate Netty", Category.Misc);

        this.addSetting(pollingType);

        EmahiClient.hateNetty = this;
    }

    public enum PollingType
    {
        Threaded,
        NonThreaded
    }
}
