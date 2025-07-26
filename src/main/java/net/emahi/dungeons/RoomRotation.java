package net.emahi.dungeons;

public enum RoomRotation
{
    NORTH(15, 15),
    SOUTH(-15, -15),
    WEST(15, -15),
    EAST(-15, 15),
    NONE(0, 0);

    private int x;
    private int z;
    RoomRotation(int x, int z)
    {
        this.x = x;
        this.z = z;
    }
    
    public int getX()
    {
        return x;
    }

    public int getZ()
    {
        return z;
    }
}
