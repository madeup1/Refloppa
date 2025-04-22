package net.refloppa.mixins.network;

import io.netty.channel.ChannelConfig;
import io.netty.channel.DefaultChannelConfig;
import net.refloppa.ReFloppaClient;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.channels.Channel;

@Mixin(DefaultChannelConfig.class)
public class MixinDefaultChannelConfig
{
    @Inject(method = "<init>", remap = false, at = @At("RETURN"))
    private void init$refloppa(io.netty.channel.Channel channel, CallbackInfo ci) {
        ReFloppaClient.betterPing.configureChannel((ChannelConfig) this, () -> true); // Skip socket-specific options, those should be set from MixinDefaultSocketChannelConfig, because this mixin's init method is called for DefaultSocketChannelConfig's as well, and at that point in time, the javaSocket is null, it causes NPE otherwise.
    }
}
