package net.refloppa.mixins;

import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraftforge.common.MinecraftForge;
import net.refloppa.events.PacketReceivedEvent;
import net.refloppa.events.PacketSentEvent;
import net.refloppa.events.WorldChangeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetworkManager.class)
public class MixinNetworkManager
{
    @Inject(method = "sendPacket(Lnet/minecraft/network/Packet;)V", at = @At("HEAD"), cancellable = true)
    public void onSendPacket(Packet<?> packet, CallbackInfo ci)
    {
        if (MinecraftForge.EVENT_BUS.post(new PacketSentEvent(packet)))
        {
            ci.cancel();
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