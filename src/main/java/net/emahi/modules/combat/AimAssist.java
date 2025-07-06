package net.emahi.modules.combat;

import net.emahi.EmahiClient;
import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.settings.impl.ModeSetting;
import net.emahi.settings.impl.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Comparator;

import static net.emahi.EmahiClient.mc;

public class AimAssist extends Module
{
    public NumberSetting aimSpeed = new NumberSetting("Aim Speed", 0.5, 0.1, 5, 0.1);
    public NumberSetting fov = new NumberSetting("FOV", 60, 10, 180, 2);
    public NumberSetting range = new NumberSetting("Range", 5, 1, 20, 0.5);

    public BooleanSetting visibleOnly = new BooleanSetting("Only Visible", true);
    public BooleanSetting players = new BooleanSetting("Players", false);
    public BooleanSetting entities = new BooleanSetting("Entities", true);
    public BooleanSetting assistPitch = new BooleanSetting("Assist Pitch", false);
    public ModeSetting assistPitchCase = new ModeSetting("Assist Pitch Case", a -> !assistPitch.isEnabled(), "Not In Hitbox", "Not In Hitbox", "Always");
    public BooleanSetting assistYaw = new BooleanSetting("Assist Yaw", true);
    public ModeSetting assistYawCase = new ModeSetting("Assist Yaw Case", a -> !assistYaw.isEnabled(), "Not In Hitbox", "Not In Hitbox", "Always");

    public AimAssist()
    {
        super("Aim Assist", Category.Combat);

        this.setDescription("This is goog aim assist", "use i happy (:smile:)");

        this.addSettings("General", visibleOnly, players, entities, assistPitch, assistYaw, assistPitchCase, assistYawCase);
        this.addSettings("Rotations", aimSpeed, fov, range);
    }

    private boolean isValidTarget(Entity entity) {
        if (entity == null) return false;
        if (entity == mc.thePlayer) return false;

        // Skip ArmorStands and similar
        if (entity instanceof EntityArmorStand) return false;

        // Skip entities with no collision (ghost NPCs, some fakes)
        if (entity.noClip || !entity.canBeCollidedWith()) return false;

        // Skip entities that are fully invisible
        if (entity.isInvisible() && !(entity instanceof EntityPlayer)) return false;

        // Skip fake entities (zero max health or dead)
        if (entity instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) entity;

            if (living.getHealth() <= 0 || living.getMaxHealth() <= 0) return false;

            // Optional: skip entities that haven't been hurt recently
            // if (living.hurtResistantTime == 0) return false;
        }

