package fr.lapapeterie.atlas.mixin.ombres;

import fr.lapapeterie.atlas.compat.ShadowLists;
import me.jellysquid.mods.sodium.client.render.chunk.RenderSectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderSectionManager.class, remap = false)
public class RenderSectionManagerMixin {
    @Shadow private boolean needsUpdate;

    @Inject(method = "createTerrainRenderList", at = @At("HEAD"), cancellable = true, remap = false)
    private void pa$keepShadowList(CallbackInfo ci) {
        if (!ShadowLists.inShadowPass()) return;
        if (ShadowLists.reuse(this, needsUpdate)) ci.cancel();
        // Le tri du soleil marque les sections comme « vues » : la vue du joueur doit refaire le sien juste après.
        else needsUpdate = true;
    }

    @Inject(method = {"onSectionRemoved", "destroy"}, at = @At("HEAD"), remap = false)
    private void pa$forget(CallbackInfo ci) { ShadowLists.invalidate(); }
}
