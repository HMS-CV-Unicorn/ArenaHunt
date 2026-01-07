package com.saratoga.arenaHunt.spawn;

import com.saratoga.arenaHunt.ArenaHunt;
import com.saratoga.arenaHunt.HuntConfig;
import com.saratoga.arenaHunt.arena.HuntCompetition;
import org.battleplugins.arena.ArenaPlayer;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Smart mob spawner that ensures mobs spawn at appropriate distances from
 * players.
 * 
 * Uses the same logic as RoseArena's SpawnTweaks module:
 * - Minimum distance from all players
 * - Line of sight checking to avoid spawning in player's field of view
 */
public class SmartMobSpawner {

    private final HuntCompetition competition;

    public SmartMobSpawner(HuntCompetition competition) {
        this.competition = competition;
    }

    /**
     * Finds a suitable spawn location for a mob.
     * 
     * @param availableSpawns List of possible spawn locations
     * @param players         Collection of players to check distance from
     * @return A suitable spawn location, or null if none found
     */
    @Nullable
    public Location findSuitableSpawn(List<Location> availableSpawns, Collection<ArenaPlayer> players) {
        if (availableSpawns == null || availableSpawns.isEmpty()) {
            return null;
        }

        HuntConfig config = ArenaHunt.getInstance().getMainConfig();
        double minDistance = config.getSpawnMinDistance();
        double maxDistance = config.getSpawnMaxDistance();
        boolean checkLoS = config.isCheckLineOfSight();
        double losAngle = config.getLineOfSightAngle();

        // Shuffle for randomness
        List<Location> shuffled = new ArrayList<>(availableSpawns);
        Collections.shuffle(shuffled);

        // First pass: find spawns that meet all criteria
        for (Location spawn : shuffled) {
            if (isValidSpawnPoint(spawn, players, minDistance, maxDistance, checkLoS, losAngle)) {
                return spawn;
            }
        }

        // Second pass: find the furthest spawn as fallback
        Location furthestSpawn = null;
        double furthestDistance = 0;

        for (Location spawn : shuffled) {
            double minPlayerDistance = getMinimumPlayerDistance(spawn, players);
            if (minPlayerDistance > furthestDistance) {
                furthestDistance = minPlayerDistance;
                furthestSpawn = spawn;
            }
        }

        if (furthestSpawn != null && furthestDistance >= minDistance * 0.5) {
            ArenaHunt.getInstance().getSLF4JLogger().debug(
                    "Using fallback spawn at distance: {}", furthestDistance);
            return furthestSpawn;
        }

        return null;
    }

    /**
     * Checks if a spawn point is valid based on distance and line of sight.
     */
    private boolean isValidSpawnPoint(Location spawn, Collection<ArenaPlayer> players,
            double minDistance, double maxDistance,
            boolean checkLoS, double losAngle) {
        for (ArenaPlayer arenaPlayer : players) {
            if (arenaPlayer.getPlayer() == null || arenaPlayer.getPlayer().isDead()) {
                continue;
            }

            Location playerLoc = arenaPlayer.getPlayer().getLocation();

            // Check if in same world
            if (!spawn.getWorld().equals(playerLoc.getWorld())) {
                continue;
            }

            double distance = spawn.distance(playerLoc);

            // Too close
            if (distance < minDistance) {
                return false;
            }

            // Too far (optional, for gameplay balance)
            if (maxDistance > 0 && distance > maxDistance) {
                // Skip this check - being too far is okay for mobs
            }

            // Check line of sight
            if (checkLoS && isInPlayerFieldOfView(spawn, arenaPlayer, losAngle)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Checks if a location is within a player's field of view.
     */
    private boolean isInPlayerFieldOfView(Location target, ArenaPlayer arenaPlayer, double fovAngle) {
        Location playerLoc = arenaPlayer.getPlayer().getEyeLocation();

        // Get direction from player to target
        Vector toTarget = target.toVector().subtract(playerLoc.toVector()).normalize();

        // Get player's facing direction
        Vector facing = playerLoc.getDirection().normalize();

        // Calculate angle between vectors
        double dotProduct = facing.dot(toTarget);
        double angle = Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, dotProduct))));

        // Check if within FOV
        double halfFov = fovAngle / 2.0;
        return angle <= halfFov;
    }

    /**
     * Gets the minimum distance from a location to any player.
     */
    private double getMinimumPlayerDistance(Location location, Collection<ArenaPlayer> players) {
        double minDistance = Double.MAX_VALUE;

        for (ArenaPlayer arenaPlayer : players) {
            if (arenaPlayer.getPlayer() == null || arenaPlayer.getPlayer().isDead()) {
                continue;
            }

            Location playerLoc = arenaPlayer.getPlayer().getLocation();
            if (!location.getWorld().equals(playerLoc.getWorld())) {
                continue;
            }

            double distance = location.distance(playerLoc);
            if (distance < minDistance) {
                minDistance = distance;
            }
        }

        return minDistance == Double.MAX_VALUE ? 0 : minDistance;
    }
}
