package fr.lapapeterie.atlas.mixin.ombres;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fr.lapapeterie.atlas.compat.ShadowLists;
import me.jellysquid.mods.sodium.client.render.SodiumWorldRenderer;
import me.jellysquid.mods.sodium.client.render.chunk.RenderSectionManager;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Le passage du soleil change la projection : sans ceci, Sodium croit que la caméra bouge et refait tout, même immobile. */
@Mixin(value = SodiumWorldRenderer.class, remap = false)
public class SodiumWorldRendererMixin {
    @Shadow private Matrix4f lastProjectionMatrix;
    @Shadow private float lastFogDistance;
    @Unique private Matrix4f pa$projection;
    @Unique private float pa$fog;

    @Inject(method = "setupTerrain", at = @At("HEAD"), remap = false)
    private void pa$save(CallbackInfo ci) {
        pa$projection = lastProjectionMatrix;
        pa$fog = lastFogDistance;
    }

    @WrapWithCondition(method = "setupTerrain", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lme/jellysquid/mods/sodium/client/render/chunk/RenderSectionManager;markGraphDirty()V"))
    private boolean pa$onlyPlayerView(RenderSectionManager manager) { return !ShadowLists.inShadowPass(); }

    @Inject(method = "setupTerrain", at = @At("RETURN"), remap = false)
    private void pa$restore(CallbackInfo ci) {
        if (!ShadowLists.inShadowPass()) return;
        lastProjectionMatrix = pa$projection;
        lastFogDistance = pa$fog;
    }
}
