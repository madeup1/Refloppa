package net.refloppa.managers;

import net.refloppa.themes.ITheme;
import net.refloppa.themes.impl.ClassicTheme;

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
