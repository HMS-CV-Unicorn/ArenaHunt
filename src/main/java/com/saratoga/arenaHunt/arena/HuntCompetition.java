package com.saratoga.arenaHunt.arena;

import com.saratoga.arenaHunt.ArenaHunt;
import com.saratoga.arenaHunt.HuntConfig;
import com.saratoga.arenaHunt.HuntMessages;
import com.saratoga.arenaHunt.event.ArenaMobKillEvent;
import com.saratoga.arenaHunt.spawn.SmartMobSpawner;
import net.kyori.adventure.text.Component;
import org.battleplugins.arena.ArenaPlayer;
import org.battleplugins.arena.competition.CompetitionType;
import org.battleplugins.arena.competition.LiveCompetition;
import org.battleplugins.arena.competition.PlayerRole;
import org.battleplugins.arena.resolver.Resolver;
import org.battleplugins.arena.resolver.ResolverKey;
import org.battleplugins.arena.resolver.ResolverProvider;
import org.battleplugins.arena.team.ArenaTeam;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.*;

/**
 * The Hunt competition - manages the active game state.
 */
public class HuntCompetition extends LiveCompetition<HuntCompetition> {

    private final HuntArena arena;
    private final HuntMap map;
    private final SmartMobSpawner mobSpawner;

    // Wave system state
    private BukkitTask waveTask;
    private int currentWave = 0;
    private final Set<UUID> activeMobs = new HashSet<>();

    public HuntCompetition(HuntArena arena, CompetitionType type, HuntMap map) {
        super(arena, type, map);
        this.arena = arena;
        this.map = map;
        this.mobSpawner = new SmartMobSpawner(this);
    }

    /**
     * Starts the wave spawning system.
     */
    public void startWaveSystem() {
        if (this.waveTask != null) {
            return;
        }

        // Reset state
        this.currentWave = 0;
        this.activeMobs.clear();

        // Reset team scores
        for (ArenaTeam team : this.getTeamManager().getTeams()) {
            this.getTeamManager().getStats(team).computeStat(ArenaHunt.MOB_KILLS, old -> 0);
        }

        // Get wave interval
        Duration interval = getEffectiveWaveInterval();
        long intervalTicks = interval.toMillis() / 50;

        // Schedule wave spawning
        this.waveTask = Bukkit.getScheduler().runTaskTimer(
                ArenaHunt.getInstance(),
                this::spawnNextWave,
                20L, // Initial delay of 1 second
                intervalTicks);

        ArenaHunt.getInstance().getSLF4JLogger().debug("Wave system started with interval: {} ticks", intervalTicks);
    }

    /**
     * Stops the wave spawning system and clears all mobs.
     */
    public void stopWaveSystem() {
        if (this.waveTask != null) {
            this.waveTask.cancel();
            this.waveTask = null;
        }

        // Remove all active mobs
        clearAllMobs();
    }

    /**
     * Removes all spawned mobs from the arena.
     */
    public void clearAllMobs() {
        Set<UUID> toRemove = new HashSet<>(this.activeMobs);
        for (UUID mobId : toRemove) {
            Entity entity = Bukkit.getEntity(mobId);
            if (entity != null && !entity.isDead()) {
                entity.remove();
            }
        }
        this.activeMobs.clear();
    }

    /**
     * Spawns the next wave of mobs.
     */
    private void spawnNextWave() {
        if (!canSpawnMoreMobs()) {
            ArenaHunt.getInstance().getSLF4JLogger().debug("Max active mobs reached, skipping wave");
            return;
        }

        this.currentWave++;

        int mobsToSpawn = getEffectiveMobsPerWave();
        double bossChance = getEffectiveBossChance();
        int spawned = 0;

        for (int i = 0; i < mobsToSpawn; i++) {
            if (!canSpawnMoreMobs()) {
                break;
            }

            // Determine mob tier
            HuntMap.MobTier tier = determineMobTier(bossChance);

            // Get a random mob from that tier
            String mobType = this.map.getRandomMob(tier);
            if (mobType == null) {
                // Fallback to common if tier has no mobs
                mobType = this.map.getRandomMob(HuntMap.MobTier.COMMON);
            }

            if (mobType == null) {
                ArenaHunt.getInstance().getSLF4JLogger().warn("No mobs configured for this map!");
                continue;
            }

            // Find a suitable spawn location
            Location spawnLoc = this.mobSpawner.findSuitableSpawn(
                    this.map.getAllMobSpawnLocations(this.map.getWorld()),
                    this.getPlayers());

            if (spawnLoc == null) {
                ArenaHunt.getInstance().getSLF4JLogger().debug("No suitable spawn location found");
                continue;
            }

            // Spawn the mob
            LivingEntity mob = spawnMob(mobType, spawnLoc, tier);
            if (mob != null) {
                this.activeMobs.add(mob.getUniqueId());
                spawned++;

                if (tier == HuntMap.MobTier.BOSS) {
                    broadcastMessage(HuntMessages.BOSS_SPAWNED);
                }
            }
        }

        if (spawned > 0) {
            broadcastWaveMessage(this.currentWave, spawned);
        }
    }

