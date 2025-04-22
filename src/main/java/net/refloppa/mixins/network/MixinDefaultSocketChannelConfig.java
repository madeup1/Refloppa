package net.refloppa.mixins.network;

import io.netty.channel.ChannelConfig;
import io.netty.channel.socket.DefaultSocketChannelConfig;
import io.netty.channel.socket.SocketChannel;
import net.refloppa.ReFloppaClient;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.net.Socket;

@Mixin(DefaultSocketChannelConfig.class)
public class MixinDefaultSocketChannelConfig
{
    @Inject(method = "<init>", remap = false, at = @At("RETURN"))
    private final void init$darkaddons(@NotNull final SocketChannel channel, @NotNull final Socket javaSocket, @NotNull final CallbackInfo ci) {
        ReFloppaClient.betterPing.configureChannel((ChannelConfig) (Object) this, () -> false);
    }

}
