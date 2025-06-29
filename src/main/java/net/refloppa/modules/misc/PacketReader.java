package net.refloppa.modules.misc;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.*;
import net.refloppa.modules.Module;
import org.reflections.Reflections;

import java.util.ArrayList;

public class PacketReader extends Module
{
    public PacketReader()
    {
        super("Packet Reader", Category.Misc);
    }
}
