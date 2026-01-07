package com.saratoga.arenaHunt.arena;

import com.saratoga.arenaHunt.HuntMessages;
import com.saratoga.arenaHunt.editor.HuntEditorWizards;
import org.battleplugins.arena.Arena;
import org.battleplugins.arena.command.ArenaCommand;
import org.battleplugins.arena.command.ArenaCommandExecutor;
import org.battleplugins.arena.competition.map.CompetitionMap;
import org.battleplugins.arena.util.PositionWithRotation;
import org.bukkit.entity.Player;

/**
 * Command executor for the Hunt arena.
 */
public class HuntExecutor extends ArenaCommandExecutor {

    public HuntExecutor(HuntArena arena) {
        super(arena);
    }

    /**
     * Adds a mob spawn point at the player's current location.
     * Usage: /hunt mobspawn add
     */
    @ArenaCommand(commands = "mobspawn", subCommands = "add", description = "Adds a mob spawn point.", permissionNode = "mobspawn.add")
    public void addMobSpawn(Player player, CompetitionMap map) {
        if (!(map instanceof HuntMap huntMap)) {
            return;
        }

        HuntEditorWizards.ADD_MOB_SPAWN.openWizard(player, this.arena, ctx -> {
            ctx.setMap(huntMap);
        });
    }

    /**
     * Adds a mob spawn point at the player's current location (quick version
     * without wizard).
     * Usage: /hunt mobspawn set
     */
    @ArenaCommand(commands = "mobspawn", subCommands = "set", description = "Sets a mob spawn point at your location.", permissionNode = "mobspawn.set")
    public void setMobSpawn(Player player, CompetitionMap map) {
        if (!(map instanceof HuntMap huntMap)) {
            return;
        }

        PositionWithRotation pos = new PositionWithRotation(player.getLocation());
        huntMap.addMobSpawn(pos);

        try {
            huntMap.save();
            HuntMessages.EDITOR_MOB_SPAWN_SET.send(player);
        } catch (Exception e) {
            player.sendMessage("§cFailed to save map: " + e.getMessage());
        }
    }

    /**
     * Removes a mob spawn point by index.
     * Usage: /hunt mobspawn remove <index>
     */
    @ArenaCommand(commands = "mobspawn", subCommands = "remove", description = "Removes a mob spawn point by index.", permissionNode = "mobspawn.remove")
    public void removeMobSpawn(Player player, CompetitionMap map, int index) {
        if (!(map instanceof HuntMap huntMap)) {
            return;
        }

        if (huntMap.removeMobSpawn(index)) {
            try {
                huntMap.save();
                HuntMessages.EDITOR_MOB_SPAWN_REMOVED.send(player);
            } catch (Exception e) {
                player.sendMessage("§cFailed to save map: " + e.getMessage());
            }
        } else {
            player.sendMessage("§cInvalid spawn index. Use /hunt mobspawn list to see available indices.");
        }
    }

    /**
     * Lists all mob spawn points.
     * Usage: /hunt mobspawn list
     */
    @ArenaCommand(commands = "mobspawn", subCommands = "list", description = "Lists all mob spawn points.", permissionNode = "mobspawn.list")
    public void listMobSpawns(Player player, CompetitionMap map) {
        if (!(map instanceof HuntMap huntMap)) {
            return;
        }

        int count = huntMap.getMobSpawnCount();
        if (count == 0) {
            HuntMessages.EDITOR_NO_MOB_SPAWNS.send(player);
            return;
        }

        player.sendMessage("§6Mob Spawn Points (" + count + "):");
        var spawns = huntMap.getAllMobSpawnLocations(huntMap.getWorld());
        for (int i = 0; i < spawns.size(); i++) {
            var loc = spawns.get(i);
            player.sendMessage(String.format("§7  [%d] §f%.1f, %.1f, %.1f",
                    i, loc.getX(), loc.getY(), loc.getZ()));
        }
    }
}
