package net.emahi.mixins;

import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import net.emahi.EmahiClient;
import net.emahi.managers.PerformanceManager;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraftforge.common.MinecraftForge;
import net.emahi.events.PacketReceivedEvent;
import net.emahi.events.PacketSentEvent;
import net.emahi.events.WorldChangeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.net.InetAddress;

@Mixin(NetworkManager.class)
public class MixinNetworkManager
{
    @Shadow
    private Channel channel;

    @Inject(method = "sendPacket(Lnet/minecraft/network/Packet;)V", at = @At("HEAD"), cancellable = true)
    public void onSendPacket(Packet<?> packet, CallbackInfo ci)
    {
        if (MinecraftForge.EVENT_BUS.post(new PacketSentEvent(packet)))
        {
            ci.cancel();

            return;
        }

        if (EmahiClient.hateNetty.isToggled())
        {
            ci.cancel();
            channel.eventLoop().execute(() ->
                    channel.writeAndFlush(packet)
                            .addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE)
            );
        }
    }

    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/Packet;)V", at = @At("HEAD"), cancellable = true)
    public void onReceivePacket(ChannelHandlerContext ctx, Packet<?> packet, CallbackInfo ci)
    {
        if (packet instanceof S01PacketJoinGame) {
            MinecraftForge.EVENT_BUS.post(new WorldChangeEvent());
        }
        if (MinecraftForge.EVENT_BUS.post(new PacketReceivedEvent(packet)))
        {
            ci.cancel();
        }
    }
}