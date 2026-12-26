package codes.castled.crowbar.bootstrap;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

import java.util.List;

/**
 * The universal jar's single NeoForge mod entrypoint: constructs the packaged adapter built for
 * the running Minecraft version (1.21-1.21.1 through 26.4.x) with this loader's mod event bus,
 * exactly as that adapter's own {@code @Mod} constructor would have been called.
 */
@Mod(value = UniversalNeoForgeBootstrap.MOD_ID, dist = Dist.CLIENT)
public final class UniversalNeoForgeBootstrap {
    public static final String MOD_ID = "crowbar";
    static final String VERIFY_MIXINS_PROPERTY = "crowbar.verifyMixins";

    public UniversalNeoForgeBootstrap(IEventBus modEventBus, ModContainer modContainer) {
        NeoForgeAdapters.Selection selection = NeoForgeAdapters.current();
        NeoForgeAdapter adapter = selection.selected();
        if (adapter == null) {
            throw selection.unavailable();
        }

        try {
            Class<?> entrypoint = Class.forName(adapter.entrypoint(), true, this.getClass().getClassLoader());
            entrypoint.getConstructor(IEventBus.class, ModContainer.class)
                    .newInstance(modEventBus, modContainer);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Could not load the CrowBar NeoForge adapter " + adapter
                            + " for Minecraft " + selection.minecraftVersion() + ".",
                    exception);
        }

        if (Boolean.getBoolean(VERIFY_MIXINS_PROPERTY)) {
            verifyMixins(adapter);
        }
    }

    private void verifyMixins(NeoForgeAdapter adapter) {
        List<String> targets = NeoForgeAdapterMixinGate.appliedTargets();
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
        System.out.println("CrowBar verified " + targets.size() + " NeoForge mixin target(s) for " + adapter + ".");
    }
}
