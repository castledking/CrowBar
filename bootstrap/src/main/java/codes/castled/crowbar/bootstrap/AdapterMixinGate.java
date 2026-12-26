package codes.castled.crowbar.bootstrap;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Lets a Fabric mixin config apply only when it belongs to the adapter selected for the running
 * game. The universal jar declares one mixin config per bundled adapter; the others target class
 * names from another Minecraft release (intermediary names before 26.1, Mojang names from 26.1
 * on, renamed HUD classes, SDL3 input), so applying them would fail to find their targets.
 * Vetoing here happens before Mixin resolves any target class. Every method is implemented
 * rather than relying on interface defaults, so the gate also links against Mixin releases that
 * predate them.
 */
public final class AdapterMixinGate implements IMixinConfigPlugin {
    private static final Set<String> APPLIED_TARGETS = Collections.synchronizedSet(new LinkedHashSet<>());

    private boolean enabled;

    @Override
    public void onLoad(String mixinPackage) {
        FabricAdapter adapter = FabricAdapters.current().selected();
        this.enabled = adapter != null && adapter.ownsMixinPackage(mixinPackage);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return this.enabled && classExists(targetClassName);
    }

    private static boolean classExists(String className) {
        return AdapterMixinGate.class.getClassLoader().getResource(className.replace('.', '/') + ".class") != null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
        if (this.enabled) {
            APPLIED_TARGETS.addAll(myTargets);
        }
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

    /** The classes the selected adapter's mixins target, for verification at startup. */
    static List<String> appliedTargets() {
        synchronized (APPLIED_TARGETS) {
            return new ArrayList<>(APPLIED_TARGETS);
        }
    }
}
