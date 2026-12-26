package codes.castled.crowbar.bootstrap;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

import java.util.Collections;
import java.util.List;

/**
 * Resolves, once per game launch, which packaged Fabric adapter serves the running Minecraft
 * version. Both the mixin gate and the client entrypoint ask here, so a jar can never apply one
 * adapter's mixins and start another adapter's code.
 */
final class FabricAdapters {
    private static volatile Selection selection;

    private FabricAdapters() {
    }

    static Selection current() {
        Selection result = selection;
        if (result == null) {
            synchronized (FabricAdapters.class) {
                result = selection;
                if (result == null) {
                    result = resolve();
                    selection = result;
                }
            }
        }
        return result;
    }

    private static Selection resolve() {
        String minecraftVersion = "unknown";
        try {
            ModContainer minecraft = FabricLoader.getInstance()
                    .getModContainer("minecraft")
                    .orElseThrow(() -> new IllegalStateException(
                            "Fabric Loader did not expose the Minecraft version."));
            Version version = minecraft.getMetadata().getVersion();
            minecraftVersion = version.getFriendlyString();

            List<FabricAdapter> adapters = FabricAdapterSelector.readIndex(FabricAdapters.class.getClassLoader());
            FabricAdapter selected = FabricAdapterSelector.select(
                    adapters,
                    minecraftVersion,
                    (ignored, predicate) -> matches(version, predicate));
            return new Selection(minecraftVersion, adapters, selected, null);
        } catch (Exception | LinkageError exception) {
            return new Selection(minecraftVersion, Collections.emptyList(), null, exception);
        }
    }

    static boolean matches(Version version, String predicate) {
        try {
            return VersionPredicate.parse(predicate).test(version);
        } catch (VersionParsingException exception) {
            throw new IllegalStateException(
                    "The Fabric adapter index has an unreadable Minecraft range: " + predicate,
                    exception);
        }
    }

    static final class Selection {
        private final String minecraftVersion;
        private final List<FabricAdapter> adapters;
        private final FabricAdapter selected;
        private final Throwable failure;

        private Selection(String minecraftVersion, List<FabricAdapter> adapters, FabricAdapter selected, Throwable failure) {
            this.minecraftVersion = minecraftVersion;
            this.adapters = adapters;
            this.selected = selected;
            this.failure = failure;
        }

        String minecraftVersion() {
            return this.minecraftVersion;
        }

        FabricAdapter selected() {
            return this.selected;
        }

        IllegalStateException unavailable() {
            if (this.failure != null) {
                return new IllegalStateException(
                        "CrowBar could not choose a Fabric adapter for Minecraft " + this.minecraftVersion + ".",
                        this.failure);
            }
            return new IllegalStateException(
                    "This CrowBar jar does not support Minecraft " + this.minecraftVersion
                            + " on Fabric. It supports: " + FabricAdapterSelector.describe(this.adapters) + ".");
        }
    }
}
