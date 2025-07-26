package net.emahi.utils;

import java.util.function.Consumer;

public class TypeUtils
{
    public static <T> void isType(Object o, Class<T> clz, Consumer<T> consumer)
    {
        if (clz.isInstance(o))
            consumer.accept(clz.cast(o));
    }
}
