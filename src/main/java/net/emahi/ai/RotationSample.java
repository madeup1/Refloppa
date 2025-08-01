package net.emahi.ai;

public class RotationSample {
    public final double currentYaw;
    public final double currentPitch;
    public final double goalYaw;
    public final double goalPitch;
    public final double partialTicks;
    public final double nextYaw;
    public final double nextPitch;

    public RotationSample(double currentYaw, double currentPitch,
                     double goalYaw, double goalPitch,
                     double partialTicks,
                     double nextYaw, double nextPitch) {
        this.currentYaw = currentYaw;
        this.currentPitch = currentPitch;
        this.goalYaw = goalYaw;
        this.goalPitch = goalPitch;
        this.partialTicks = partialTicks;
        this.nextYaw = nextYaw;
        this.nextPitch = nextPitch;
    }
}
