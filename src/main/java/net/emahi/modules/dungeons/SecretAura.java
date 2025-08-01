package net.emahi.modules.dungeons;

import com.mojang.authlib.GameProfile;
import funnymap.FunnyMap;
import funnymap.core.RoomData;
import funnymap.core.map.RoomType;
import net.emahi.EmahiClient;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.settings.impl.EnumSetting;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.utils.ArrayUtils;
import net.emahi.utils.BlockUtils;
import net.emahi.utils.DungeonUtils;
import net.emahi.utils.PacketUtils;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.*;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.*;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opencl.CL;

import java.util.*;

import static net.emahi.EmahiClient.mc;

public class SecretAura extends Module
{
    public NumberSetting secretAuraRange = new NumberSetting("Range", 2.1, 2.1, 6.5, 0.1);
    public NumberSetting skullRange = new NumberSetting("Skull Range", 2.1, 2.1, 5.0, 0.1);
    public BooleanSetting swing = new BooleanSetting("Swing", true);
    public BooleanSetting autoClose = new BooleanSetting("Auto Close", false);
    public EnumSetting<SwapMode> swapMode = new EnumSetting<>("Swap Mode", SwapMode.None);
    public BooleanSetting swapBack = new BooleanSetting("Swap Back", true);
    public NumberSetting auraSlot = new NumberSetting("Aura Slot", 1, 1, 9, 1);
    public LinkedList<RoomToggle> toggles = new LinkedList<>();

    private static final List<BlockPos> blocksDone = new LinkedList<>();
    private static final Map<BlockPos, Long> blocksCooldown = new HashMap<>();

    public enum SwapMode
    {
        None, Skulls, All
    }

    public SecretAura()
    {
        super("Secret Aura", Category.Dungeons);

        this.addSettings(secretAuraRange, skullRange, swing, autoClose);
        this.addSettings("Swaps", swapMode, auraSlot, swapBack);

        ArrayUtils.addRange(toggles, new RoomToggle("Higher Blaze", false),
                new RoomToggle("Lower Blaze", false),
                new RoomToggle("Creeper Beams", false),
                new RoomToggle("Ice Fill", false),
                new RoomToggle("Ice Path", false),
                new RoomToggle("Teleport Maze", false),
                new RoomToggle("Three Weirdos", false),
                new RoomToggle("Tic Tac Toe", false),
                new RoomToggle("Water Board", false)
        );

        toggles.forEach(c -> {
            this.addSetting("Rooms", c.enabled);
        });
    }

    @Override
    public void assign()
    {
        if (!Loader.isModLoaded("funnymap"))
        {
            System.out.println("FunnyMap is not loaded! Hiding module.");

            this.setToggled(false);
            EmahiClient.moduleManager.getModules().remove(this);
        }
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event)
    {
        if (!this.isToggled() || nullCheck() || !DungeonUtils.inDungeon() && event.phase != TickEvent.Phase.START)
            return;

        Optional<RoomData> data = DungeonUtils.getCurrentRoom();

        data.ifPresent(this::aura);
    }

    public int prevSlot = -1;
    public boolean redstoneKey = false;

