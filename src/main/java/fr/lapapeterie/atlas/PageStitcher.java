package fr.lapapeterie.atlas;

import fr.lapapeterie.atlas.mixin.TextureAtlasSpriteInvoker;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.Stitcher;
import net.minecraft.client.renderer.texture.StitcherException;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/** Répartit les sprites de l'atlas des blocs entre plusieurs pages de même taille. */
public final class PageStitcher {
    private PageStitcher() {}

    /** Retire xxx_n / xxx_s quand xxx existe : ce sont des cartes PBR, jamais dessinées comme sprites. */
    private static List<SpriteContents> withoutPbr(List<SpriteContents> in) {
        Set<ResourceLocation> names = new HashSet<>();
        for (SpriteContents sc : in) names.add(sc.name());
        List<SpriteContents> out = new ArrayList<>(in.size());
        int removed = 0;
        for (SpriteContents sc : in) {
            String p = sc.name().getPath();
            if ((p.endsWith("_n") || p.endsWith("_s"))
                    && names.contains(new ResourceLocation(sc.name().getNamespace(), p.substring(0, p.length() - 2)))) {
                sc.close();
                removed++;
            } else out.add(sc);
        }
        if (removed > 0) AtlasPages.LOG.info("{} cartes PBR (_n/_s) retirées de l'atlas des blocs", removed);
        return out;
    }

    public static SpriteLoader.Preparations stitch(ResourceLocation location, List<SpriteContents> contents,
                                                   int askedMip, Executor executor, int maxSize) {
        // Mipmaps coupées dans les options (0) : on respecte. Sinon, sans eux, une texture 256 vue de loin coûte cher et scintille.
        int mipLevel = askedMip == 0 ? 0 : Math.max(askedMip, AtlasConfig.mipmaps());
        boolean iris = fr.lapapeterie.atlas.compat.IrisCompat.shaderPackInUse();
        int cap = iris ? maxSize : AtlasConfig.pageSize(maxSize);
        if (iris) AtlasPages.LOG.info("Shaderpack Iris actif : pages de {} (une seule si possible)", cap);
        if (AtlasConfig.skipPbr()) contents = withoutPbr(contents);

        // Même calcul du niveau de mipmap que vanilla.
        int minDim = Integer.MAX_VALUE, k = 1 << mipLevel;
        for (SpriteContents sc : contents) {
            minDim = Math.min(minDim, Math.min(sc.width(), sc.height()));
            k = Math.min(k, Math.min(Integer.lowestOneBit(sc.width()), Integer.lowestOneBit(sc.height())));
        }
        int log = Mth.log2(Math.min(minDim, k));
        if (log < mipLevel) for (SpriteContents sc : contents) {
            int lo = Math.min(Integer.lowestOneBit(sc.width()), Integer.lowestOneBit(sc.height()));
            if (Math.min(lo, Math.min(sc.width(), sc.height())) < (1 << mipLevel))
                AtlasPages.LOG.warn("{} ({}x{}) limite les mipmaps à {} (demandé {})", sc.name(), sc.width(), sc.height(), log, mipLevel);
        }
        int mip = Math.min(log, mipLevel);

        List<List<SpriteContents>> pages = null;
        List<Stitcher<SpriteContents>> stitchers = null;
        // Premier essai : tout sur une seule page.
        Stitcher<SpriteContents> one = new Stitcher<>(cap, cap, mipLevel);
        contents.forEach(one::registerSprite);
        try {
            one.stitch();
            pages = List.of(contents);
            stitchers = List.of(one);
        } catch (StitcherException ignored) {
            List<SpriteContents> sorted = new ArrayList<>(contents);
            sorted.sort(Comparator.comparingLong((SpriteContents s) -> (long) s.width() * s.height()).reversed());
            for (double fill = 0.9; fill > 0.25 && stitchers == null; fill -= 0.1) {
                long budget = (long) (fill * cap * cap);
                List<List<SpriteContents>> parts = new ArrayList<>();
                List<Long> used = new ArrayList<>();
                for (SpriteContents sc : sorted) {
                    long a = (long) sc.width() * sc.height();
                    int p = 0;
                    while (p < parts.size() && used.get(p) + a > budget) p++;
                    if (p == parts.size()) { parts.add(new ArrayList<>()); used.add(0L); }
                    parts.get(p).add(sc);
                    used.set(p, used.get(p) + a);
                }
                try {
                    List<Stitcher<SpriteContents>> st = new ArrayList<>();
                    for (List<SpriteContents> part : parts) {
                        Stitcher<SpriteContents> s = new Stitcher<>(cap, cap, mipLevel);
                        part.forEach(s::registerSprite);
                        s.stitch();
                        st.add(s);
                    }
                    pages = parts;
                    stitchers = st;
                } catch (StitcherException e) {
                    AtlasPages.LOG.debug("Remplissage {} trop dense, nouvel essai", fill);
                }
            }
            if (stitchers == null) throw new IllegalStateException("Impossible de répartir l'atlas " + location + " en pages de " + cap);
        }

        int w = 0, h = 0;
        for (Stitcher<SpriteContents> s : stitchers) { w = Math.max(w, s.getWidth()); h = Math.max(h, s.getHeight()); }
        final int fw = w, fh = h;
        Map<ResourceLocation, TextureAtlasSprite> map = new HashMap<>();
        for (int p = 0; p < stitchers.size(); p++) {
            final int off = p * 2 * fw;
            stitchers.get(p).gatherSprites((sc, x, y) ->
                    map.put(sc.name(), TextureAtlasSpriteInvoker.pa$create(location, sc, fw, fh, x + off, y)));
        }
        AtlasPages.setPending(stitchers.size() > 1 ? new AtlasPages.Layout(stitchers.size(), fw, fh, mip) : null);
        if (stitchers.size() > 1)
            AtlasPages.LOG.info("Atlas {} : {} sprites répartis sur {} pages de {}x{}", location, contents.size(), stitchers.size(), fw, fh);
        TextureAtlasSprite missing = map.get(MissingTextureAtlasSprite.getLocation());
        CompletableFuture<Void> ready = mip > 0
                ? CompletableFuture.runAsync(() -> map.values().forEach(s -> s.contents().increaseMipLevel(mip)), executor)
                : CompletableFuture.completedFuture(null);
        return new SpriteLoader.Preparations(fw, fh, mip, missing, map, ready);
    }
}
