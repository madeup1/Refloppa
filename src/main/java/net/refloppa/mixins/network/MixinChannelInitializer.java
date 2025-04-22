package net.refloppa.mixins.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import net.refloppa.ReFloppaClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChannelInitializer.class)
public class MixinChannelInitializer
{
    @Inject(method = "channelRegistered", remap = false, at = @At("HEAD"))
    public void channelRegistered$refloppa(ChannelHandlerContext ctx, CallbackInfo ci)
    {
        ReFloppaClient.betterPing.configureChannel(ctx.channel().config());
    }
}
