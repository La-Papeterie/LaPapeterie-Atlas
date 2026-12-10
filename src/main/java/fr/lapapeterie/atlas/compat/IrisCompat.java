package fr.lapapeterie.atlas.compat;

import fr.lapapeterie.atlas.AtlasPages;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.lang.reflect.Method;

/**
 * Les shaderpacks d'Iris lisent l'atlas avec leurs propres shaders et leur propre format de sommets :
 * tant qu'un shaderpack est actif, l'atlas reste en une seule page (repli).
 */
public final class IrisCompat {
    private static Object api;
    private static Method inUse;
    private static boolean reloadAsked;

    private IrisCompat() {}

    public static boolean shaderPackInUse() {
        if (!FabricLoader.getInstance().isModLoaded("iris")) return false;
        try {
            if (inUse == null) {
                Class<?> c = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                api = c.getMethod("getInstance").invoke(null);
                inUse = c.getMethod("isShaderPackInUse");
            }
            return (boolean) inUse.invoke(api);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Appelé à chaque tick : si un shaderpack vient d'être activé alors que l'atlas est en pages, on recharge. */
    public static void tick() {
        if (AtlasPages.isActive() && !reloadAsked && shaderPackInUse()) {
            reloadAsked = true;
            AtlasPages.LOG.info("Shaderpack Iris actif : rechargement de l'atlas en une seule page");
            Minecraft.getInstance().reloadResourcePacks();
        }
        if (!AtlasPages.isActive()) reloadAsked = false;
    }
}
