package net.emahi.managers;

import net.emahi.themes.ITheme;
import net.emahi.themes.impl.ClassicTheme;

import java.util.ArrayList;
import java.util.List;

public class ThemeManager
{
    private ITheme theme;
    private List<ITheme> themes = new ArrayList<>();
    public ThemeManager()
    {
        this.theme = new ClassicTheme();

        themes.add(new ClassicTheme());
    }

    public ITheme getActiveTheme()
    {
        return theme;
    }
}
