package codes.castled.crowbar.bootstrap;

import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NeoForgeAdapterSelectorTest {
    @Test
    void matchesMavenRanges() {
        assertTrue(NeoForgeAdapterSelector.matchesRange("1.21", "[1.21,1.21.2)"));
        assertTrue(NeoForgeAdapterSelector.matchesRange("1.21.1", "[1.21,1.21.2)"));
        assertFalse(NeoForgeAdapterSelector.matchesRange("1.21.2", "[1.21,1.21.2)"));
        assertTrue(NeoForgeAdapterSelector.matchesRange("1.21.11", "[1.21.11,1.22.0)"));
        assertFalse(NeoForgeAdapterSelector.matchesRange("1.21.10", "[1.21.11,1.22.0)"));
        assertTrue(NeoForgeAdapterSelector.matchesRange("26.4", "[26.4,26.5)"));
        assertTrue(NeoForgeAdapterSelector.matchesRange("26.4.1", "[26.4,26.5)"));
        assertFalse(NeoForgeAdapterSelector.matchesRange("26.3", "[26.4,26.5)"));
        assertFalse(NeoForgeAdapterSelector.matchesRange("26.5", "[26.4,26.5)"));
        assertTrue(NeoForgeAdapterSelector.matchesRange("26.3.1", "[26.3,26.4)"));
    }

    @Test
    void matchesUnionRanges() {
        String union = "[1.21,1.21.2),[26.4,26.5)";
        assertTrue(NeoForgeAdapterSelector.matchesRange("1.21.1", union));
        assertTrue(NeoForgeAdapterSelector.matchesRange("26.4.1", union));
        assertFalse(NeoForgeAdapterSelector.matchesRange("1.21.5", union));
    }

    @Test
    void versionCompareIsNumeric() {
        assertTrue(NeoForgeAdapterSelector.compareVersions("1.21.11", "1.21.9") > 0);
        assertTrue(NeoForgeAdapterSelector.compareVersions("26.4", "26.4.0") == 0);
        assertTrue(NeoForgeAdapterSelector.compareVersions("1.21", "1.21.1") < 0);
    }

    @Test
    void selectsFirstMatchingAdapter() throws Exception {
        Properties properties = new Properties();
        properties.setProperty("adapters", "neoforge26_4,neoforge26_3");
        properties.setProperty("adapter.neoforge26_4.minecraft", "[26.4,26.5)");
        properties.setProperty("adapter.neoforge26_4.entrypoint", "codes.castled.crowbar.neoforge26_4.CrowBarNeoForge");
        properties.setProperty("adapter.neoforge26_4.mixins", "codes.castled.crowbar.neoforge26_4.mixin");
        properties.setProperty("adapter.neoforge26_3.minecraft", "[26.3,26.4)");
        properties.setProperty("adapter.neoforge26_3.entrypoint", "codes.castled.crowbar.neoforge26_3.CrowBarNeoForge");
        properties.setProperty("adapter.neoforge26_3.mixins", "codes.castled.crowbar.neoforge26_3.mixin");

        var adapters = NeoForgeAdapterSelector.parse(properties);
        assertEquals("neoforge26_4", NeoForgeAdapterSelector.select(adapters, "26.4.1").tag());
        assertEquals("neoforge26_3", NeoForgeAdapterSelector.select(adapters, "26.3").tag());
        assertSame(null, NeoForgeAdapterSelector.select(adapters, "1.21.11"));
    }
}
