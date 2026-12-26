package codes.castled.crowbar.bootstrap;

import net.fabricmc.api.ClientModInitializer;

import java.util.List;

/**
 * The universal jar's Fabric client entrypoint: starts the packaged adapter built for the
 * running Minecraft version, and no other.
 */
public final class UniversalFabricBootstrap implements ClientModInitializer {
    /**
     * When true, loads every class the selected adapter's mixins target during startup. Mixins
     * otherwise apply lazily, the first time the game touches a target, so a broken injection
     * point would stay hidden until that moment. Runtime smoke tests set this.
     */
    static final String VERIFY_MIXINS_PROPERTY = "crowbar.verifyMixins";

    @Override
    public void onInitializeClient() {
        FabricAdapters.Selection selection = FabricAdapters.current();
        FabricAdapter adapter = selection.selected();
        if (adapter == null) {
            throw selection.unavailable();
        }

        try {
            Object candidate = Class.forName(adapter.entrypoint(), true, this.getClass().getClassLoader())
                    .getDeclaredConstructor()
                    .newInstance();
            if (!(candidate instanceof ClientModInitializer)) {
                throw new IllegalStateException(
                        "Fabric adapter " + adapter.entrypoint() + " does not implement ClientModInitializer.");
            }
            ((ClientModInitializer) candidate).onInitializeClient();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Could not load the CrowBar Fabric adapter " + adapter
                            + " for Minecraft " + selection.minecraftVersion() + ".",
                    exception);
        }

        if (Boolean.getBoolean(VERIFY_MIXINS_PROPERTY)) {
            verifyMixins(adapter);
        }
    }

    private void verifyMixins(FabricAdapter adapter) {
        List<String> targets = AdapterMixinGate.appliedTargets();
        if (targets.isEmpty()) {
            throw new IllegalStateException("No CrowBar mixins were enabled for " + adapter + ".");
        }
        ClassLoader loader = this.getClass().getClassLoader();
        for (String target : targets) {
            try {
                // Loading without initializing still runs the mixin transformer.
                Class.forName(target, false, loader);
            } catch (ClassNotFoundException exception) {
                throw new IllegalStateException("Mixin target " + target + " is missing.", exception);
            }
        }
        System.out.println("CrowBar verified " + targets.size() + " mixin target(s) for " + adapter + ".");
    }
}