    /**
     * Spawns a mob at the specified location.
     * Uses MythicMobs if available, otherwise falls back to vanilla mobs.
     */
    @Nullable
    private LivingEntity spawnMob(String mobType, Location location, HuntMap.MobTier tier) {
        if (ArenaHunt.getInstance().isMythicMobsEnabled()) {
            return spawnMythicMob(mobType, location);
        } else {
            return spawnVanillaMob(mobType, location);
        }
    }

    /**
     * Spawns a MythicMobs mob.
     */
    @Nullable
    private LivingEntity spawnMythicMob(String mobType, Location location) {
        try {
            // Use MythicMobs API to spawn
            io.lumine.mythic.bukkit.MythicBukkit mythicBukkit = io.lumine.mythic.bukkit.MythicBukkit.inst();
            if (mythicBukkit != null) {
                io.lumine.mythic.api.mobs.MythicMob mythicMob = mythicBukkit.getMobManager().getMythicMob(mobType)
                        .orElse(null);
                if (mythicMob != null) {
                    io.lumine.mythic.core.mobs.ActiveMob activeMob = mythicMob.spawn(
                            io.lumine.mythic.bukkit.BukkitAdapter.adapt(location), 1);
                    if (activeMob != null && activeMob.getEntity().getBukkitEntity() instanceof LivingEntity living) {
                        return living;
                    }
                } else {
                    ArenaHunt.getInstance().getSLF4JLogger().warn("MythicMob type not found: {}", mobType);
                }
            }
        } catch (Exception e) {
            ArenaHunt.getInstance().getSLF4JLogger().error("Failed to spawn MythicMob: {}", mobType, e);
        }
        return null;
    }

    /**
     * Spawns a vanilla mob as fallback.
     */
    @Nullable
    private LivingEntity spawnVanillaMob(String mobType, Location location) {
        try {
            org.bukkit.entity.EntityType entityType = org.bukkit.entity.EntityType.valueOf(mobType.toUpperCase());
            if (entityType.isSpawnable() && entityType.isAlive()) {
                Entity entity = location.getWorld().spawnEntity(location, entityType);
                if (entity instanceof LivingEntity living) {
                    return living;
                }
            }
        } catch (IllegalArgumentException e) {
            ArenaHunt.getInstance().getSLF4JLogger().warn("Unknown vanilla mob type: {}", mobType);
        }
        return null;
    }

    /**
     * Called when a mob is killed by a player.
     */
    public void onMobKilled(ArenaPlayer player, Entity mob, String mobType, int points) {
        // Remove from tracking
        this.activeMobs.remove(mob.getUniqueId());

        // Add points to player's team
        ArenaTeam team = player.getTeam();
        if (team != null) {
            this.getTeamManager().getStats(team).computeStat(ArenaHunt.MOB_KILLS,
                    old -> (old == null ? 0 : old) + points);
        }

        // Also track on player stat
        player.computeStat(ArenaHunt.MOB_KILLS, old -> (old == null ? 0 : old) + points);

        // Fire custom event
        ArenaMobKillEvent event = new ArenaMobKillEvent(player, mobType, points, false);
        this.arena.getEventManager().callEvent(event);
    }

    /**
     * Checks if the given entity is a tracked arena mob.
     */
    public boolean isArenaMob(Entity entity) {
        return this.activeMobs.contains(entity.getUniqueId());
    }

    /**
     * Determines the mob tier based on random chance.
     */
    private HuntMap.MobTier determineMobTier(double bossChance) {
        double roll = Math.random();
        if (roll < bossChance) {
            return HuntMap.MobTier.BOSS;
        } else if (roll < bossChance + 0.2) { // 20% chance for rare after boss
            return HuntMap.MobTier.RARE;
        }
        return HuntMap.MobTier.COMMON;
    }

