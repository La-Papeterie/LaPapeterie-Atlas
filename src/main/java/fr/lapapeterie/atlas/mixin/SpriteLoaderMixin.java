package fr.lapapeterie.atlas.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.NativeImage;
import fr.lapapeterie.atlas.AtlasPages;
import fr.lapapeterie.atlas.PageStitcher;
import fr.lapapeterie.atlas.TextureLimiter;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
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

    @WrapOperation(method = "loadSprite", at = @At(value = "NEW", target = "(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/resources/metadata/animation/FrameSize;Lcom/mojang/blaze3d/platform/NativeImage;Lnet/minecraft/client/resources/metadata/animation/AnimationMetadataSection;)Lnet/minecraft/client/renderer/texture/SpriteContents;"))
    private static SpriteContents pa$limit(ResourceLocation name, FrameSize size, NativeImage img, AnimationMetadataSection anim,
                                           Operation<SpriteContents> original) {
        return TextureLimiter.limit(name, size, img, anim);
    }
}
