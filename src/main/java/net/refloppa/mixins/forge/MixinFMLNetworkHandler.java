package net.refloppa.mixins.forge;

import net.minecraftforge.common.ForgeModContainer;
import net.minecraftforge.fml.common.FMLContainer;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.network.FMLEmbeddedChannel;
import net.minecraftforge.fml.common.network.handshake.NetworkDispatcher;
import net.minecraftforge.fml.common.network.internal.FMLMessage;
import net.minecraftforge.fml.common.network.internal.FMLNetworkHandler;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;
import net.minecraftforge.fml.relauncher.Side;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.EnumMap;
import java.util.List;

@Mixin(FMLNetworkHandler.class)
public abstract class MixinFMLNetworkHandler
{
    @Shadow(remap = false) private static EnumMap<Side, FMLEmbeddedChannel> channelPair;

    @Shadow(remap = false)
    public static void registerChannel(FMLContainer container, Side side)
    {}

    @Inject(method = "forwardHandshake", at = @At("HEAD"), cancellable = true, remap = false)
    private static void forwardHandshake$refloppa(FMLMessage.CompleteHandshake push, NetworkDispatcher target, Side side, CallbackInfoReturnable<List<FMLProxyPacket>> cir)
    {
        if (channelPair == null) //channelPair = registerChannel(ForgeModContainer.getInstance(), Side.CLIENT);
        {
            FMLContainer container = (FMLContainer) Loader.instance().getModList()
                    .stream()
                    .filter(c -> c.getMod() instanceof FMLContainer)
                    .findFirst()
                    .orElse(null).getMod();

            Loader.instance().getModList()
                    .forEach(c -> System.out.println("Mod id is " + c.getModId() + " and simple name: " + c.getClass().getSimpleName()));

            if (container == null)
            {
                throw new RuntimeException("Failed to find FML container!");
            }

            registerChannel(container, Side.CLIENT);
        }
    }
}
