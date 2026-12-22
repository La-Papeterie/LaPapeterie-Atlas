package fr.lapapeterie.atlas.mixin;

import com.mojang.blaze3d.platform.TextureUtil;
import fr.lapapeterie.atlas.AtlasPages;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
public abstract class TextureAtlasMixin extends AbstractTexture {
    @Shadow public abstract ResourceLocation location();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void pa$init(ResourceLocation id, CallbackInfo ci) { fr.lapapeterie.atlas.TextureLimiter.init(); }

    @Inject(method = "upload", at = @At("HEAD"))
    private void pa$beginUpload(SpriteLoader.Preparations p, CallbackInfo ci) {
        if (AtlasPages.BLOCKS.equals(location())) {
            AtlasPages.beginAtlasUpload(getId(), p.width(), p.height());
            AtlasPages.setUploading(true);
        }
    }

    @Inject(method = "upload", at = @At("TAIL"))
    private void pa$endUpload(SpriteLoader.Preparations p, CallbackInfo ci) {
        AtlasPages.setUploading(false);
        if (AtlasPages.BLOCKS.equals(location())) AtlasPages.dumpIfAsked();
    }

    /** En mode pages, la texture 2D d'origine ne sert plus : 1x1 au lieu d'une page entière. */
    @Redirect(method = "upload", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/TextureUtil;prepareImage(IIII)V"))
    private void pa$prepare(int id, int mip, int w, int h) {
        if (AtlasPages.uploading()) TextureUtil.prepareImage(id, 0, 1, 1);
        else TextureUtil.prepareImage(id, mip, w, h);
    }

    @Inject(method = "cycleAnimationFrames", at = @At("HEAD"))
    private void pa$beginAnim(CallbackInfo ci) {
        if (AtlasPages.BLOCKS.equals(location())) {
            fr.lapapeterie.atlas.compat.IrisCompat.tick();
            AtlasPages.setUploading(true);
        }
    }

    @Inject(method = "cycleAnimationFrames", at = @At("TAIL"))
    private void pa$endAnim(CallbackInfo ci) {
        AtlasPages.setUploading(false);
    }
}
