package fr.lapapeterie.atlas.compat;

import me.jellysquid.mods.sodium.client.render.chunk.lists.ChunkRenderList;

/** Région de chunks qui possède aussi une liste réservée au passage des ombres. */
public interface ShadowRegion {
    ChunkRenderList pa$shadowList();
}
