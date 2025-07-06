package net.emahi.managers;

import net.minecraftforge.common.MinecraftForge;
import net.emahi.modules.Module;
import net.emahi.utils.font.Fonts;
import org.reflections.Reflections;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class ModuleManager {
    public CopyOnWriteArrayList<Module> modules = new CopyOnWriteArrayList<>();

    public ModuleManager()
    {

    }

    public void add(Module... modules)
    {
        this.modules.addAll(Arrays.asList(modules));
    }

    public void init()
    {
        // this.add(new Gui(), new ModuleList(), new AutoI4(), new AutoWardrobe(), new AutoClicker(), new AutoSS(), new BetterMap()/* */);

        Reflections reflections = new Reflections();
        reflections.getSubTypesOf(Module.class).forEach(c -> {
            try
            {
                this.add(c.newInstance());
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        });

        this.modules.forEach(c -> {
            MinecraftForge.EVENT_BUS.register(c);
            c.assign();
        });

        this.modules.sort(Comparator.comparingDouble(module -> Fonts.getPrimary().getStringWidth(module.getName() + " | " + module.getSuffix())));
    }

    public List<Module> getModules()
    {
        return modules;
    }

    public List<Module> getModules(Module.Category category)
    {
        return modules.stream().filter(c -> c.getCategory() == category).collect(Collectors.toList());
    }
}