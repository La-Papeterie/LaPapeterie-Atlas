package fr.lapapeterie.atlas;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

/**
 * Réduit les textures plus grandes que le plafond, et ramène à un multiple de 16 celles qui bloqueraient les mipmaps
 * de tout l'atlas. Les modèles utilisent des UV relatives : seule la finesse change, jamais la position.
 */
public final class TextureLimiter {
    private static volatile int blocks = -1, items = -1;

    private TextureLimiter() {}

    /** Thread de rendu : lit la mémoire vidéo une fois, avant le premier chargement des textures. */
    public static void init() {
        if (blocks >= 0) return;
        int auto = 256;
        if (GL.getCapabilities().GL_NVX_gpu_memory_info) {
            int mb = GL11.glGetInteger(0x9048) / 1024;
            auto = mb >= 15000 ? 512 : mb >= 7000 ? 256 : 128;
            AtlasPages.LOG.info("Mémoire vidéo : {} Mo, plafond automatique {} px", mb, auto);
        }
        items = AtlasConfig.maxTexture("maxItemTexture", Math.max(128, auto / 2));
        blocks = AtlasConfig.maxTexture("maxTexture", auto);
    }

    public static SpriteContents limit(ResourceLocation name, FrameSize frame, NativeImage img, AnimationMetadataSection anim) {
        int cap = cap(name.getPath());
        int fw = frame.width(), fh = frame.height();
        int nw = cap == 0 ? fw : target(fw, Math.max(fw, fh), cap), nh = cap == 0 ? fh : target(fh, Math.max(fw, fh), cap);
        if (nw == fw && nh == fh) return new SpriteContents(name, frame, img, anim);
        NativeImage out = resize(img, img.getWidth() / fw * nw, img.getHeight() / fh * nh);
        img.close();
        return new SpriteContents(name, new FrameSize(nw, nh), out, anim);
    }

    /** 0 = ne pas toucher : particules, tableaux, effets et interface ne sont pas dans l'atlas des blocs. */
    private static int cap(String path) {
        if (blocks <= 0) return 0;
        if (path.startsWith("item/") || path.startsWith("items/")) return items;
        return path.startsWith("block/") || path.startsWith("blocks/") ? blocks : 0;
    }

    static int target(int size, int longest, int cap) {
        int s = longest > cap ? Math.max(1, Math.round((float) size * cap / longest)) : size;
        if (s % 16 == 0) return s;
        // Petit pixel art : on multiplie par 2, 4, 8 ou 16, sans flou ni pixel inégal. Sinon, multiple de 16 le plus proche.
        if (s <= 64 && s == size) {
            while (s % 16 != 0) s *= 2;
            return s;
        }
        return Math.max(16, Math.round(s / 16f) * 16);
    }

    /** Moyenne par surface, pondérée par l'opacité : pas de liseré sombre autour des feuilles et des vitres. */
    private static NativeImage resize(NativeImage in, int w, int h) {
        int iw = in.getWidth(), ih = in.getHeight();
        NativeImage out = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) {
            int y0 = (int) ((long) y * ih / h), y1 = Math.max(y0 + 1, (int) ((long) (y + 1) * ih / h));
            for (int x = 0; x < w; x++) {
                int x0 = (int) ((long) x * iw / w), x1 = Math.max(x0 + 1, (int) ((long) (x + 1) * iw / w));
                long a = 0, r = 0, g = 0, b = 0, r0 = 0, g0 = 0, b0 = 0;
                for (int sy = y0; sy < y1; sy++) for (int sx = x0; sx < x1; sx++) {
                    int p = in.getPixelRGBA(sx, sy), pa = p >>> 24, pr = p & 255, pg = p >> 8 & 255, pb = p >> 16 & 255;
                    a += pa; r += (long) pr * pa; g += (long) pg * pa; b += (long) pb * pa;
                    r0 += pr; g0 += pg; b0 += pb;
                }
                int n = (y1 - y0) * (x1 - x0);
                int cr, cg, cb;
                if (a == 0) { cr = (int) (r0 / n); cg = (int) (g0 / n); cb = (int) (b0 / n); }
                else { cr = (int) ((r + a / 2) / a); cg = (int) ((g + a / 2) / a); cb = (int) ((b + a / 2) / a); }
                out.setPixelRGBA(x, y, (int) ((a + n / 2) / n) << 24 | cb << 16 | cg << 8 | cr);
            }
        }
        return out;
    }
}
