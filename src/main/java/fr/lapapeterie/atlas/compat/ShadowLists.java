package fr.lapapeterie.atlas.compat;

import fr.lapapeterie.atlas.AtlasConfig;
import net.irisshaders.iris.shadows.ShadowRenderingState;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Avec un shaderpack, Iris refait à chaque image le tri complet des chunks vus par le soleil, sans occlusion : c'est le plus gros
 * travail du processeur. La liste change très peu d'une image à l'autre : on la garde quelques images. L'ombre, elle, reste
 * redessinée à chaque image, à la bonne place.
 */
public final class ShadowLists {
    private static Object owner;
    private static int age;
    private static double x, y, z;
    private static float pitch, yaw;

    private ShadowLists() {}

    public static boolean inShadowPass() { return ShadowRenderingState.areShadowsCurrentlyBeingRendered(); }

    /** À appeler dès qu'une section disparaît : une liste gardée ne doit jamais pointer vers elle. */
    public static void invalidate() { owner = null; }

    /** Vrai si la liste de la dernière fois convient encore. */
    public static boolean reuse(Object manager, boolean chunksChanged) {
        int max = AtlasConfig.shadowInterval();
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 p = cam.getPosition();
        double moved = Mth.square(p.x - x) + Mth.square(p.y - y) + Mth.square(p.z - z);
        float turned = Math.abs(cam.getXRot() - pitch) + Math.abs(Mth.wrapDegrees(cam.getYRot() - yaw));
        boolean still = !chunksChanged && moved < 0.01 && turned < 0.5F;
        if (owner == manager && max > 1 && moved < 16.0 && turned < 6.0F && ++age < (still ? max * 4 : max)) return true;
        owner = manager;
        age = 0;
        x = p.x;
        y = p.y;
        z = p.z;
        pitch = cam.getXRot();
        yaw = cam.getYRot();
        return false;
    }
}
