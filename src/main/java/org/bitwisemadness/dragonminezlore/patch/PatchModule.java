package org.bitwisemadness.dragonminezlore.patch;

/**
 * One lore correction category (issue #3): a named group behind its own
 * config toggle, applied by {@link LorePatcher} on every server start.
 */
public interface PatchModule {

    /**
     * Applies this category's corrections to the source mods' files -
     * idempotent, backup-first, no-op when the files or the toggle say
     * nothing should change.
     */
    void apply();
}