    public void aura(RoomData data)
    {
        EntityPlayerSP player = mc.thePlayer;
        WorldClient world = mc.theWorld;

        Vec3 eyePos = player.getPositionEyes(1);
        BlockPos start = new BlockPos(eyePos.xCoord - secretAuraRange.getValue(), eyePos.yCoord - secretAuraRange.getValue(), eyePos.zCoord - secretAuraRange.getValue());
        BlockPos end = new BlockPos(eyePos.xCoord + secretAuraRange.getValue(), eyePos.yCoord + secretAuraRange.getValue(), eyePos.zCoord + secretAuraRange.getValue());

        Iterable<BlockPos> positions = BlockPos.getAllInBox(start, end);
        long time = System.currentTimeMillis();

        if (data.getType() == RoomType.PUZZLE)
        {
            for (RoomToggle toggle : toggles)
            {
                if (toggle.name.equals(data.getName()) && !toggle.enabled.isEnabled())
                    return;
            }
        }

        for (BlockPos pos : positions)
        {
            if (blocksDone.contains(pos)) continue;
            if (blocksCooldown.containsKey(pos) && blocksCooldown.get(pos) + 1000 > time) continue;
            IBlockState state = world.getBlockState(pos);

            if (state.getBlock() == Blocks.chest || state.getBlock() == Blocks.trapped_chest)
            {
                Vec3 centerPos = new Vec3(pos.getX() + 0.5, pos.getY() + 0.4375, pos.getZ() + 0.5);
                if (eyePos.distanceTo(new Vec3(pos)) > secretAuraRange.getValue())
                    continue;

                MovingObjectPosition mop = BlockUtils.collisionRayTrace(pos, new AxisAlignedBB(0.0625, 0, 0.0625, 0.9375, 0.875, 0.9375), eyePos, centerPos);
                if (mop == null) continue;

                if (swap(false))
                    return;

                click(pos, mop, player.getHeldItem());
                if (!player.isSneaking() && swing.isEnabled()) player.swingItem();
                blocksCooldown.put(pos, System.currentTimeMillis());
                return;
            }
            else if (state.getBlock() == Blocks.lever)
            {
                BlockLever.EnumOrientation orientation = (BlockLever.EnumOrientation) state.getProperties().get(BlockLever.FACING);
                AxisAlignedBB aabb;
                if (orientation == BlockLever.EnumOrientation.EAST) aabb = new AxisAlignedBB(0.0f, 0.2f, 0.315f, 0.375f, 0.8f, 0.6875f);
                else if (orientation == BlockLever.EnumOrientation.WEST) aabb = new AxisAlignedBB(0.625f, 0.2f, 0.315f, 1.0f, 0.8f, 0.6875f);
                else if (orientation == BlockLever.EnumOrientation.SOUTH) aabb = new AxisAlignedBB(0.3125f, 0.2f, 0.0f, 0.6875f, 0.8f, 0.375f);
                else if (orientation == BlockLever.EnumOrientation.NORTH) aabb = new AxisAlignedBB(0.3125f, 0.2f, 0.625f, 0.6875f, 0.8f, 1.0f);
                else if (orientation == BlockLever.EnumOrientation.UP_Z || orientation == BlockLever.EnumOrientation.UP_X) aabb = new AxisAlignedBB(0.25f, 0.0f, 0.25f, 0.75f, 0.6f, 0.75f);
                else if (orientation == BlockLever.EnumOrientation.DOWN_X || orientation == BlockLever.EnumOrientation.DOWN_Z) aabb = new AxisAlignedBB(0.25f, 0.4f, 0.25f, 0.75f, 1.0f, 0.75f);
                else continue;
                Vec3 centerPos = new Vec3(pos).addVector((aabb.minX + aabb.maxX) / 2, (aabb.minY + aabb.maxY) / 2, (aabb.minZ + aabb.maxZ) / 2);
                if (eyePos.distanceTo(new Vec3(pos)) <= secretAuraRange.getValue()) {
                    MovingObjectPosition mop = BlockUtils.collisionRayTrace(pos, aabb, eyePos, centerPos);
                    if (mop == null) continue;
                    if (swap(false))
                        return;

                    click(pos, mop, player.getHeldItem());

                    if (!player.isSneaking() && swing.isEnabled()) player.swingItem();
                    blocksCooldown.put(pos, System.currentTimeMillis());
                    return;
                }
            }
            else if (state.getBlock() == Blocks.skull)
            {
                TileEntity tileEntity = world.getTileEntity(pos);
                if (!(tileEntity instanceof TileEntitySkull)) continue;
                GameProfile profile = ((TileEntitySkull) tileEntity).getPlayerProfile();
                if (profile == null) continue;
                String profileId = profile.getId().toString();
                if (!Objects.equals(profileId, "e0f3e929-869e-3dca-9504-54c666ee6f23")) {
                    if (!Objects.equals(profileId, "fed95410-aba1-39df-9b95-1d4f361eb66e")) continue;
                    else if (world.getBlockState(pos.down()).getBlock() == Blocks.redstone_block || world.getBlockState(pos.north()).getBlock() == Blocks.redstone_block || world.getBlockState(pos.south()).getBlock() == Blocks.redstone_block || world.getBlockState(pos.west()).getBlock() == Blocks.redstone_block || world.getBlockState(pos.east()).getBlock() == Blocks.redstone_block) {
                        redstoneKey = false;
                        blocksDone.add(pos);
                        continue;
                    }
                }
                EnumFacing facing = (EnumFacing) state.getProperties().get(BlockSkull.FACING);
                AxisAlignedBB aabb;
                if (facing == EnumFacing.NORTH) aabb = new AxisAlignedBB(0.25f, 0.25f, 0.5f, 0.75f, 0.75f, 1.0f);
                else if (facing == EnumFacing.SOUTH) aabb = new AxisAlignedBB(0.25f, 0.25f, 0.0f, 0.75f, 0.75f, 0.5f);
                else if (facing == EnumFacing.WEST) aabb = new AxisAlignedBB(0.5f, 0.25f, 0.25f, 1.0f, 0.75f, 0.75f);
                else if (facing == EnumFacing.EAST) aabb = new AxisAlignedBB(0.0f, 0.25f, 0.25f, 0.5f, 0.75f, 0.75f);
                else aabb = new AxisAlignedBB(0.25f, 0.0f, 0.25f, 0.75f, 0.5f, 0.75f);
                Vec3 centerPos = new Vec3(pos).addVector((aabb.minX + aabb.maxX) / 2, (aabb.minY + aabb.maxY) / 2, (aabb.minZ + aabb.maxZ) / 2);
                if (eyePos.distanceTo(centerPos) <= skullRange.getValue()) {
                    MovingObjectPosition movingObjectPosition = BlockUtils.collisionRayTrace(pos, aabb, eyePos, centerPos);
                    if (movingObjectPosition == null) continue;
                    if (swap(true))
                        return;
                    click(pos, movingObjectPosition, player.getHeldItem());
                    blocksCooldown.put(pos, System.currentTimeMillis());
                    return;
                }
            }
            else if (state.getBlock() == Blocks.redstone_block)
            {
                if (!redstoneKey) continue;
                if (player.posX < -200 || player.posZ < -200 || player.posX > 0 || player.posZ > 0) continue;
                if (world.getBlockState(pos.up()).getBlock() == Blocks.skull || world.getBlockState(pos.north()).getBlock() == Blocks.skull || world.getBlockState(pos.south()).getBlock() == Blocks.skull || world.getBlockState(pos.west()).getBlock() == Blocks.skull || world.getBlockState(pos.east()).getBlock() == Blocks.skull) {
                    redstoneKey = false;
                    blocksDone.add(pos);
                    continue;
                }
                Vec3 centerPos = new Vec3(pos).addVector(0.5, 0.5, 0.5);
                if (eyePos.distanceTo(new Vec3(pos)) <= secretAuraRange.getValue()) {
                    MovingObjectPosition movingObjectPosition = BlockUtils.collisionRayTrace(pos, new AxisAlignedBB(0,0,0, 1,1,1), eyePos, centerPos);
                    if (movingObjectPosition == null) continue;
                    if (movingObjectPosition.sideHit == EnumFacing.DOWN) continue;
                    if (swap(false))
                        return;
                    click(pos, movingObjectPosition, player.getHeldItem());
                    blocksCooldown.put(pos, System.currentTimeMillis());
                    return;
                }
            }

            if (swapBack.isEnabled() && prevSlot >= 0)
            {
                player.inventory.currentItem = prevSlot;
            }
            prevSlot = -1;
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceivedEvent event) {
        if (event.packet instanceof S24PacketBlockAction) {
            S24PacketBlockAction packet = (S24PacketBlockAction) event.packet;
            if (packet.getBlockType() == Blocks.chest) {
                blocksDone.add(packet.getBlockPosition());
            }
        } else if (event.packet instanceof S23PacketBlockChange) {
            S23PacketBlockChange packet = (S23PacketBlockChange) event.packet;
            Minecraft mc = Minecraft.getMinecraft();
            WorldClient world = mc.theWorld;
            BlockPos blockPos = packet.getBlockPosition();
            IBlockState blockState = world.getBlockState(blockPos);
            if (blockState.getBlock() == Blocks.lever) {
                blocksDone.add(blockPos);
            } else if (blockState.getBlock() == Blocks.skull) {
                if (packet.getBlockState().getBlock() != Blocks.air) return;
                TileEntity tileEntity = world.getTileEntity(blockPos);
                if (!(tileEntity instanceof TileEntitySkull)) return;
                GameProfile profile = ((TileEntitySkull) tileEntity).getPlayerProfile();
                if (profile == null) return;
                String profileId = profile.getId().toString();
                if (profileId.equals("fed95410-aba1-39df-9b95-1d4f361eb66e")) {
                    redstoneKey = true;
                }
            }  else if (blockState.getBlock() == Blocks.redstone_block) {
                blocksDone.add(blockPos);
            }
        } else if (event.packet instanceof S22PacketMultiBlockChange) {
            S22PacketMultiBlockChange packet = (S22PacketMultiBlockChange) event.packet;
            Minecraft mc = Minecraft.getMinecraft();
            WorldClient world = mc.theWorld;
            for (S22PacketMultiBlockChange.BlockUpdateData changedBlock : packet.getChangedBlocks()) {
                BlockPos blockPos = changedBlock.getPos();
                IBlockState blockState = world.getBlockState(blockPos);
                if (blockState.getBlock() == Blocks.lever) {
                    blocksDone.add(blockPos);
                } else if (blockState.getBlock() == Blocks.skull) {
                    if (changedBlock.getBlockState().getBlock() != Blocks.air) return;
                    TileEntity tileEntity = world.getTileEntity(blockPos);
                    if (!(tileEntity instanceof TileEntitySkull)) return;
                    GameProfile profile = ((TileEntitySkull) tileEntity).getPlayerProfile();
                    if (profile == null) return;
                    String profileId = profile.getId().toString();
                    if (profileId.equals("fed95410-aba1-39df-9b95-1d4f361eb66e")) {
                        redstoneKey = true;
                    }
                } else if (blockState.getBlock() == Blocks.redstone_block) {
                    blocksDone.add(blockPos);
                }
            }
        } else if (event.packet instanceof S04PacketEntityEquipment) {
            S04PacketEntityEquipment packet = (S04PacketEntityEquipment) event.packet;
            Minecraft mc = Minecraft.getMinecraft();
            WorldClient world = mc.theWorld;
            Entity entity = world.getEntityByID(packet.getEntityID());
            if (!(entity instanceof EntityArmorStand) || packet.getEquipmentSlot() != 4) return;
            ItemStack itemStack = packet.getItemStack();
            if (itemStack == null || itemStack.getItem() != Items.skull || !itemStack.hasTagCompound()) return;
            String profileId = itemStack.getTagCompound().getCompoundTag("SkullOwner").getString("Id");
            if (!profileId.equals("e0f3e929-869e-3dca-9504-54c666ee6f23")) return;
            blocksDone.add(new BlockPos(entity.posX, entity.posY + 2, entity.posZ));
        } else if (event.packet instanceof S02PacketChat) {
            S02PacketChat packet = (S02PacketChat) event.packet;
            if (packet.getType() == 2) return;
            String message = packet.getChatComponent().getUnformattedText().replaceAll("§[0-9a-fk-or]", "");
            if (message.equals("[BOSS] Goldor: Who dares trespass into my domain?")) {
                reset();
            }
        }
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        reset();
        redstoneKey = false;
    }

    public void click(BlockPos blockPos, MovingObjectPosition mop, ItemStack stack)
    {
        PacketUtils.sendPacket(new C08PacketPlayerBlockPlacement(blockPos, mop.sideHit.getIndex(), stack, (float) mop.hitVec.xCoord, (float) mop.hitVec.yCoord, (float) mop.hitVec.zCoord));
    }

    public boolean swap(boolean skull)
    {
        if (swapMode.is(SwapMode.All) || (swapMode.is(SwapMode.Skulls) && skull))
        {
            prevSlot = mc.thePlayer.inventory.currentItem;
            mc.thePlayer.inventory.currentItem = (int) auraSlot.getValue() - 1;

            return true;
        }

        return false;
    }

    public static class RoomToggle
    {
        public BooleanSetting enabled;
        public String name;
        public RoomToggle(String name, boolean defaultValue)
        {
            this.enabled = new BooleanSetting(name, defaultValue);
            this.name = name;
        }
    }

    public void reset()
    {
        blocksCooldown.clear();
        blocksDone.clear();
    }
}
