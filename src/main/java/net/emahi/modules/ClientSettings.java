package net.emahi.modules;

import net.emahi.settings.Setting;
import net.emahi.settings.impl.BooleanSetting;

import java.util.ArrayList;
import java.util.List;

public class ClientSettings
{
    public static List<Setting> settings = new ArrayList<>();

    public static BooleanSetting hideBlatant = new BooleanSetting("Hide Blatant", true);
    public static BooleanSetting debug = new BooleanSetting("Debug", false);

    static
    {
        settings.add(hideBlatant);
        settings.add(debug);
    }
}
