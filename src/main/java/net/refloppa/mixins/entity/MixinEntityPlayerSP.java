package net.refloppa.mixins.entity;

import net.minecraft.client.entity.EntityPlayerSP;
import net.refloppa.managers.CommandManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerSP.class)
public class MixinEntityPlayerSP
{
    @Inject(at = @At("HEAD"), method = "sendChatMessage", cancellable = true)
    public void sendChatMessage(String message, CallbackInfo ci)
    {
        if (CommandManager.handle(message))
        {
            ci.cancel();
        }
    }
}
