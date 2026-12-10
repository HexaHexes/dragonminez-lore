package org.bitwisemadness.dragonminezlore.lang;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/**
 * Pins the language bridge's source of truth (owner report: the
 * cross-mod lang merge let dmzsparking's values win): the jar's own
 * lang file is readable through {@link OwnLangOverrides} and carries
 * the contested display names, while keys this mod does not define
 * fall through to the merge result (null).
 */
class OwnLangOverridesTest {

    @Test
    void theContestedDisplayNamesAreServed() {
        assertEquals("SSJ 4 [GT] Limit Breaker", OwnLangOverrides.get(
                "race.dragonminez.saiyan.form.oozaru.supersaiyan4lb"),
                "the GT Limit Breaker must beat dmzsparking's value");
        assertEquals("SSJ 4 [D] Limit Breaker", OwnLangOverrides.get(
                "race.dragonminez.saiyan.form.supersaiyan."
                        + "supersaiyan4daimalb"),
                "the [D] Limit Breaker keeps its spaced name");
    }

    @Test
    void keysWeDoNotDefineFallThroughToTheMerge() {
        assertNull(OwnLangOverrides.get(
                "race.dragonminez.saiyan.form.oozaru.supersaiyan4fp"),
                "keys we do not own keep whatever the merge produced");
        assertNull(OwnLangOverrides.get("some.unrelated.key"),
                "unrelated keys pass through");
    }
}
//?}
