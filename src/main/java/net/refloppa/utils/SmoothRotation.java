package net.refloppa.utils;

import net.minecraft.util.MathHelper;

public class SmoothRotation
{
    public Rotation start;
    public Rotation end;
    public long startTime;
    public long duration;

    public SmoothRotation(Rotation start, Rotation end, long startTime, long time)
    {
        this.start = start;
        this.end = end;
        this.startTime = startTime;
        this.duration = time;
    }

    public SmoothRotation(Rotation start, Rotation end, float maxSpeed)
    {
        this.start = start;
        this.end = end;
        this.startTime = System.currentTimeMillis();
        this.duration = this.findDurationSpeed(maxSpeed);

        System.out.println("Duration Speed is " + this.duration);
    }

    private long findDurationSpeed(float speed)
    {
        float yDiff = Math.abs(MathHelper.wrapAngleTo180_float(end.yaw - start.yaw));
        float pDiff = Math.abs(end.pitch - start.pitch);

        return (long) Math.max((yDiff / speed), (pDiff / speed));
    }

    public Rotation interpolate()
    {
        float yDiff = MathHelper.wrapAngleTo180_float(end.yaw - start.yaw);
        float pDiff = end.pitch - start.pitch;

        long currentTime = System.currentTimeMillis();
        float progress = Math.min(1.0f, (float) (currentTime - startTime) / duration);

        if (progress == 1.0f || duration == 0.0f)
        {
            return new Rotation(start.yaw + yDiff, start.pitch + pDiff);
        }

        Rotation rotation = new Rotation(start.yaw + yDiff * progress, start.pitch + pDiff * progress);

        return rotation;
    }

    public boolean isDone()
    {
        return Math.min(1.0f, (float) (System.currentTimeMillis() - startTime) / duration) == 1.0f;
    }
}
