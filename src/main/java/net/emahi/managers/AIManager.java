package net.emahi.managers;

import net.emahi.EmahiClient;
import net.emahi.ai.RotationSample;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedList;

public class AIManager
{
    public static PrintWriter writer;
    public static boolean headerWritten = false;
    public static void init()
    {
        File file = new File(EmahiClient.mc.mcDataDir + "/config/rots.arff");
        try
        {
            writer = new PrintWriter(new FileWriter(file, false), true);
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }

        MinecraftForge.EVENT_BUS.register(new AIManager());
    }

    float prevYaw = 0; float prevPitch = 0;
    private boolean recorded = false;

    @SubscribeEvent
    public void saveData(RenderWorldLastEvent event)
    {
        if (!recorded)
        {
            prevYaw = EmahiClient.mc.thePlayer.rotationYaw;
            prevPitch = EmahiClient.mc.thePlayer.rotationPitch;
            recorded = true;
            return;
        }

        writeData(
                EmahiClient.mc.thePlayer.rotationYaw,
                EmahiClient.mc.thePlayer.rotationPitch,
                prevYaw, prevPitch, event.partialTicks
        );

        prevYaw = EmahiClient.mc.thePlayer.rotationYaw;
        prevPitch = EmahiClient.mc.thePlayer.rotationPitch;
    }

    public void writeHeader() {
        if (headerWritten) return;

        writer.println("@relation rotation");
        writer.println();
        writer.println("@attribute currentYaw   numeric");
        writer.println("@attribute currentPitch numeric");
        writer.println("@attribute prevYaw      numeric");
        writer.println("@attribute prevPitch    numeric");
        writer.println("@attribute partialTicks numeric");
        writer.println();
        writer.println("@data");

        headerWritten = true;
    }

    public void writeData(double currentYaw, double currentPitch, double prevYaw, double prevPitch, double partialTicks) {
        if (!headerWritten) {
            writeHeader();
        }
        writer.printf(java.util.Locale.US,
                "%.6f,%.6f,%.6f,%.6f,%.6f\n",
                currentYaw, currentPitch,
                prevYaw, prevPitch,
                partialTicks);
        writer.flush(); // Flush for immediate write, remove for perf if needed
    }
}
