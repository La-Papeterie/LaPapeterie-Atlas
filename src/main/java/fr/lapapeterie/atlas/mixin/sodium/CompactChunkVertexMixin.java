package fr.lapapeterie.atlas.mixin.sodium;

import fr.lapapeterie.atlas.compat.SodiumCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.vertex.format.impl.CompactChunkVertex", remap = false)
public class CompactChunkVertexMixin {
    @Redirect(method = "lambda$getEncoder$0", remap = false, at = @At(value = "INVOKE", ordinal = 0, remap = false,
            target = "Lme/jellysquid/mods/sodium/client/render/chunk/vertex/format/impl/CompactChunkVertex;encodeTexture(FF)I"))
    private static int pa$u(float center, float value) { return SodiumCompat.encodeU(center, value); }

    @Redirect(method = "lambda$getEncoder$0", remap = false, at = @At(value = "INVOKE", ordinal = 1, remap = false,
            target = "Lme/jellysquid/mods/sodium/client/render/chunk/vertex/format/impl/CompactChunkVertex;encodeTexture(FF)I"))
    private static int pa$v(float center, float value) { return SodiumCompat.encodeV(center, value); }
}
