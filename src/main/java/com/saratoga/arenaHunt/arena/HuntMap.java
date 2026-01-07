package com.saratoga.arenaHunt.arena;

import org.battleplugins.arena.Arena;
import org.battleplugins.arena.competition.LiveCompetition;
import org.battleplugins.arena.competition.map.LiveCompetitionMap;
import org.battleplugins.arena.competition.map.MapFactory;
import org.battleplugins.arena.competition.map.MapType;
import org.battleplugins.arena.competition.map.options.Bounds;
import org.battleplugins.arena.competition.map.options.Spawns;
import org.battleplugins.arena.config.ArenaOption;
import org.battleplugins.arena.util.PositionWithRotation;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * A Hunt competition map that includes mob spawn points and mob pool
 * configuration.
 */
public class HuntMap extends LiveCompetitionMap {

    static final MapFactory FACTORY = MapFactory.create(HuntMap.class, HuntMap::new);

    private static final Random RANDOM = new Random();

    @ArenaOption(name = "mob-spawns", description = "Mob spawn point positions")
    private MobSpawns mobSpawns;

    @ArenaOption(name = "mob-pool", description = "Pool of mobs to spawn")
    private MobPool mobPool;

    @ArenaOption(name = "wave-config", description = "Wave configuration overrides")
    private WaveConfig waveConfig;

    public HuntMap() {
    }

    public HuntMap(String name, Arena arena, MapType type, String world, @Nullable Bounds bounds,
            @Nullable Spawns spawns) {
        super(name, arena, type, world, bounds, spawns);
    }

    /**
     * Returns the mob spawn points for this map.
     */
    @Nullable
    public MobSpawns getMobSpawns() {
        return this.mobSpawns;
    }

    /**
     * Returns the mob pool configuration for this map.
     */
    @Nullable
    public MobPool getMobPool() {
        return this.mobPool;
    }

    /**
     * Returns the wave configuration overrides for this map.
     */
    @Nullable
    public WaveConfig getWaveConfig() {
        return this.waveConfig;
    }

    /**
     * Gets a random mob spawn location that hasn't been filtered out.
     */
    @Nullable
    public Location getRandomMobSpawnLocation(World world) {
        if (this.mobSpawns == null || this.mobSpawns.positions == null || this.mobSpawns.positions.isEmpty()) {
            return null;
        }

        List<PositionWithRotation> positions = new ArrayList<>(this.mobSpawns.positions);
        Collections.shuffle(positions, RANDOM);
        return positions.get(0).toLocation(world);
    }

    /**
     * Gets all mob spawn locations.
     */
    public List<Location> getAllMobSpawnLocations(World world) {
        if (this.mobSpawns == null || this.mobSpawns.positions == null) {
            return List.of();
        }

        List<Location> locations = new ArrayList<>();
        for (PositionWithRotation pos : this.mobSpawns.positions) {
            locations.add(pos.toLocation(world));
        }
        return locations;
    }

    /**
     * Gets a random mob from the specified tier.
     */
    @Nullable
    public String getRandomMob(MobTier tier) {
        if (this.mobPool == null) {
            return null;
        }

        List<String> mobs = switch (tier) {
            case COMMON -> this.mobPool.common;
            case RARE -> this.mobPool.rare;
            case BOSS -> this.mobPool.boss;
        };

        if (mobs == null || mobs.isEmpty()) {
            return null;
        }

        return mobs.get(RANDOM.nextInt(mobs.size()));
    }

    /**
     * Adds a mob spawn position to this map.
     */
    public void addMobSpawn(PositionWithRotation position) {
        if (this.mobSpawns == null) {
            this.mobSpawns = new MobSpawns();
        }
        if (this.mobSpawns.positions == null) {
            this.mobSpawns.positions = new ArrayList<>();
        }
        this.mobSpawns.positions.add(position);
    }

    /**
     * Removes a mob spawn position from this map by index.
     */
    public boolean removeMobSpawn(int index) {
        if (this.mobSpawns == null || this.mobSpawns.positions == null) {
            return false;
        }
        if (index >= 0 && index < this.mobSpawns.positions.size()) {
            this.mobSpawns.positions.remove(index);
            return true;
        }
        return false;
    }

    /**
     * Gets the number of mob spawn points.
     */
    public int getMobSpawnCount() {
        if (this.mobSpawns == null || this.mobSpawns.positions == null) {
            return 0;
        }
        return this.mobSpawns.positions.size();
    }

    @Override
    public LiveCompetition<HuntCompetition> createCompetition(Arena arena) {
        if (!(arena instanceof HuntArena huntArena)) {
            throw new IllegalArgumentException("Arena must be a Hunt arena!");
        }
        return new HuntCompetition(huntArena, arena.getType(), this);
    }

    /**
     * Mob spawn point configuration.
     */
    public static class MobSpawns {
        @ArenaOption(name = "positions", description = "List of spawn positions")
        private List<PositionWithRotation> positions;

        public List<PositionWithRotation> getPositions() {
            return positions == null ? List.of() : positions;
        }
    }

    /**
     * Mob pool configuration - defines which mobs can spawn.
     */
    public static class MobPool {
        @ArenaOption(name = "common", description = "Common mob types (high spawn rate)")
        private List<String> common;

        @ArenaOption(name = "rare", description = "Rare mob types (medium spawn rate)")
        private List<String> rare;

        @ArenaOption(name = "boss", description = "Boss mob types (low spawn rate)")
        private List<String> boss;

        public List<String> getCommon() {
            return common == null ? List.of() : common;
        }

        public List<String> getRare() {
            return rare == null ? List.of() : rare;
        }

        public List<String> getBoss() {
            return boss == null ? List.of() : boss;
        }
    }

    /**
     * Per-map wave configuration overrides.
     */
    public static class WaveConfig {
        @ArenaOption(name = "interval", description = "Override for wave interval")
        private String interval;

        @ArenaOption(name = "mobs-per-wave", description = "Override for mobs per wave")
        private Integer mobsPerWave;

        @ArenaOption(name = "boss-chance", description = "Override for boss spawn chance")
        private Double bossChance;

        @Nullable
        public String getInterval() {
            return interval;
        }

        @Nullable
        public Integer getMobsPerWave() {
            return mobsPerWave;
        }

        @Nullable
        public Double getBossChance() {
            return bossChance;
        }
    }

    /**
     * Mob tier classification.
     */
    public enum MobTier {
        COMMON,
        RARE,
        BOSS
    }
}
