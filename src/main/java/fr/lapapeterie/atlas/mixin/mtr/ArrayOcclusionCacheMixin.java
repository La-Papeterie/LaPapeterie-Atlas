package fr.lapapeterie.atlas.mixin.mtr;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

/** MTR remet à zéro tout son cache de visibilité (14 Mo à 12 chunks) à chaque passage : ici, seulement les blocs de 4 Ko écrits. */
@Pseudo
@Mixin(targets = "org.mtr.libraries.com.logisticscraft.occlusionculling.cache.ArrayOcclusionCache", remap = false)
public class ArrayOcclusionCacheMixin {
    @Shadow @Final private byte[] cache;
    @Shadow private int entry;
    @Unique private boolean[] pa$written;

    @Inject(method = {"setVisible", "setHidden", "setLastVisible", "setLastHidden"}, at = @At("TAIL"), remap = false)
    private void pa$mark(CallbackInfo ci) {
        if (pa$written == null) pa$written = new boolean[(cache.length >> 12) + 1];
        pa$written[entry >> 12] = true;
    }

    @Inject(method = "resetCache", at = @At("HEAD"), cancellable = true, remap = false)
    private void pa$reset(CallbackInfo ci) {
        ci.cancel();
        if (pa$written == null) return;
        for (int i = 0; i < pa$written.length; i++) if (pa$written[i]) {
            pa$written[i] = false;
            Arrays.fill(cache, i << 12, Math.min(cache.length, (i + 1) << 12), (byte) 0);
        }
    }
}
