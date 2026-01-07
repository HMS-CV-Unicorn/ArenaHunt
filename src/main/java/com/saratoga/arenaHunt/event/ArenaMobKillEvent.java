package com.saratoga.arenaHunt.event;

import org.battleplugins.arena.ArenaPlayer;
import org.battleplugins.arena.event.EventTrigger;
import org.battleplugins.arena.event.player.BukkitArenaPlayerEvent;
import org.battleplugins.arena.resolver.Resolver;
import org.battleplugins.arena.resolver.ResolverKey;
import org.battleplugins.arena.resolver.ResolverProvider;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player kills a mob in a Hunt arena.
 */
@EventTrigger("on-mob-kill")
public class ArenaMobKillEvent extends BukkitArenaPlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    public static final ResolverKey<String> MOB_TYPE = ResolverKey.create("mob-type", String.class);
    public static final ResolverKey<Integer> POINTS = ResolverKey.create("points", Integer.class);
    public static final ResolverKey<Boolean> IS_BOSS = ResolverKey.create("is-boss", Boolean.class);

    private final String mobType;
    private final int points;
    private final boolean isBoss;

    public ArenaMobKillEvent(ArenaPlayer player, String mobType, int points, boolean isBoss) {
        super(player.getArena(), player);
        this.mobType = mobType;
        this.points = points;
        this.isBoss = isBoss;
    }

    /**
     * Returns the type of mob that was killed.
     */
    public String getMobType() {
        return this.mobType;
    }

    /**
     * Returns the points awarded for this kill.
     */
    public int getPoints() {
        return this.points;
    }

    /**
     * Returns whether the killed mob was a boss.
     */
    public boolean isBoss() {
        return this.isBoss;
    }

    /**
     * Returns the player that killed the mob.
     */
    public ArenaPlayer getKiller() {
        return this.getArenaPlayer();
    }

    @Override
    public Resolver resolve() {
        return super.resolve()
                .toBuilder()
                .define(MOB_TYPE, ResolverProvider.simple(this.mobType, s -> s))
                .define(POINTS, ResolverProvider.simple(this.points, String::valueOf))
                .define(IS_BOSS, ResolverProvider.simple(this.isBoss, String::valueOf))
                .build();
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
