package com.saratoga.arenaHunt.editor;

import org.battleplugins.arena.editor.type.EditorKey;

/**
 * Editor options for Hunt map configuration.
 */
public enum HuntEditorOption implements EditorKey {
    MOB_SPAWN_POSITION("mobSpawnPosition"),
    MOB_POOL_COMMON("mobPoolCommon"),
    MOB_POOL_RARE("mobPoolRare"),
    MOB_POOL_BOSS("mobPoolBoss");

    private final String key;

    HuntEditorOption(String key) {
        this.key = key;
    }

    @Override
    public String getKey() {
        return this.key;
    }
}
