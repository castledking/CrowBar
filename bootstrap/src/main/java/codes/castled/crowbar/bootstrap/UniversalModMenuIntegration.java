package codes.castled.crowbar.bootstrap;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * The universal jar's Mod Menu entrypoint. Delegates to the selected Fabric adapter's own Mod
 * Menu integration (under its relocated package) without naming Minecraft's Screen type here.
 */
public final class UniversalModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        FabricAdapters.Selection selection = FabricAdapters.current();
        FabricAdapter adapter = selection.selected();
        if (adapter == null) {
            throw selection.unavailable();
        }
        try {
            String entrypoint = adapter.entrypoint();
            String adapterPackage = entrypoint.substring(0, entrypoint.lastIndexOf('.'));
            Class<?> integration = Class.forName(
                    adapterPackage + ".compat.CrowBarModMenuIntegration",
                    true,
                    this.getClass().getClassLoader());
            Object candidate = integration.getDeclaredConstructor().newInstance();
            return ((ModMenuApi) candidate).getModConfigScreenFactory();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Could not load the CrowBar Mod Menu integration for " + adapter + ".",
                    exception);
        }
    }
}
