package codes.castled.crowbar.bootstrap;

/**
 * One Minecraft-version-specific Fabric adapter packaged in the universal jar, as described by
 * the adapter index the build generates.
 */
final class FabricAdapter {
    private final String tag;
    private final String minecraft;
    private final String entrypoint;
    private final String mixinPackage;

    FabricAdapter(String tag, String minecraft, String entrypoint, String mixinPackage) {
        this.tag = tag;
        this.minecraft = minecraft;
        this.entrypoint = entrypoint;
        this.mixinPackage = stripTrailingDots(mixinPackage);
    }

    String tag() {
        return this.tag;
    }

    /** The Fabric version predicate of the Minecraft releases this adapter serves. */
    String minecraft() {
        return this.minecraft;
    }

    /** The adapter's relocated client entrypoint class. */
    String entrypoint() {
        return this.entrypoint;
    }

    /** Whether a mixin config's package (possibly dot-terminated, as Mixin reports it) is this adapter's. */
    boolean ownsMixinPackage(String mixinPackage) {
        return this.mixinPackage.equals(stripTrailingDots(mixinPackage));
    }

    private static String stripTrailingDots(String packageName) {
        String result = packageName.trim();
        while (result.endsWith(".")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    @Override
    public String toString() {
        return this.tag + " (Minecraft " + this.minecraft + ")";
    }
}
