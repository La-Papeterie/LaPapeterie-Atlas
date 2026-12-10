package fr.lapapeterie.atlas.mixin;

import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TextureAtlasSprite.class)
public interface TextureAtlasSpriteInvoker {
    @Invoker("<init>")
    static TextureAtlasSprite pa$create(ResourceLocation atlas, SpriteContents c, int atlasW, int atlasH, int x, int y) {
        throw new AssertionError();
    }
}
