package org.bitwisemadness.dragonminezlore.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pins the {@code patchMode} value contract (issue #26): exactly the
 * three lowercase mode names validate, everything else - including the
 * old boolean's values - is rejected so the spec repairs it to the
 * default at load time.
 */
class PatchModeTest {

    @Test
    void theThreeModesAreValid() {
        assertTrue(PatchMode.isValidValue(PatchMode.ALWAYS));
        assertTrue(PatchMode.isValidValue(PatchMode.ONCE));
        assertTrue(PatchMode.isValidValue(PatchMode.OFF));
    }

    @Test
    void anythingElseIsRejected() {
        assertFalse(PatchMode.isValidValue("true"),
                "the old boolean's values must not validate");
        assertFalse(PatchMode.isValidValue("ONCE"),
                "the mode names are exact lowercase");
        assertFalse(PatchMode.isValidValue(""));
        assertFalse(PatchMode.isValidValue(null));
        assertFalse(PatchMode.isValidValue(Boolean.TRUE));
    }
}