    /**
     * Checks if more mobs can be spawned.
     */
    private boolean canSpawnMoreMobs() {
        // Clean up dead mobs from tracking
        this.activeMobs.removeIf(uuid -> {
            Entity entity = Bukkit.getEntity(uuid);
            return entity == null || entity.isDead();
        });

        HuntConfig config = ArenaHunt.getInstance().getMainConfig();
        return this.activeMobs.size() < config.getMaxActiveMobs();
    }

    /**
     * Gets the effective wave interval considering map overrides.
     */
    private Duration getEffectiveWaveInterval() {
        HuntMap.WaveConfig mapConfig = this.map.getWaveConfig();
        if (mapConfig != null && mapConfig.getInterval() != null) {
            // Parse duration string like "30s"
            return parseDuration(mapConfig.getInterval());
        }
        return ArenaHunt.getInstance().getMainConfig().getWaveInterval();
    }

    /**
     * Gets the effective mobs per wave considering map overrides.
     */
    private int getEffectiveMobsPerWave() {
        HuntMap.WaveConfig mapConfig = this.map.getWaveConfig();
        if (mapConfig != null && mapConfig.getMobsPerWave() != null) {
            return mapConfig.getMobsPerWave();
        }
        return ArenaHunt.getInstance().getMainConfig().getMobsPerWave();
    }

    /**
     * Gets the effective boss chance considering map overrides.
     */
    private double getEffectiveBossChance() {
        HuntMap.WaveConfig mapConfig = this.map.getWaveConfig();
        if (mapConfig != null && mapConfig.getBossChance() != null) {
            return mapConfig.getBossChance();
        }
        return ArenaHunt.getInstance().getMainConfig().getBossChance();
    }

    /**
     * Parses a duration string like "30s" or "1m".
     */
    private Duration parseDuration(String durationStr) {
        try {
            if (durationStr.endsWith("s")) {
                return Duration.ofSeconds(Long.parseLong(durationStr.replace("s", "")));
            } else if (durationStr.endsWith("m")) {
                return Duration.ofMinutes(Long.parseLong(durationStr.replace("m", "")));
            }
        } catch (NumberFormatException e) {
            ArenaHunt.getInstance().getSLF4JLogger().warn("Invalid duration format: {}", durationStr);
        }
        return Duration.ofSeconds(30); // Default
    }

    /**
     * Broadcasts a wave spawn message to all players.
     */
    private void broadcastWaveMessage(int wave, int count) {
        for (ArenaPlayer player : this.getPlayers()) {
            HuntMessages.WAVE_SPAWNED.send(player.getPlayer(),
                    Component.text(String.valueOf(wave)),
                    Component.text(String.valueOf(count)));
        }
        for (ArenaPlayer spectator : this.getSpectators()) {
            HuntMessages.WAVE_SPAWNED.send(spectator.getPlayer(),
                    Component.text(String.valueOf(wave)),
                    Component.text(String.valueOf(count)));
        }
    }

    /**
     * Broadcasts a message to all players and spectators.
     */
    private void broadcastMessage(org.battleplugins.arena.messages.Message message, Component... components) {
        for (ArenaPlayer player : this.getPlayers()) {
            message.send(player.getPlayer(), components);
        }
        for (ArenaPlayer spectator : this.getSpectators()) {
            message.send(spectator.getPlayer(), components);
        }
    }

    @Override
    public Resolver resolve() {
        Resolver.Builder builder = super.resolve().toBuilder();

        // Add team scores to resolver for scoreboards
        for (ArenaTeam team : this.getTeamManager().getTeams()) {
            int score = this.getTeamManager().getStats(team).stat(ArenaHunt.MOB_KILLS).orElse(0);
            builder.define(ResolverKey.create("kills_" + team.getName(), Integer.class),
                    ResolverProvider.simple(score, String::valueOf));
        }

        // Add current wave
        builder.define(ResolverKey.create("current_wave", Integer.class),
                ResolverProvider.simple(this.currentWave, String::valueOf));

        // Add active mob count
        builder.define(ResolverKey.create("active_mobs", Integer.class),
                ResolverProvider.simple(this.activeMobs.size(), String::valueOf));

        return builder.build();
    }

    /**
     * Gets this competition's HuntArena (typed convenience method).
     */
    public HuntArena getHuntArena() {
        return this.arena;
    }

    public HuntMap getHuntMap() {
        return this.map;
    }

    public int getCurrentWave() {
        return this.currentWave;
    }

    public int getActiveMobCount() {
        return this.activeMobs.size();
    }
}
