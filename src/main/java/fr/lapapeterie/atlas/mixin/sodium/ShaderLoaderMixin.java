package fr.lapapeterie.atlas.mixin.sodium;

import fr.lapapeterie.atlas.compat.SodiumCompat;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.gl.shader.ShaderLoader", remap = false)
public class ShaderLoaderMixin {
    @Inject(method = "getShaderSource", at = @At("RETURN"), cancellable = true, remap = false)
    private static void pa$patch(ResourceLocation id, CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(SodiumCompat.patchSource(id.getPath(), cir.getReturnValue()));
    }
}
