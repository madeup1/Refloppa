package net.refloppa.themes.impl;

import net.refloppa.themes.ITheme;

import java.awt.*;

public class ClassicTheme implements ITheme
{
    private static final Color primaryColor = new Color(25, 25, 25);
    private static final Color secondaryColor = Color.WHITE.darker().darker();
    @Override
    public Color getPrimaryColor()
    {
        return primaryColor;
    }

    @Override
    public Color getSecondaryColor()
    {
        return secondaryColor;
    }

    @Override
    public Color getSecondaryColor(int index)
    {
        return secondaryColor;
    }
}
