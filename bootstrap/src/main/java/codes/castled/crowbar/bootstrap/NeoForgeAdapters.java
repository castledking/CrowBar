package codes.castled.crowbar.bootstrap;

import net.neoforged.fml.loading.FMLLoader;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Resolves the bundled NeoForge adapter for the running Minecraft release once and caches the
 * decision for both the mixin gate and the mod bootstrap.
 */
final class NeoForgeAdapters {
    private static volatile Selection cached;

    private NeoForgeAdapters() {
    }

    static Selection current() {
        Selection existing = cached;
        if (existing != null) {
            return existing;
        }
        Selection resolved = resolve();
        cached = resolved;
        return resolved;
    }

    private static Selection resolve() {
        String minecraftVersion = detectMinecraftVersion();
        List<NeoForgeAdapter> adapters;
        try {
            adapters = NeoForgeAdapterSelector.readIndex(NeoForgeAdapters.class.getClassLoader());
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "CrowBar could not read its NeoForge adapter index.",
                    exception);
        }
        NeoForgeAdapter selected = NeoForgeAdapterSelector.select(adapters, minecraftVersion);
        return new Selection(minecraftVersion, adapters, selected);
    }

    /**
     * Reads the running Minecraft version from FML, which moved it between the releases served:
     * FML 10 (NeoForge 21.9 and later) keeps it on the {@code FMLLoader.getCurrent()} instance,
     * earlier FML on the static {@code FMLLoader.versionInfo()}. Both are reached reflectively so
     * that neither shape is linked against a loader that lacks it. Minecraft's own version object
     * is the last resort.
     */
    static String detectMinecraftVersion() {
        String version = versionInfoMcVersion(invoke(invoke(FMLLoader.class, null, "getCurrent"), "getVersionInfo"));
        if (version == null) {
            version = versionInfoMcVersion(invoke(FMLLoader.class, null, "versionInfo"));
        }
        if (version == null) {
            version = versionInfoMcVersion(invoke(FMLLoader.class, null, "getVersionInfo"));
        }
        if (version == null) {
            version = sharedConstantsMcVersion();
        }
        if (version == null) {
            throw new IllegalStateException("CrowBar could not determine the running Minecraft version on NeoForge.");
        }
        return version;
    }

    private static String sharedConstantsMcVersion() {
        try {
            Class<?> sharedConstants = Class.forName("net.minecraft.SharedConstants");
            Object worldVersion = invoke(sharedConstants, null, "getCurrentVersion");
            if (worldVersion == null) {
                return null;
            }
            String name = textOf(invoke(worldVersion, "name"));
            if (name == null) {
                name = textOf(invoke(worldVersion, "getName"));
            }
            return name;
        } catch (ClassNotFoundException ignored) {
            return null;
        }
    }

    private static String versionInfoMcVersion(Object versionInfo) {
        if (versionInfo == null) {
            return null;
        }
        String version = textOf(invoke(versionInfo, "mcVersion"));
        if (version == null) {
            version = textOf(fieldValue(versionInfo, "mcVersion"));
        }
        return version;
    }

    private static String textOf(Object value) {
        return value == null || value.toString().isEmpty() ? null : value.toString();
    }

    private static Object invoke(Object target, String method) {
        return target == null ? null : invoke(target.getClass(), target, method);
    }

    private static Object invoke(Class<?> owner, Object target, String method) {
        try {
            Method found = owner.getMethod(method);
            return found.invoke(target);
        } catch (ReflectiveOperationException | RuntimeException absent) {
            return null;
        }
    }

    private static Object fieldValue(Object target, String field) {
        try {
            Field found = target.getClass().getField(field);
            return found.get(target);
        } catch (ReflectiveOperationException | RuntimeException absent) {
            return null;
        }
    }

    static final class Selection {
        private final String minecraftVersion;
        private final List<NeoForgeAdapter> adapters;
        private final NeoForgeAdapter selected;

        Selection(String minecraftVersion, List<NeoForgeAdapter> adapters, NeoForgeAdapter selected) {
            this.minecraftVersion = minecraftVersion;
            this.adapters = adapters;
            this.selected = selected;
        }

        String minecraftVersion() {
            return this.minecraftVersion;
        }

        NeoForgeAdapter selected() {
            return this.selected;
        }

        IllegalStateException unavailable() {
            return new IllegalStateException(
                    "CrowBar does not support Minecraft " + this.minecraftVersion
                            + " on NeoForge. Bundled adapters cover: " + NeoForgeAdapterSelector.describe(this.adapters) + ".");
        }
    }
}
