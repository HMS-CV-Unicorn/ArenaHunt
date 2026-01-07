package com.saratoga.arenaHunt.editor;

import com.saratoga.arenaHunt.arena.HuntMap;
import org.battleplugins.arena.Arena;
import org.battleplugins.arena.editor.ArenaEditorWizard;
import org.battleplugins.arena.editor.EditorContext;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Editor context for configuring mob pool.
 */
public class MobPoolContext extends EditorContext<MobPoolContext> {
    private HuntMap map;
    private List<String> commonMobs = new ArrayList<>();
    private List<String> rareMobs = new ArrayList<>();
    private List<String> bossMobs = new ArrayList<>();

    public MobPoolContext(ArenaEditorWizard<MobPoolContext> wizard, Arena arena, Player player) {
        super(wizard, arena, player);
    }

    public HuntMap getMap() {
        return this.map;
    }

    public void setMap(HuntMap map) {
        this.map = map;
    }

    public List<String> getCommonMobs() {
        return this.commonMobs;
    }

    public void addCommonMob(String mob) {
        this.commonMobs.add(mob);
    }

    public List<String> getRareMobs() {
        return this.rareMobs;
    }

    public void addRareMob(String mob) {
        this.rareMobs.add(mob);
    }

    public List<String> getBossMobs() {
        return this.bossMobs;
    }

    public void addBossMob(String mob) {
        this.bossMobs.add(mob);
    }

    @Override
    public boolean isComplete() {
        return this.map != null && !this.commonMobs.isEmpty();
    }
}
