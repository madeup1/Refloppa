package net.refloppa.managers;

import net.refloppa.addons.RefloppaAddon;
import org.reflections.Reflections;

import java.util.concurrent.CopyOnWriteArrayList;

public class AddonManager
{
    private CopyOnWriteArrayList<RefloppaAddon> addons = new CopyOnWriteArrayList<>();

    public AddonManager()
    {

    }

    public void init()
    {
        Reflections reflections = new Reflections();

        reflections.getSubTypesOf(RefloppaAddon.class)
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

        addons.forEach(RefloppaAddon::init);
    }
}
