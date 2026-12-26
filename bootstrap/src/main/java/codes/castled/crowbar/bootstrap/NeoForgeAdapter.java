package codes.castled.crowbar.bootstrap;

/**
 * One Minecraft-version-specific NeoForge adapter packaged in the universal jar, as described by
 * the adapter index the build generates.
 */
final class NeoForgeAdapter {
    private final String tag;
    private final String minecraft;
    private final String entrypoint;
    private final String mixinPackage;

    NeoForgeAdapter(String tag, String minecraft, String entrypoint, String mixinPackage) {
        this.tag = tag;
        this.minecraft = minecraft;
        this.entrypoint = entrypoint;
        this.mixinPackage = stripTrailingDots(mixinPackage);
    }

    String tag() {
        return this.tag;
    }

    /** The Maven-style Minecraft version range this adapter serves, such as {@code [26.3,26.4)}. */
    String minecraft() {
        return this.minecraft;
    }

    String entrypoint() {
        return this.entrypoint;
    }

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
