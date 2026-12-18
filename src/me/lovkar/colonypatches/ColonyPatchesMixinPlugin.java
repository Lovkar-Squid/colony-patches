package me.lovkar.colonypatches;

import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mixin plugin: applies each fix's mixins only when the mods it patches are installed, so a game without them
 * loads no mixin for them and logs no warning about a missing target class. The log says once per fix whether
 * it is on, and names each class it patches when that class loads.
 */
public final class ColonyPatchesMixinPlugin implements IMixinConfigPlugin {
    /** Mixin (relative to this package) -> the mod ids it needs. */
    private static final Map<String, List<String>> NEEDS = Map.of(
            "compat.CornCropMixin", List.of("minecolonies_compatibility", "culturaldelights"),
            "minecolonies.GetColonyInfoMessageMixin", List.of("minecolonies"),
            "minecolonies.CreateColonyMessageMixin", List.of("minecolonies"),
            "arsnouveau.ChimeraLeapRamGoalMixin", List.of("ars_nouveau"),
            "safepaths.PathCreationEventMixin", List.of("safepaths"));
    private static final Logger LOG = LoggerFactory.getLogger("Colony Patches");
    private static final Set<String> TOLD = ConcurrentHashMap.newKeySet();

    @Override
    public boolean shouldApplyMixin(final String targetClassName, final String mixinClassName) {
        final String mixin = shortName(mixinClassName);
        final List<String> mods = NEEDS.get(mixin);
        final boolean apply = mods == null || mods.stream().allMatch(ColonyPatchesMixinPlugin::installed);
        if (TOLD.add(mixin)) {
            if (apply) {
                LOG.info("Fix {} is on", mixin);
            } else {
                LOG.info("Fix {} is off: {} not installed", mixin,
                        String.join(", ", mods.stream().filter(m -> !installed(m)).toList()));
            }
        }
        return apply;
    }

    private static String shortName(final String mixinClassName) {
        return mixinClassName.substring(mixinClassName.indexOf(".mixin.") + ".mixin.".length());
    }

    private static boolean installed(final String modId) {
        final LoadingModList list = LoadingModList.get();
        return list != null && list.getModFileById(modId) != null;
    }

    @Override
    public void onLoad(final String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(final Set<String> myTargets, final Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(final String targetClassName, final ClassNode targetClass, final String mixinClassName, final IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(final String targetClassName, final ClassNode targetClass, final String mixinClassName, final IMixinInfo mixinInfo) {
        LOG.info("Fix {} applied to {}", shortName(mixinClassName), targetClassName);
    }
}
