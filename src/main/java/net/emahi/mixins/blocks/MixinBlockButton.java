package net.emahi.mixins.blocks;

import net.emahi.EmahiClient;
import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.minecraft.block.BlockButton.POWERED;

@Mixin(BlockButton  .class)
public abstract class MixinBlockButton extends Block
{
    @Shadow @Final public static PropertyDirection FACING;

    public MixinBlockButton(Material materialIn)
    {
        super(materialIn);
    }

    @Inject(method = "updateBlockBounds", at = @At("HEAD"), cancellable = true)
    public void onUpdateBounds(IBlockState state, CallbackInfo info)
    {
        if (!EmahiClient.frickSS.isWideButtons())
            return;

        info.cancel();

        EnumFacing enumfacing = (EnumFacing)state.getValue(FACING);
        boolean flag = ((Boolean)state.getValue(POWERED)).booleanValue();

        if (enumfacing == EnumFacing.WEST) {
            this.setBlockBounds(0.9375F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else if (enumfacing == EnumFacing.EAST) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.0625F, 1.0F, 1.0F);
        } else if (enumfacing == EnumFacing.NORTH) {
            this.setBlockBounds(0.0F, 0.0F, 0.9375F, 1.0F, 1.0F, 1.0F);
        } else if (enumfacing == EnumFacing.SOUTH) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0625F);
        } else if (enumfacing == EnumFacing.UP) {
            this.setBlockBounds(0.0F, 0.9375F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else if (enumfacing == EnumFacing.DOWN) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
        }
    }
}
