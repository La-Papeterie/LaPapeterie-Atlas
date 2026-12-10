package fr.lapapeterie.atlas.compat;

import com.mojang.blaze3d.platform.GlStateManager;
import fr.lapapeterie.atlas.AtlasPages;
import fr.lapapeterie.atlas.ShaderPatcher;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

/**
 * Sodium range les UV en 15 bits dans [0,1]. Le numéro de page prend les bits de poids fort :
 * ceil(B/2) bits dans u, floor(B/2) dans v (B = bits nécessaires pour le nombre de pages).
 * Le shader de sommets recompose u = 2*page + u_local, comme en vanilla.
 */
public final class SodiumCompat {
    private static final ThreadLocal<int[]> PAGE = ThreadLocal.withInitial(() -> new int[1]);
    private static final Int2ObjectOpenHashMap<int[]> LOCS = new Int2ObjectOpenHashMap<>();

    private SodiumCompat() {}

    private static int bits() {
        AtlasPages.Layout l = AtlasPages.layout();
        return l == null || l.pages() <= 1 ? 0 : 32 - Integer.numberOfLeadingZeros(l.pages() - 1);
    }
    public static int bitsU() { return (bits() + 1) / 2; }
    public static int bitsV() { return bits() / 2; }

    /** Même arrondi que Sodium (décalage d'une unité vers le centre, signe dans le bit 15), sur 15-bits unités. */
    private static int encode(float center, float value, int bits, int pagePart) {
        int n = 1 << (15 - bits);
        int bias = value >= center ? -1 : 1;
        int q = Math.round(value * n) + bias;
        q = Math.max(0, Math.min(n - 1, q));
        return (pagePart << (15 - bits)) | q | ((bias >>> 31) << 15);
    }

    public static int encodeU(float center, float value) {
        int bu = bitsU();
        int p = bits() == 0 ? 0 : (int) Math.floor(center * 0.5f);
        PAGE.get()[0] = p;
        return encode(center - 2 * p, value - 2 * p, bu, p & ((1 << bu) - 1));
    }

    public static int encodeV(float center, float value) {
        int p = PAGE.get()[0];
        return encode(center, value, bitsV(), p >> bitsU());
    }

    /** Appelé quand Sodium prépare son shader de terrain (programme déjà lié). */
    public static void setupState() {
        int prog = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int[] loc = LOCS.computeIfAbsent(prog, p -> {
            int[] l = { GL20.glGetUniformLocation(p, "PaPaged"), GL20.glGetUniformLocation(p, "PaBitsU"),
                    GL20.glGetUniformLocation(p, "PaBitsV") };
            int a = GL20.glGetUniformLocation(p, "PaAtlas");
            if (a >= 0) GL20.glUniform1i(a, AtlasPages.UNIT);
            return l;
        });
        boolean on = AtlasPages.isActive();
        if (on) AtlasPages.bindArray();
        if (loc[0] >= 0) GL20.glUniform1i(loc[0], on ? 1 : 0);
        if (loc[1] >= 0) GL20.glUniform1i(loc[1], on ? bitsU() : 0);
        if (loc[2] >= 0) GL20.glUniform1i(loc[2], on ? bitsV() : 0);
    }

    public static void forgetPrograms() { LOCS.clear(); }

    /** Réécrit les sources GLSL de Sodium. */
    public static String patchSource(String path, String src) {
        if (path.endsWith("include/chunk_vertex.glsl")) {
            String a = src.indexOf("vec2 _get_texcoord()") >= 0 ? src : null;
            if (a == null) return src;
            int s = src.indexOf("vec2 _get_texcoord()");
            int e = src.indexOf("void _vert_init()");
            if (s < 0 || e < 0) return src;
            return src.substring(0, s) + """
                    uniform int PaBitsU;
                    uniform int PaBitsV;
                    vec2 _get_texcoord() {
                        uvec2 raw = a_TexCoord & TEXTURE_MAX_VALUE;
                        uvec2 sh = uvec2(TEXTURE_BITS) - uvec2(uint(PaBitsU), uint(PaBitsV));
                        uvec2 n = uvec2(1u) << sh;
                        uvec2 pg = raw >> sh;
                        vec2 local = vec2(raw & (n - 1u)) / vec2(n);
                        uint page = pg.x | (pg.y << uint(PaBitsU));
                        return vec2(local.x + 2.0 * float(page), local.y);
                    }
                    vec2 _get_texcoord_bias() {
                        vec2 scale = vec2(uvec2(1u) << uvec2(uint(PaBitsU), uint(PaBitsV)));
                        return mix(vec2(-1.0), vec2(1.0), bvec2(a_TexCoord >> TEXTURE_BITS)) * scale;
                    }

                    """ + src.substring(e);
        }
        if (path.endsWith("blocks/block_layer_opaque.fsh")) return ShaderPatcher.patchSampler(src, "u_BlockTex");
        return src;
    }
}
