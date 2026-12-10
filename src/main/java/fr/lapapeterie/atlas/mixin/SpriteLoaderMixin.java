package fr.lapapeterie.atlas.mixin;

import fr.lapapeterie.atlas.AtlasPages;
import fr.lapapeterie.atlas.PageStitcher;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.Executor;

@Mixin(SpriteLoader.class)
public class SpriteLoaderMixin {
    @Shadow @Final private ResourceLocation location;
    @Shadow @Final private int maxSupportedTextureSize;

    @Inject(method = "stitch", at = @At("HEAD"), cancellable = true)
    private void pa$stitch(List<SpriteContents> contents, int mipLevel, Executor executor,
                           CallbackInfoReturnable<SpriteLoader.Preparations> cir) {
        if (AtlasPages.BLOCKS.equals(location))
            cir.setReturnValue(PageStitcher.stitch(location, contents, mipLevel, executor, maxSupportedTextureSize));
    }
}
