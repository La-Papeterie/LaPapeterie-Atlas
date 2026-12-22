package fr.lapapeterie.atlas.mixin;

import fr.lapapeterie.atlas.AtlasConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Diorama (carte 3D) prend un tiers des coeurs pour cuire ses tuiles pendant qu'on avance : la carte peut attendre, pas l'image. */
@Pseudo
@Mixin(targets = "dev.diorama.render.MapLevel", remap = false)
public class MapLevelMixin {
    @ModifyArg(method = "<clinit>", remap = false, index = 0, at = @At(value = "INVOKE", remap = false,
            target = "Ljava/util/concurrent/Executors;newFixedThreadPool(ILjava/util/concurrent/ThreadFactory;)Ljava/util/concurrent/ExecutorService;"))
    private static int pa$fewer(int threads) { return Math.min(threads, AtlasConfig.mapThreads()); }
}
