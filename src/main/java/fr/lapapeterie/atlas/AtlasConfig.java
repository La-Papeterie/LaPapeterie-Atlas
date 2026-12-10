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
            Path f = FabricLoader.getInstance().getConfigDir().resolve("lapapeterie_atlas.properties");
            try {
                if (Files.exists(f)) try (Reader r = Files.newBufferedReader(f)) { props.load(r); }
                try (Writer wr = Files.newBufferedWriter(f)) {
                    props.store(wr, "pageSize : taille max d'une page (puissance de 2, 0 = limite du GPU). "
                            + "skipPbr : retire les cartes _n/_s de l'atlas des blocs (Iris les charge à part).");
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
}
