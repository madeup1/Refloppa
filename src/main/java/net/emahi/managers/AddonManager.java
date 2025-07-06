package net.emahi.managers;

import net.emahi.addons.EmahiAddon;
import org.reflections.Reflections;

import java.util.concurrent.CopyOnWriteArrayList;

public class AddonManager
{
    private CopyOnWriteArrayList<EmahiAddon> addons = new CopyOnWriteArrayList<>();

    public AddonManager()
    {

    }

    public void init()
    {
        Reflections reflections = new Reflections();

        reflections.getSubTypesOf(EmahiAddon.class)
                .forEach(c -> {
                    try
                    {
                        addons.add(c.newInstance());
                    } catch (Exception e)
                    {
                        System.out.println("Error initializing " + c.getSimpleName());
                        e.printStackTrace();
                    }
                });

        addons.forEach(EmahiAddon::init);
    }
}
