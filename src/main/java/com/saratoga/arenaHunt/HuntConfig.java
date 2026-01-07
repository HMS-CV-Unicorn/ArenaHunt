package com.saratoga.arenaHunt;

import org.battleplugins.arena.config.ArenaOption;

import java.time.Duration;

/**
 * Configuration for the Hunt game mode.
 */
public class HuntConfig {

    // Wave settings
    @ArenaOption(name = "wave.interval", description = "Time between waves")
    private Duration waveInterval = Duration.ofSeconds(30);

    @ArenaOption(name = "wave.mobs-per-wave", description = "Number of mobs spawned per wave")
    private int mobsPerWave = 5;

    @ArenaOption(name = "wave.max-active-mobs", description = "Maximum number of mobs alive at once")
    private int maxActiveMobs = 20;

    @ArenaOption(name = "wave.boss-chance", description = "Chance for a boss to spawn (0.0 - 1.0)")
    private double bossChance = 0.1;

    // Spawn settings
    @ArenaOption(name = "spawn.min-distance", description = "Minimum distance from players for mob spawns")
    private double spawnMinDistance = 10.0;

    @ArenaOption(name = "spawn.max-distance", description = "Maximum distance from players for mob spawns")
    private double spawnMaxDistance = 20.0;

    @ArenaOption(name = "spawn.check-line-of-sight", description = "Whether to check line of sight when spawning")
    private boolean checkLineOfSight = true;

    @ArenaOption(name = "spawn.line-of-sight-angle", description = "Field of view angle for line of sight check (degrees)")
    private double lineOfSightAngle = 90.0;

    // Scoring settings
    @ArenaOption(name = "scoring.common-kill", description = "Points for killing a common mob")
    private int commonKillPoints = 1;

    @ArenaOption(name = "scoring.rare-kill", description = "Points for killing a rare mob")
    private int rareKillPoints = 3;

    @ArenaOption(name = "scoring.boss-kill", description = "Points for killing a boss mob")
    private int bossKillPoints = 10;

    // Getters
    public Duration getWaveInterval() {
        return waveInterval;
    }

    public int getMobsPerWave() {
        return mobsPerWave;
    }

    public int getMaxActiveMobs() {
        return maxActiveMobs;
    }

    public double getBossChance() {
        return bossChance;
    }

    public double getSpawnMinDistance() {
        return spawnMinDistance;
    }

    public double getSpawnMaxDistance() {
        return spawnMaxDistance;
    }

    public boolean isCheckLineOfSight() {
        return checkLineOfSight;
    }

    public double getLineOfSightAngle() {
        return lineOfSightAngle;
    }

    public int getCommonKillPoints() {
        return commonKillPoints;
    }

    public int getRareKillPoints() {
        return rareKillPoints;
    }

    public int getBossKillPoints() {
        return bossKillPoints;
    }
}
