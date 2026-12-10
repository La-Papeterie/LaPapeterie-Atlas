package fr.lapapeterie.atlas.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import fr.lapapeterie.atlas.AtlasPages;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(ShaderInstance.class)
public class ShaderInstanceMixin {
    @Shadow @Final private Map<String, Object> samplerMap;
    @Shadow @Final private int programId;
    @Unique private int pa$locPaged = -2;

    @Inject(method = "apply", at = @At("TAIL"))
    private void pa$apply(CallbackInfo ci) {
        if (pa$locPaged == -2) {
            pa$locPaged = GlStateManager._glGetUniformLocation(programId, "PaPaged");
            int a = GlStateManager._glGetUniformLocation(programId, "PaAtlas");
            if (a >= 0) GlStateManager._glUniform1i(a, AtlasPages.UNIT);
        }
        if (pa$locPaged < 0) return;
        boolean paged = false;
        if (AtlasPages.isActive()) {
            Object o = samplerMap.get("Sampler0");
            int id = -1;
            if (o instanceof RenderTarget rt) id = rt.getColorTextureId();
            else if (o instanceof AbstractTexture t) id = t.getId();
            else if (o instanceof Integer i) id = i;
            paged = id == AtlasPages.atlasId();
        }
        if (paged) AtlasPages.bindArray();
        GlStateManager._glUniform1i(pa$locPaged, paged ? 1 : 0);
    }
}
