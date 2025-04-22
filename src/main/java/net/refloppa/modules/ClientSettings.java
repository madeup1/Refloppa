package net.refloppa.modules;

import net.refloppa.settings.Setting;
import net.refloppa.settings.impl.BooleanSetting;

import java.util.ArrayList;
import java.util.List;

public class ClientSettings
{
    public static List<Setting> settings = new ArrayList<>();

    public static BooleanSetting hideBlatant = new BooleanSetting("Hide Blatant", true);

    static
    {
        settings.add(hideBlatant);
    }
}
