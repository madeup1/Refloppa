package net.refloppa.settings.impl;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import net.refloppa.settings.Setting;

import java.util.function.Predicate;

public class TextBlockSetting extends Setting
{
    private final String[] description;

    public TextBlockSetting(String... description)
    {
        super("", null);

        this.description = description;
    }

    public TextBlockSetting(Predicate<Boolean> predicate, String... description)
    {
        super("", predicate);

        this.description = description;
    }

    public String[] getDescription()
    {
        return description;
    }

    public int length()
    {
        return description.length;
    }
}
