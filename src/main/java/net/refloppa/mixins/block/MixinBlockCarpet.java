package net.refloppa.mixins.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.material.Material;
import net.refloppa.ReFloppaClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockCarpet.class)
public abstract class MixinBlockCarpet extends Block
{
    public MixinBlockCarpet(Material materialIn)
    {
        super(materialIn);
    }

    @Inject(method = {"setBlockBoundsFromMeta"}, at = @At("HEAD"), cancellable = true)
    public void setBounds(int meta, CallbackInfo ci){
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.0f, 1.0F);
        ci.cancel();
    }
}
