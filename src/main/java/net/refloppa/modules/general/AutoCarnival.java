package net.refloppa.modules.general;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.refloppa.ReFloppaClient;
import net.refloppa.events.PacketReceivedEvent;
import net.refloppa.modules.Module;
import net.refloppa.settings.impl.BooleanSetting;
import net.refloppa.settings.impl.NumberSetting;
import net.refloppa.utils.PlayerUtils;
import net.refloppa.utils.Rotation;
import net.refloppa.utils.RotationUtils;
import net.refloppa.utils.SmoothRotation;
import org.reflections.Reflections;

import java.util.Comparator;
import java.util.stream.Collectors;

public class AutoCarnival extends Module
{
    // zombie shootout
    public BooleanSetting zombieToggle = new BooleanSetting("Zombie Shootout", false);
    public NumberSetting rotateSpeed = new NumberSetting("Rotate Speed", 2, 0.1, 5, 0.1);

    public BlockPos[] lanterns = new BlockPos[]
            {
                    new BlockPos(-96, 76, 31),
                    new BlockPos(-99, 77, 32),
                    new BlockPos(-102, 75, 32),
                    new BlockPos(-106, 77, 31),
                    new BlockPos(-109, 75, 30),
                    new BlockPos(-112, 76, 28),
                    new BlockPos(-115, 77, 25),
                    new BlockPos(-117, 76, 22),
                    new BlockPos(-118, 76, 19),
                    new BlockPos(-119, 75, 15),
                    new BlockPos(-119, 77, 12),
                    new BlockPos(-118, 76, 9)
            };

    public BlockPos startBlock = new BlockPos(-101, 70, 14);

    public AutoCarnival()
    {
        super("Auto Carnival", Category.General);
        this.addSettings(rotateSpeed);
        this.addSettings("Zombie Shootout",
                zombieToggle
        );
    }

    private int tickCount = 0;
    private ActiveGame activeGame = ActiveGame.None;

    @SubscribeEvent
    public void tick(PacketReceivedEvent event)
    {
        if (!this.isToggled())
            return;

        tickCount++;

        if (event.packet instanceof S32PacketConfirmTransaction)
        {
            if (zombieToggle.isEnabled() && activeGame == ActiveGame.ZombieShootout)
            {
                zombieTick();
            }
        }
        else if (event.packet instanceof S02PacketChat)
        {
            S02PacketChat chat = (S02PacketChat) event.packet;

            if (chat.getChatComponent().getUnformattedText().equals("§e[NPC] Carnival Cowboy§f: Good luck, pal!"))
            {
                activeGame = ActiveGame.ZombieShootout;

                ReFloppaClient.sendMessage("Starting zombie shootout macro");
            }

            if (
                    chat.getChatComponent().getUnformattedText().contains("You earned ")
                    && chat.getChatComponent().getUnformattedText().contains(" Carnival Tokens!")
                    && activeGame != ActiveGame.None
            )
            {
                activeGame = ActiveGame.None;
            }
        }
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent event)
    {
        if (!isToggled())
            return;

        if (smoothR != null && activeGame != ActiveGame.None)
            PlayerUtils.setRotation(smoothR.interpolate());
    }

    public double rotateValue(EntityZombie zombie)
    {
        Rotation start = PlayerUtils.getCurrentRotation();
        Rotation end = RotationUtils.getRotationToBlock(zombie.getPositionEyes(0.0F));

        SmoothRotation rot = new SmoothRotation(start, end, (float) rotateSpeed.getValue() / 4);

        return rot.duration;
    }

    private SmoothRotation smoothR = null;

    public void zombieTick()
    {
        BlockPos target = null;
        for (BlockPos pos : lanterns)
        {
            if (ReFloppaClient.mc.theWorld.getBlockState(pos).getBlock() == Blocks.lit_redstone_lamp)
                target = pos;
        }

        if (target == null)
        {
            Entity thing = ReFloppaClient.mc.theWorld.loadedEntityList
                    .stream()
                    .filter(c -> c instanceof EntityZombie && (c.posY == 72 || c.posY == 71))
                    .sorted(
                            Comparator.comparingDouble(c -> rotateValue((EntityZombie) c)))
                    .findFirst()
                    .orElse(null);

            if (thing != null)
                target = thing.getPosition().add(0, 0.6, 0);
        }

        if (target != null)
        {
            Rotation rotation = PlayerUtils.getCurrentRotation();
            Rotation end = RotationUtils.getRotationToBlock(new Vec3(target).addVector(0.5, 0.9, 0.5));

            smoothR = new SmoothRotation(rotation, end, (float) rotateSpeed.getValue() / 4);
        }

        if (smoothR != null && smoothR.isDone() && tickCount >= 10)
        {
            tickCount = 0;
            PlayerUtils.rightClick();
            smoothR = null;
        }
    }

    public enum ActiveGame
    {
        None,
        ZombieShootout
    }
}
