package com.saratoga.arenaHunt;

import org.battleplugins.arena.messages.Message;
import org.battleplugins.arena.messages.Messages;

/**
 * Message definitions for ArenaHunt.
 */
public final class HuntMessages {

        public static final Message WAVE_SPAWNED = Messages.info("hunt-wave-spawned",
                        "<gold>Wave {} has begun! {} mobs are incoming!");
        public static final Message BOSS_SPAWNED = Messages.error("hunt-boss-spawned",
                        "<dark_red><bold>⚠ A BOSS has appeared! ⚠");
        public static final Message MOB_KILLED = Messages.info("hunt-mob-killed",
                        "<green>{} killed a {}! (+{} points)");
        public static final Message TEAM_SCORE = Messages.info("hunt-team-score",
                        "{}: {} kills");
        public static final Message GAME_WINNER = Messages.success("hunt-game-winner",
                        "<gold><bold>Victory! {} wins with {} kills!");
        public static final Message GAME_DRAW = Messages.info("hunt-game-draw",
                        "<yellow>The game ended in a draw!");
        public static final Message NO_VALID_SPAWN = Messages.error("hunt-no-valid-spawn",
                        "Could not find a valid spawn point for mobs.");

        // Editor messages
        public static final Message EDITOR_SET_MOB_SPAWN = Messages.info("editor-set-mob-spawn",
                        "Type \"spawn\" to set a mob spawn point at your current location, or \"cancel\" to cancel.");
        public static final Message EDITOR_MOB_SPAWN_SET = Messages.success("editor-mob-spawn-set",
                        "Mob spawn point added successfully!");
        public static final Message EDITOR_MOB_SPAWN_REMOVED = Messages.success("editor-mob-spawn-removed",
                        "Mob spawn point removed.");
        public static final Message EDITOR_NO_MOB_SPAWNS = Messages.error("editor-no-mob-spawns",
                        "No mob spawn points configured for this map.");

        static void init() {
                // no-op - messages are initialized statically
        }
}
