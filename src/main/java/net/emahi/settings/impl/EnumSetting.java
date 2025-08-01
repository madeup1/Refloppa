package net.emahi.settings.impl;

import net.emahi.settings.Setting;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.function.Predicate;

public class EnumSetting<T extends Enum<?>> extends Setting
{
    private T value;
    private int index;
    private T[] values;

    public EnumSetting(String name, T defaultValue)
    {
        this(name, defaultValue, null);
    }

    @SuppressWarnings("unchecked")
    public EnumSetting(String name, T defaultValue, Predicate<Boolean> isHidden)
    {
        super(name, isHidden);
        value = defaultValue;

        values = (T[]) value.getDeclaringClass().getEnumConstants();

        index = 0;
        for (int i = 0; i < values.length && value != values[i]; i++)
            index++;
    }

    public void fromString(@NotNull String value)
    {
        for (T val : values)
        {
            if (value.equals(val.name()))
                this.value = val;
        }
    }

    public T getValue()
    {
        return value;
    }

    public void setValue(T value)
    {
        this.value = value;
    }

    public T getFromIndex()
    {
        return this.values[this.getIndex()];
    }

    public int getIndex()
    {
        return Math.abs(this.index % this.values.length);
    }

    public void cycle(final int key) {
        this.index += (key == 0 ? 1 : -1);

        value = this.getFromIndex();
    }

    public boolean is(T value)
    {
        return this.value == value;
    }
}