        return true;
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent event)
    {
        if (!isToggled() || mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null)
            return;

        if (!mc.gameSettings.keyBindAttack.isKeyDown())
            return;

        double distance = range.getValue() * range.getValue();

        EntityLivingBase entity = null;
        float smallestAngle = Float.MAX_VALUE;

        for (Entity ent : mc.theWorld.loadedEntityList)
        {
            if (!(ent instanceof EntityLivingBase))
                continue;

            EntityLivingBase target = (EntityLivingBase) ent;

            if (target == mc.thePlayer
                    || target.isDead
                    || mc.thePlayer.getDistanceSqToEntity(target) > distance
                    || !mc.thePlayer.canEntityBeSeen(target)
                    || target.deathTime > 0
                    || (target instanceof EntityPlayer && !players.isEnabled())
                    || (!(target instanceof EntityPlayer) && !entities.isEnabled()
                    || !isValidTarget(target))
            )
                continue;


            float[] neededRotations = getRotationsNeeded(mc.thePlayer, target);
            float yawDiff = getAngleDifference(mc.thePlayer.rotationYaw, neededRotations[0]);
            float pitchDiff = getAngleDifference(mc.thePlayer.rotationPitch, neededRotations[1]);

// FOV check
            if (yawDiff > fov.getValue() / 2.0f || pitchDiff > fov.getValue() / 2.0f) continue;

            float angleDiff = yawDiff + pitchDiff;

            if (angleDiff < smallestAngle) {
                smallestAngle = angleDiff;
                entity = target;
            }
        }

        if (entity == null)
        {
            return;
        }

        float[] rotations = getRotationsNeeded(mc.thePlayer, entity);
        if (assistYaw.isEnabled())
        {
            if (isInHitbox(mc.thePlayer, entity, (float) range.getValue()))
            {
                if (assistYawCase.is("Always"))
                    mc.thePlayer.rotationYaw += getDelta(mc.thePlayer.rotationYaw, rotations[0], (float) aimSpeed.getValue());
            }
            else
            {
                mc.thePlayer.rotationYaw += getDelta(mc.thePlayer.rotationYaw, rotations[0], (float) aimSpeed.getValue());
            }
        }

        if (assistPitch.isEnabled())
        {
            if (isInHitbox(mc.thePlayer, entity, (float) range.getValue()))
            {
                if (assistPitchCase.is("Always"))
                    mc.thePlayer.rotationPitch += getDelta(mc.thePlayer.rotationPitch, rotations[1], (float)aimSpeed.getValue());
            }
            else
            {
                mc.thePlayer.rotationPitch += getDelta(mc.thePlayer.rotationPitch, rotations[1], (float)aimSpeed.getValue());
            }
        }
    }

    private boolean isInHitbox(EntityPlayer player, Entity target, float maxDistance) {
        // Get the player's eye position and where they are looking
        Vec3 eyePos = player.getPositionEyes(1.0f);
        Vec3 lookVec = player.getLookVec();
        Vec3 reachVec = eyePos.addVector(
                lookVec.xCoord * maxDistance,
                lookVec.yCoord * maxDistance,
                lookVec.zCoord * maxDistance
        );

        // Customize how much to contract the hitbox
        float horizontalFactor = ((target.width) / 2); // 0.0 = full width/depth, 1.0 = fully contracted
        float verticalFactor = (float) ((target.height * 1.5) / 10);  // 0.0 = full height, 1.0 = fully contracted

        AxisAlignedBB bb = target.getEntityBoundingBox();

        // Calculate how much to shrink on each axis
        double dx = (bb.maxX - bb.minX) * (1.0 - horizontalFactor) / 2.0;
        double dy = (bb.maxY - bb.minY) * (1.0 - verticalFactor) / 2.0;
        double dz = (bb.maxZ - bb.minZ) * (1.0 - horizontalFactor) / 2.0;

        // Create a smaller box centered inside the original
        AxisAlignedBB contractedBox = bb.contract(dx, dy, dz);

        // Raytrace against the tighter hitbox
        MovingObjectPosition hit = contractedBox.calculateIntercept(eyePos, reachVec);

        return hit != null;
    }

    private float[] getRotationsNeeded(EntityPlayer player, Entity target) {
        // Get the center Y of the target's bounding box
        AxisAlignedBB bb = target.getEntityBoundingBox();
        double centerY = (bb.minY + bb.maxY) / 2.0;

        // Calculate deltas
        double dx = target.posX - player.posX;
        double dy = centerY - (player.posY + player.getEyeHeight());
        double dz = target.posZ - player.posZ;

        // Calculate horizontal distance
        double distXZ = MathHelper.sqrt_double(dx * dx + dz * dz);

        // Get rotations
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, distXZ)));

        return new float[]{
                MathHelper.wrapAngleTo180_float(yaw),
                MathHelper.wrapAngleTo180_float(pitch)
        };
    }

    private float getDelta(float current, float target, float maxChange) {
        float delta = MathHelper.wrapAngleTo180_float(target - current);
        return MathHelper.clamp_float(delta, -maxChange, maxChange);
    }
    private float getAngleDifference(float angle1, float angle2) {
        return Math.abs(MathHelper.wrapAngleTo180_float(angle1 - angle2));
    }
}
