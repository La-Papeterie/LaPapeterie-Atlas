package fr.lapapeterie.atlas.mixin.ombres;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.lapapeterie.atlas.compat.ShadowLists;
import fr.lapapeterie.atlas.compat.ShadowRegion;
import me.jellysquid.mods.sodium.client.render.chunk.lists.ChunkRenderList;
import me.jellysquid.mods.sodium.client.render.chunk.lists.VisibleChunkCollector;
import me.jellysquid.mods.sodium.client.render.chunk.region.RenderRegion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Le soleil et le joueur partageaient la même liste par région : la vue du joueur écrasait celle du soleil. */
@Mixin(value = VisibleChunkCollector.class, remap = false)
public class VisibleChunkCollectorMixin {
    @WrapOperation(method = "visit", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lme/jellysquid/mods/sodium/client/render/chunk/region/RenderRegion;getRenderList()Lme/jellysquid/mods/sodium/client/render/chunk/lists/ChunkRenderList;"))
    private ChunkRenderList pa$ownList(RenderRegion region, Operation<ChunkRenderList> original) {
        return ShadowLists.inShadowPass() ? ((ShadowRegion) region).pa$shadowList() : original.call(region);
    }
}
