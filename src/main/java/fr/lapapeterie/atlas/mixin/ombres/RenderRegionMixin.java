package fr.lapapeterie.atlas.mixin.ombres;

import fr.lapapeterie.atlas.compat.ShadowRegion;
import me.jellysquid.mods.sodium.client.render.chunk.lists.ChunkRenderList;
import me.jellysquid.mods.sodium.client.render.chunk.region.RenderRegion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = RenderRegion.class, remap = false)
public class RenderRegionMixin implements ShadowRegion {
    @Unique private ChunkRenderList pa$list;

    @Override
    public ChunkRenderList pa$shadowList() {
        if (pa$list == null) pa$list = new ChunkRenderList((RenderRegion) (Object) this);
        return pa$list;
    }
}
