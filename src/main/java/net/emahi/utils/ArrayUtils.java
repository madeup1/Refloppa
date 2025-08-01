package net.emahi.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ArrayUtils
{
    public static <T> void addRange(List<T> list, T... values)
    {
        list.addAll(Arrays.asList(values));
    }
}
