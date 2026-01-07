package com.saratoga.arenaHunt.listener;

import com.saratoga.arenaHunt.ArenaHunt;
import com.saratoga.arenaHunt.HuntConfig;
import com.saratoga.arenaHunt.arena.HuntCompetition;
import com.saratoga.arenaHunt.arena.HuntMap;
import io.lumine.mythic.bukkit.events.MythicMobDeathEvent;
import org.battleplugins.arena.ArenaPlayer;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Listens for MythicMobs death events and handles kill tracking.
 */
public class MythicMobsListener implements Listener {

    @EventHandler(priority = EventPriority.NORMAL)
    public void onMythicMobDeath(MythicMobDeathEvent event) {
        // Get the killer
        LivingEntity killerEntity = event.getKiller();
        if (!(killerEntity instanceof Player player)) {
            return;
        }

        // Check if player is in a Hunt arena
        ArenaPlayer arenaPlayer = ArenaPlayer.getArenaPlayer(player);
        if (arenaPlayer == null) {
            return;
        }

        if (!(arenaPlayer.getCompetition() instanceof HuntCompetition huntCompetition)) {
            return;
        }

        // Check if this mob is tracked by the arena
        if (!huntCompetition.isArenaMob(event.getEntity())) {
            return;
        }

        // Determine mob tier and points
        String mobType = event.getMobType().getInternalName();
        int points = determinePoints(huntCompetition, mobType);

        // Process the kill
        huntCompetition.onMobKilled(arenaPlayer, event.getEntity(), mobType, points);

        ArenaHunt.getInstance().getSLF4JLogger().debug(
                "Player {} killed MythicMob {} for {} points",
                player.getName(), mobType, points);
    }

    /**
     * Determines the point value for a killed mob based on its tier.
     */
    private int determinePoints(HuntCompetition competition, String mobType) {
        HuntConfig config = ArenaHunt.getInstance().getMainConfig();
        HuntMap map = competition.getHuntMap();

        // Check which tier this mob belongs to
        if (map.getMobPool() != null) {
            if (map.getMobPool().getBoss().contains(mobType)) {
                return config.getBossKillPoints();
            } else if (map.getMobPool().getRare().contains(mobType)) {
                return config.getRareKillPoints();
            }
        }

        return config.getCommonKillPoints();
    }
}
