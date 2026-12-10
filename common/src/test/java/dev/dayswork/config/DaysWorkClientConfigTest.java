package dev.dayswork.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Each player's display settings, from config/dayswork-client.json. */
class DaysWorkClientConfigTest {

    @Test
    void statusIconsShowByDefault() {
        List<String> warnings = new ArrayList<>();
        assertTrue(DaysWorkClientConfig.parse("{}", warnings::add).showStatusIcons());
        assertEquals(List.of(), warnings);
    }

    @Test
    void statusIconsCanBeTurnedOff() {
        List<String> warnings = new ArrayList<>();
        assertFalse(DaysWorkClientConfig.parse("{\"show_status_icons\": false}", warnings::add)
                .showStatusIcons());
        assertEquals(List.of(), warnings);
    }

    @Test
    void aBadFileMeansTheDefaultsWithAWarning() {
        List<String> warnings = new ArrayList<>();
        assertEquals(
                DaysWorkClientConfig.DEFAULTS, DaysWorkClientConfig.parse("{\"show_status_icons\": 3}", warnings::add));
        assertEquals(DaysWorkClientConfig.DEFAULTS, DaysWorkClientConfig.parse("{", warnings::add));
        assertEquals(2, warnings.size());
    }

    @Test
    void theWrittenFileReadsBackTheSame() {
        assertEquals(
                DaysWorkClientConfig.DEFAULTS,
                DaysWorkClientConfig.parse(DaysWorkClientConfig.toJson(DaysWorkClientConfig.DEFAULTS), message -> {}));
    }
}
