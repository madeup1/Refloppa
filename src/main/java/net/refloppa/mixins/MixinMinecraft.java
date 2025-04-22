package net.refloppa.mixins;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.refloppa.ReFloppaClient;
import net.refloppa.events.KeyboardEvent;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft
{
    @Inject(method = "startGame", at = @At("HEAD"), cancellable = false)
    public void startGame(CallbackInfo ci)
    {
        ReFloppaClient.init();
    }

    @Inject(method = { "runTick" }, at = { @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;dispatchKeypresses()V") })
    public void keyPresses(final CallbackInfo ci) {
        final int k = (Keyboard.getEventKey() == 0) ? (Keyboard.getEventCharacter() + '\u0100') : Keyboard.getEventKey();
        final char aChar = Keyboard.getEventCharacter();
        if (Keyboard.getEventKeyState()) {
            if (ReFloppaClient.mc.currentScreen == null) {
                ReFloppaClient.handleKey(k);
            }

            if (MinecraftForge.EVENT_BUS.post(new KeyboardEvent(k)))
            {
                ci.cancel();
            }
        }
    }
}
