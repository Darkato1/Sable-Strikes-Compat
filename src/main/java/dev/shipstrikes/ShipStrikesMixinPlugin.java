package dev.shipstrikes;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Every target mod is optional: a mixin in sub-package {@code mixin.<name>} only applies when that mod is loaded. */
public final class ShipStrikesMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String rest = mixinClassName.substring("dev.shipstrikes.mixin.".length());
        return switch (rest.substring(0, rest.indexOf('.'))) {
            case "bettercombat" -> loaded("bettercombat");
            case "fauna" -> loaded("faunaengine");
            case "bookofdragons" -> loaded("bookofdragons");
            case "playabledragons" -> loaded("playabledragons");
            case "saintsdragons" -> loaded("saintsdragons");
            default -> true;
        };
    }

    private static boolean loaded(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
