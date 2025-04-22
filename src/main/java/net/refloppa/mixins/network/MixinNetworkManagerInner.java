package net.refloppa.mixins.network;

import net.refloppa.ReFloppaClient;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.channels.Channel;

@Mixin(targets = {"net.minecraft.network.NetworkManager$5", "net.minecraft.network.NetworkManager$6", "net.minecraft.client.network.OldServerPinger$2"}, priority = 1_001)
public class MixinNetworkManagerInner
{
    @Inject(method = "initChannel", remap = false, at = @At("HEAD"))
    private void initChannel$refloppa(io.netty.channel.Channel p_initChannel_1_, CallbackInfo ci)
    {
        ReFloppaClient.betterPing.configureChannel(p_initChannel_1_.config());
    }
}
