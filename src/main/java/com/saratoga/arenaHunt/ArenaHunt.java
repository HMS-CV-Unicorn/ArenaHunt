package com.saratoga.arenaHunt;

import com.saratoga.arenaHunt.arena.HuntArena;
import com.saratoga.arenaHunt.event.ArenaMobKillEvent;
import com.saratoga.arenaHunt.listener.MythicMobsListener;
import com.saratoga.arenaHunt.victory.MobKillsVictoryCondition;
import org.battleplugins.arena.BattleArena;
import org.battleplugins.arena.config.ArenaConfigParser;
import org.battleplugins.arena.config.ParseException;
import org.battleplugins.arena.competition.victory.VictoryConditionType;
import org.battleplugins.arena.event.ArenaEventType;
import org.battleplugins.arena.stat.ArenaStat;
import org.battleplugins.arena.stat.ArenaStats;
import org.battleplugins.arena.stat.SimpleArenaStat;
import org.bukkit.Bukkit;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * ArenaHunt - PVE Hunt mode addon for RoseArena
 * 
 * Two teams compete to kill the most mobs within a time limit.
 * Teams cooperate against mobs but compete for kill counts.
 */
public final class ArenaHunt extends JavaPlugin {

    // Custom stat for tracking mob kills per team
    public static final ArenaStat<Integer> MOB_KILLS = ArenaStats
            .register(new SimpleArenaStat<>("mob-kills", "Mob Kills", 0, Integer.class));

    // Custom event type for mob kills
    public static final ArenaEventType<ArenaMobKillEvent> ON_MOB_KILL = ArenaEventType
            .create("on-mob-kill", ArenaMobKillEvent.class);

    // Victory condition based on mob kills
    public static final VictoryConditionType<?, ?> MOB_KILLS_VICTORY = VictoryConditionType
            .create("mob-kills", MobKillsVictoryCondition.class);

    private static ArenaHunt instance;
    private HuntConfig config;
    private boolean mythicMobsEnabled = false;

    @Override
    public void onEnable() {
        instance = this;

        // Check for MythicMobs
        this.mythicMobsEnabled = Bukkit.getPluginManager().getPlugin("MythicMobs") != null;
        if (this.mythicMobsEnabled) {
            getSLF4JLogger().info("MythicMobs detected! Full mob spawning features enabled.");
            Bukkit.getPluginManager().registerEvents(new MythicMobsListener(), this);
        } else {
            getSLF4JLogger().warn("MythicMobs not found. Using vanilla mob spawning as fallback.");
        }

        // Load configuration
        this.saveDefaultConfig();
        File configFile = new File(this.getDataFolder(), "config.yml");
        Configuration config = YamlConfiguration.loadConfiguration(configFile);
        try {
            this.config = ArenaConfigParser.newInstance(configFile.toPath(), HuntConfig.class, config);
        } catch (ParseException e) {
            ParseException.handle(e);
            getSLF4JLogger().error("Failed to load Hunt configuration! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Initialize messages
        HuntMessages.init();

        // Save default arena configuration
        Path dataFolder = this.getDataFolder().toPath();
        Path arenasPath = dataFolder.resolve("arenas");
        if (Files.notExists(arenasPath)) {
            this.saveResource("arenas/hunt.yml", false);
        }

        // Save sample map configuration
        Path mapsPath = dataFolder.resolve("maps");
        if (Files.notExists(mapsPath)) {
            this.saveResource("maps/sample_hunt_map.yml", false);
            getSLF4JLogger().info("Created sample map configuration at plugins/ArenaHunt/maps/sample_hunt_map.yml");
        }

        // Register the Hunt arena type with BattleArena
        BattleArena.getInstance().registerArena(this, "Hunt", HuntArena.class, HuntArena::new);

        getSLF4JLogger().info("ArenaHunt enabled successfully!");
    }

    @Override
    public void onDisable() {
        getSLF4JLogger().info("ArenaHunt disabled.");
    }

    /**
     * Returns whether MythicMobs integration is available.
     */
    public boolean isMythicMobsEnabled() {
        return this.mythicMobsEnabled;
    }

    /**
     * Returns the plugin configuration.
     */
    public HuntConfig getMainConfig() {
        return this.config;
    }

    /**
     * Returns the plugin instance.
     */
    public static ArenaHunt getInstance() {
        return instance;
    }
}
