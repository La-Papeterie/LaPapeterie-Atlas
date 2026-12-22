package fr.lapapeterie.atlas.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/** N'applique les mixins d'un autre mod que si ce mod est installé. */
public class AtlasMixinPlugin implements IMixinConfigPlugin {
    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        FabricLoader mods = FabricLoader.getInstance();
        if (mixin.endsWith("PassengerRenderHooksMixin")) return mods.isModLoaded("mtr_ai_passengers");
        if (mixin.endsWith("MapLevelMixin")) return mods.isModLoaded("diorama");
        if (mixin.endsWith("MapLimiterMixin")) return mods.isModLoaded("xaeroworldmap");
        if (mixin.contains(".ombres.")) return mods.isModLoaded("sodium") && mods.isModLoaded("iris");
        if (mixin.contains(".mtr.")) return mods.isModLoaded("mtr");
        return !mixin.contains(".sodium.") || mods.isModLoaded("sodium");
    }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode c, String m, IMixinInfo i) {}
}
