package net.refloppa.utils;

public class Rotation
{
    public float yaw;
    public float pitch;

    public Rotation(float yaw, float pitch)
    {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public Rotation addRotation(Rotation rot)
    {
        return new Rotation(rot.yaw + yaw, rot.pitch + pitch);
    }

    public void add(float yaw, float pitch)
    {
        this.yaw += yaw;
        this.pitch += pitch;
    }

    public Rotation subRotation(Rotation rot)
    {
        return new Rotation(yaw - rot.yaw, pitch - rot.pitch);
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof Rotation)
        {
            Rotation rot = (Rotation) obj;
            return rot.yaw == yaw && rot.pitch == pitch;
        }

        return false;
    }
}
