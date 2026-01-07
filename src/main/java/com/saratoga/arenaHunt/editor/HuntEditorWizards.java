package com.saratoga.arenaHunt.editor;

import com.saratoga.arenaHunt.ArenaHunt;
import com.saratoga.arenaHunt.HuntMessages;
import com.saratoga.arenaHunt.arena.HuntMap;
import org.battleplugins.arena.BattleArena;
import org.battleplugins.arena.config.ParseException;
import org.battleplugins.arena.editor.ArenaEditorWizard;
import org.battleplugins.arena.editor.ArenaEditorWizards;
import org.battleplugins.arena.editor.stage.SpawnInputStage;
import org.battleplugins.arena.messages.Messages;
import org.battleplugins.arena.util.PositionWithRotation;

import java.io.IOException;

/**
 * Editor wizards for configuring Hunt maps.
 */
public final class HuntEditorWizards {

    /**
     * Wizard for adding a mob spawn point.
     */
    public static final ArenaEditorWizard<MobSpawnContext> ADD_MOB_SPAWN = ArenaEditorWizards
            .createWizard(MobSpawnContext::new)
            .addStage(HuntEditorOption.MOB_SPAWN_POSITION,
                    new SpawnInputStage<>(HuntMessages.EDITOR_SET_MOB_SPAWN, "spawn",
                            ctx -> ctx::setSpawnPosition))
            .onCreationComplete(ctx -> {
                PositionWithRotation pos = ctx.getSpawnPosition();
                HuntMap map = ctx.getMap();

                // Add the new spawn point
                map.addMobSpawn(pos);

                try {
                    map.save();
                    HuntMessages.EDITOR_MOB_SPAWN_SET.send(ctx.getPlayer());
                    ArenaHunt.getInstance().getSLF4JLogger().info(
                            "Mob spawn added at {} for map {}", pos, map.getName());
                } catch (ParseException | IOException e) {
                    BattleArena.getInstance().error("Failed to save map file for arena {}",
                            ctx.getArena().getName(), e);
                    Messages.MAP_FAILED_TO_SAVE.send(ctx.getPlayer(), map.getName());
                }
            });
}
