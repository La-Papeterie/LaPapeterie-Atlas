package fr.lapapeterie.atlas.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import fr.lapapeterie.atlas.AtlasPages;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SpriteContents.class)
public class SpriteContentsMixin {
    @Redirect(method = "upload", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;upload(IIIIIIIZZ)V"))
    private void pa$upload(NativeImage img, int level, int x, int y, int sx, int sy, int w, int h, boolean mip, boolean close) {
        if (AtlasPages.uploading()) AtlasPages.uploadToArray(img, level, x, y, sx, sy, w, h);
        else img.upload(level, x, y, sx, sy, w, h, mip, close);
    }
}
