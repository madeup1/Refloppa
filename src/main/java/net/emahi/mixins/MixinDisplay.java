package net.emahi.mixins;

import net.emahi.EmahiClient;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Display.class)
public class MixinDisplay
{
    private static boolean pass = false;
    @Inject(method = "setTitle", at = @At("HEAD"), cancellable = true, remap = false)
    private static void title$emahi(String title, CallbackInfo ci)
    {
        if (EmahiClient.customTitle == null)
            return;

        if (pass)
        {
            pass = false;
            return;
        }

        ci.cancel();

        pass = true;

        EmahiClient.customTitle.updateBar();
    }
}
