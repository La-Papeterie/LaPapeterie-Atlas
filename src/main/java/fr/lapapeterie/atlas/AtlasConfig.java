package fr.lapapeterie.atlas;

import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * config/lapapeterie_atlas.properties
 * pageSize = taille max d'une page (0 = limite du GPU)
 * maxTexture, maxItemTexture = taille max d'une texture de bloc ou d'objet, en pixels (auto = selon la mémoire vidéo, 0 = aucune limite)
 * mipmaps  = niveaux de mipmaps minimum de l'atlas des blocs
 * shadowInterval = images entre deux tris des chunks pour les ombres (1 = à chaque image, comme Iris)
 * mapThreads = fils de calcul laissés à la carte 3D Diorama
 * skipPbr  = retire de l'atlas les cartes PBR (_n, _s) : Iris les charge à part.
 */
public final class AtlasConfig {
    private static Properties props;
    private AtlasConfig() {}

    private static synchronized Properties props() {
        if (props == null) {
            props = new Properties();
            props.setProperty("pageSize", "0");
            props.setProperty("skipPbr", "true");
            props.setProperty("maxTexture", "auto");
            props.setProperty("maxItemTexture", "auto");
            props.setProperty("mipmaps", "4");
            props.setProperty("shadowInterval", "3");
            props.setProperty("mapThreads", "1");
            Path f = FabricLoader.getInstance().getConfigDir().resolve("lapapeterie_atlas.properties");
            try {
                if (Files.exists(f)) try (Reader r = Files.newBufferedReader(f)) { props.load(r); }
                try (Writer wr = Files.newBufferedWriter(f)) {
                    props.store(wr, "pageSize : taille max d'une page (puissance de 2, 0 = limite du GPU). "
                            + "maxTexture / maxItemTexture : taille max d'une texture (auto = selon la memoire video, 0 = aucune limite). "
                            + "mipmaps : niveaux minimum. shadowInterval : images entre deux tris des chunks pour les ombres (1 = a chaque image). mapThreads : fils de calcul de la carte 3D. skipPbr : retire les cartes _n/_s de l'atlas des blocs (Iris les charge à part).");
                }
            } catch (Exception e) {
                AtlasPages.LOG.warn("Config illisible, valeurs par défaut", e);
            }
        }
        return props;
    }

    public static int pageSize(int gpuMax) {
        int v;
        try { v = Integer.parseInt(props().getProperty("pageSize", "0").trim()); } catch (NumberFormatException e) { v = 0; }
        return v > 0 ? Math.min(Integer.highestOneBit(v), gpuMax) : gpuMax;
    }

    public static boolean skipPbr() {
        return Boolean.parseBoolean(props().getProperty("skipPbr", "true").trim());
    }

    public static int maxTexture(String key, int auto) {
        try { return Math.max(0, Integer.parseInt(props().getProperty(key, "auto").trim())); } catch (NumberFormatException e) { return auto; }
    }

    public static int mipmaps() {
        try { return Math.max(0, Math.min(4, Integer.parseInt(props().getProperty("mipmaps", "4").trim()))); } catch (NumberFormatException e) { return 4; }
    }

    private static int shadowInterval = -1;

    /** Lu à chaque image : gardé en mémoire. */
    public static int shadowInterval() {
        if (shadowInterval < 0) {
            try { shadowInterval = Math.max(1, Math.min(10, Integer.parseInt(props().getProperty("shadowInterval", "3").trim()))); }
            catch (NumberFormatException e) { shadowInterval = 3; }
        }
        return shadowInterval;
    }

    public static int mapThreads() {
        try { return Math.max(1, Integer.parseInt(props().getProperty("mapThreads", "1").trim())); } catch (NumberFormatException e) { return 1; }
    }
}
