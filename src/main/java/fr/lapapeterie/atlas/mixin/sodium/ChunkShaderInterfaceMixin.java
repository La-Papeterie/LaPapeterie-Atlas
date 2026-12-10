package fr.lapapeterie.atlas.mixin.sodium;

import fr.lapapeterie.atlas.compat.SodiumCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.shader.ChunkShaderInterface", remap = false)
public class ChunkShaderInterfaceMixin {
    @Inject(method = "setupState", at = @At("TAIL"), remap = false)
    private void pa$setup(CallbackInfo ci) { SodiumCompat.setupState(); }
}
