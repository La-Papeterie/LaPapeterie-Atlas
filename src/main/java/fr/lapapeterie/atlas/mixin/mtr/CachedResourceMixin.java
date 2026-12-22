package fr.lapapeterie.atlas.mixin.mtr;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** MTR relit toutes ses ressources à chaque tick pour oublier les périmées (des milliers avec les packs) : une fois par seconde suffit. */
@Pseudo
@Mixin(targets = "org.mtr.mod.resource.CachedResource", remap = false)
public class CachedResourceMixin {
    @Shadow private static boolean canFetchCache;
    @Unique private static int pa$ticks;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void pa$everySecond(CallbackInfo ci) {
        if (pa$ticks++ % 20 == 0) return;
        canFetchCache = true;
        ci.cancel();
    }
}
