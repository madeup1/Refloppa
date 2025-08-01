package net.emahi.managers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PerformanceManager
{
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4);

    public static void post(Runnable runnable)
    {
        EXECUTOR.submit(runnable);
    }
}
