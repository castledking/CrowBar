package codes.castled.crowbar.bootstrap;

import net.fabricmc.loader.api.Version;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class PackagedAdaptersTest {
    @ParameterizedTest
    @CsvSource({
        "1.21,21_0,21_0", "1.21.1,21_0,21_0", "1.21.2,21_2,", "1.21.3,21_2,21_2",
        "1.21.4,21_2,21_2", "1.21.5,21_2,21_2", "1.21.6,21_6,21_6", "1.21.7,21_6,21_6",
        "1.21.8,21_6,21_6", "1.21.9,21_9,21_9", "1.21.10,21_9,21_9", "1.21.11,21_9,21_11",
        "26.1,26_1,26_1", "26.1.1,26_1,26_1", "26.1.2,26_1,26_1", "26.2,26_2,26_2",
        "26.3,26_3,26_3", "26.4,26_4,26_4", "26.4.1,26_4,26_4", "1.20.6,,", "26.5,,"
    })
    void selectsExactlyOneCompatibleAdapter(String minecraft, String fabric, String neo) throws Exception {
        ClassLoader loader = getClass().getClassLoader();
        var version = Version.parse(minecraft);
        var fabrics = FabricAdapterSelector.readIndex(loader);
        var neos = NeoForgeAdapterSelector.readIndex(loader);
        var fabricSelection = fabrics.stream().filter(a -> FabricAdapters.matches(version, a.minecraft())).toList();
        var neoSelection = neos.stream().filter(a -> NeoForgeAdapterSelector.matchesRange(minecraft, a.minecraft())).toList();
        assertEquals(fabric == null ? 0 : 1, fabricSelection.size());
        assertEquals(neo == null ? 0 : 1, neoSelection.size());
        if (fabric != null) {
            var adapter = fabricSelection.getFirst();
            assertEquals("fabric" + fabric, adapter.tag());
            assertTrue(adapter.ownsMixinPackage("codes.castled.crowbar.fabric" + fabric + ".mixin."));
            assertNotNull(loader.getResource(adapter.entrypoint().replace('.', '/') + ".class"));
        }
        if (neo != null) {
            var adapter = neoSelection.getFirst();
            assertEquals("neoforge" + neo, adapter.tag());
            assertTrue(adapter.ownsMixinPackage("codes.castled.crowbar.neoforge" + neo + ".mixin."));
            assertNotNull(loader.getResource(adapter.entrypoint().replace('.', '/') + ".class"));
        }
    }
}
