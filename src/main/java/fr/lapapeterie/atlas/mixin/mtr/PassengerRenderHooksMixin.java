package fr.lapapeterie.atlas.mixin.mtr;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** MTR AI Passengers cherche une classe absente dans tous les jars à chaque image. La réponse ne change jamais : on la garde. */
@Pseudo
@Mixin(targets = "com.mtraipassengers.client.PassengerRenderHooks", remap = false)
public class PassengerRenderHooksMixin {
    @Unique private static Boolean pa$answer;

    @Inject(method = "shouldUseAddonRenderer", at = @At("HEAD"), cancellable = true, remap = false)
    private static void pa$cached(CallbackInfoReturnable<Boolean> cir) {
        if (pa$answer != null) cir.setReturnValue(pa$answer);
    }

    @Inject(method = "shouldUseAddonRenderer", at = @At("RETURN"), remap = false)
    private static void pa$keep(CallbackInfoReturnable<Boolean> cir) { pa$answer = cir.getReturnValue(); }
}
