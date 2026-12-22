package fr.lapapeterie.atlas.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Xaero demande la mémoire vidéo libre au pilote à chaque image ; une fois par seconde environ suffit. */
@Pseudo
@Mixin(targets = "xaero.map.MapLimiter", remap = false)
public class MapLimiterMixin {
    @Unique private int pa$calls;

    @Inject(method = "updateAvailableVRAM", at = @At("HEAD"), cancellable = true, remap = false)
    private void pa$sometimes(CallbackInfo ci) { if (pa$calls++ % 90 != 0) ci.cancel(); }
}
