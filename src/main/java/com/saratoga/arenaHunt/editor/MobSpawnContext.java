package com.saratoga.arenaHunt.editor;

import com.saratoga.arenaHunt.arena.HuntMap;
import org.battleplugins.arena.Arena;
import org.battleplugins.arena.editor.ArenaEditorWizard;
import org.battleplugins.arena.editor.EditorContext;
import org.battleplugins.arena.util.PositionWithRotation;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Editor context for adding mob spawn points.
 */
public class MobSpawnContext extends EditorContext<MobSpawnContext> {
    private HuntMap map;
    private PositionWithRotation spawnPosition;

    public MobSpawnContext(ArenaEditorWizard<MobSpawnContext> wizard, Arena arena, Player player) {
        super(wizard, arena, player);
    }

    public HuntMap getMap() {
        return this.map;
    }

    public void setMap(HuntMap map) {
        this.map = map;
    }

    public PositionWithRotation getSpawnPosition() {
        return this.spawnPosition;
    }

    public void setSpawnPosition(Location location) {
        this.spawnPosition = new PositionWithRotation(location);
    }

    public void setSpawnPosition(PositionWithRotation position) {
        this.spawnPosition = position;
    }

    @Override
    public boolean isComplete() {
        return this.map != null && this.spawnPosition != null;
    }
}
