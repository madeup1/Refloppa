package net.emahi.pathing.pathfinder;

import net.minecraft.util.Vec3;
import net.emahi.pathing.node.PathingNode;

import java.util.LinkedList;

public interface IPathfinder
{
    LinkedList<PathingNode> compute(Vec3 start, Vec3 end, int depth);

    /*public static final IPathfinder ASTAR = (start, end, depth) -> {
        LinkedList<PathingNode> nodes = new LinkedList<>();

        PathingNode endNode = new
    }*/
}
