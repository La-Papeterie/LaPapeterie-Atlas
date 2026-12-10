package fr.lapapeterie.atlas;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import fr.lapapeterie.atlas.mixin.NativeImageAccessor;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * État de l'atlas des blocs découpé en pages.
 * Chaque page est une couche d'un GL_TEXTURE_2D_ARRAY. Un sprite de la page p
 * reçoit u = 2p + u_local (u_local dans [0,1]) : le shader retrouve p = floor(u/2).
 */
public final class AtlasPages {
    public static final Logger LOG = LoggerFactory.getLogger("LaPapeterie-Atlas");
    public static final ResourceLocation BLOCKS = TextureAtlas.LOCATION_BLOCKS;
    /** Unité de texture réservée au tableau. */
    public static final int UNIT = 12;

    public record Layout(int pages, int width, int height, int mipLevel) {}

    /** Calculé pendant l'assemblage (thread de chargement), appliqué à l'envoi. */
    private static volatile Layout pending;
    private static Layout active;
    private static int arrayId = -1;
    private static int atlasId = -1;
    private static boolean uploading;

    private AtlasPages() {}

    public static void setPending(Layout l) { pending = l; }
    public static boolean isActive() { return active != null; }
    public static Layout layout() { return active; }
    public static int arrayId() { return arrayId; }
    public static int atlasId() { return atlasId; }
    public static boolean uploading() { return uploading; }
    public static void setUploading(boolean b) { uploading = b && active != null; }

    /** Appelé au début de TextureAtlas.upload pour l'atlas des blocs (thread de rendu). */
    public static void beginAtlasUpload(int glId, int width, int height) {
        Layout l = pending;
        pending = null;
        if (arrayId != -1) { GL11.glDeleteTextures(arrayId); arrayId = -1; }
        active = null;
        atlasId = glId;
        fr.lapapeterie.atlas.compat.SodiumCompat.forgetPrograms();
        if (l == null || l.width() != width || l.height() != height) return;
        arrayId = GL11.glGenTextures();
        GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, arrayId);
        GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL12.GL_TEXTURE_MAX_LEVEL, l.mipLevel());
        GL11.glTexParameterf(GL30.GL_TEXTURE_2D_ARRAY, GL12.GL_TEXTURE_MIN_LOD, 0f);
        GL11.glTexParameterf(GL30.GL_TEXTURE_2D_ARRAY, GL12.GL_TEXTURE_MAX_LOD, l.mipLevel());
        GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_MIN_FILTER,
                l.mipLevel() > 0 ? GL11.GL_NEAREST_MIPMAP_LINEAR : GL11.GL_NEAREST);
        GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        for (int lv = 0; lv <= l.mipLevel(); lv++) {
            GL12.glTexImage3D(GL30.GL_TEXTURE_2D_ARRAY, lv, GL11.GL_RGBA8, l.width() >> lv, l.height() >> lv,
                    l.pages(), 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (java.nio.ByteBuffer) null);
        }
        active = l;
        LOG.info("Atlas des blocs découpé : {} pages de {}x{} (mipmaps {}), tableau GL {}",
                l.pages(), l.width(), l.height(), l.mipLevel(), arrayId);
    }

    /** Envoie un morceau de sprite dans la bonne couche. x est la coordonnée « virtuelle » (page*2*largeur + x). */
    public static void uploadToArray(NativeImage img, int level, int x, int y, int skipX, int skipY, int w, int h) {
        Layout l = active;
        int wl = Math.max(1, l.width() >> level);
        int page = x / (2 * wl);
        int lx = x - page * 2 * wl;
        GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, arrayId);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, img.getWidth());
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_PIXELS, skipX);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_ROWS, skipY);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, img.format().components());
        GL12.glTexSubImage3D(GL30.GL_TEXTURE_2D_ARRAY, level, lx, y, page, w, h, 1,
                img.format().glFormat(), GL11.GL_UNSIGNED_BYTE, ((NativeImageAccessor) (Object) img).pa$pixels());
        GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_ROWS, 0);
    }

    /** Débogage : -Dlapapeterie.atlas.dump=true écrit chaque page dans debug/atlas_page_N.png. */
    public static void dumpIfAsked() {
        if (active == null || !Boolean.getBoolean("lapapeterie.atlas.dump")) return;
        java.nio.file.Path dir = net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("debug");
        try {
            java.nio.file.Files.createDirectories(dir);
            for (int p = 0; p < active.pages(); p++) {
                try (NativeImage img = new NativeImage(active.width(), active.height(), false)) {
                    GlStateManager._pixelStore(GL11.GL_PACK_ALIGNMENT, 4);
                    org.lwjgl.opengl.GL45.nglGetTextureSubImage(arrayId, 0, 0, 0, p, active.width(), active.height(), 1,
                            GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, active.width() * active.height() * 4,
                            ((NativeImageAccessor) (Object) img).pa$pixels());
                    img.writeToFile(dir.resolve("atlas_page_" + p + ".png"));
                }
            }
            LOG.info("Pages écrites dans {}", dir);
        } catch (Exception e) { LOG.warn("Écriture des pages impossible", e); }
    }

    /** Lie le tableau sur l'unité réservée sans déranger le cache de GlStateManager. */
    public static void bindArray() {
        int prev = GlStateManager._getActiveTexture();
        GL13.glActiveTexture(GL13.GL_TEXTURE0 + UNIT);
        GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, arrayId);
        GL13.glActiveTexture(prev);
    }
}
