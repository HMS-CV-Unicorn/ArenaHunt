package com.saratoga.arenaHunt.victory;

import com.saratoga.arenaHunt.ArenaHunt;
import com.saratoga.arenaHunt.arena.HuntCompetition;
import org.battleplugins.arena.ArenaPlayer;
import org.battleplugins.arena.competition.victory.VictoryCondition;
import org.battleplugins.arena.team.ArenaTeam;

import java.util.HashSet;
import java.util.Set;

/**
 * Victory condition based on mob kills.
 * 
 * When the time limit expires, the team with the most mob kills wins.
 * This condition is designed to work with the built-in time-limit victory
 * condition.
 */
public class MobKillsVictoryCondition extends VictoryCondition<HuntCompetition> {

    @Override
    public void onStart() {
        ArenaHunt.getInstance().getSLF4JLogger().debug("MobKillsVictoryCondition started");
    }

    @Override
    public void onEnd() {
        ArenaHunt.getInstance().getSLF4JLogger().debug("MobKillsVictoryCondition ended");
    }

    /**
     * Identifies the winning team based on mob kills.
     * Called when a victory condition (like time-limit) triggers.
     */
    @Override
    public Set<ArenaPlayer> identifyPotentialVictors() {
        ArenaTeam winningTeam = null;
        int highestScore = -1;
        boolean isDraw = false;

        // Find the team with the most kills
        for (ArenaTeam team : this.competition.getTeamManager().getTeams()) {
            int score = this.competition.getTeamManager().getStats(team)
                    .stat(ArenaHunt.MOB_KILLS).orElse(0);

            if (score > highestScore) {
                highestScore = score;
                winningTeam = team;
                isDraw = false;
            } else if (score == highestScore && highestScore > 0) {
                isDraw = true;
            }
        }

        // Return empty set for draw (will trigger onDraw in VictoryPhase)
        if (isDraw || winningTeam == null) {
            ArenaHunt.getInstance().getSLF4JLogger().debug("Game ended in a draw");
            return Set.of();
        }

        // Return all players on the winning team
        Set<ArenaPlayer> victors = new HashSet<>(
                this.competition.getTeamManager().getPlayersOnTeam(winningTeam));

        ArenaHunt.getInstance().getSLF4JLogger().debug(
                "Team {} wins with {} kills!", winningTeam.getName(), highestScore);

        return victors;
    }
}
