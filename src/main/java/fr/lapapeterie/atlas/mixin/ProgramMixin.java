package fr.lapapeterie.atlas.mixin;

import com.mojang.blaze3d.shaders.Program;
import fr.lapapeterie.atlas.ShaderPatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Mixin(Program.class)
public class ProgramMixin {
    @ModifyArg(method = "compileShaderInternal", index = 1, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/platform/GlStateManager;glShaderSource(ILjava/util/List;)V"))
    private static List<String> pa$patch(List<String> src) {
        return ShaderPatcher.patch(src);
    }
}
