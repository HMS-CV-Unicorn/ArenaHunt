package com.saratoga.arenaHunt.arena;

import com.saratoga.arenaHunt.ArenaHunt;
import org.battleplugins.arena.Arena;
import org.battleplugins.arena.command.ArenaCommandExecutor;
import org.battleplugins.arena.competition.map.MapFactory;
import org.battleplugins.arena.competition.phase.CompetitionPhaseType;
import org.battleplugins.arena.event.ArenaEventHandler;
import org.battleplugins.arena.event.arena.ArenaPhaseCompleteEvent;
import org.battleplugins.arena.event.arena.ArenaPhaseStartEvent;

/**
 * The Hunt arena type.
 * 
 * This arena supports PVE gameplay where two teams compete to kill mobs.
 */
public class HuntArena extends Arena {

    @Override
    public ArenaCommandExecutor createCommandExecutor() {
        return new HuntExecutor(this);
    }

    @Override
    public MapFactory getMapFactory() {
        return HuntMap.FACTORY;
    }

    /**
     * Called when a phase starts.
     */
    @ArenaEventHandler
    public void onPhaseStart(ArenaPhaseStartEvent event) {
        if (!CompetitionPhaseType.INGAME.equals(event.getPhase().getType())) {
            return;
        }

        if (event.getCompetition() instanceof HuntCompetition huntCompetition) {
            ArenaHunt.getInstance().getSLF4JLogger().debug("Starting wave system for Hunt competition");
            huntCompetition.startWaveSystem();
        }
    }

    /**
     * Called when a phase completes.
     */
    @ArenaEventHandler
    public void onPhaseComplete(ArenaPhaseCompleteEvent event) {
        if (!CompetitionPhaseType.INGAME.equals(event.getPhase().getType())) {
            return;
        }

        if (event.getCompetition() instanceof HuntCompetition huntCompetition) {
            ArenaHunt.getInstance().getSLF4JLogger().debug("Stopping wave system for Hunt competition");
            huntCompetition.stopWaveSystem();
        }
    }
}
