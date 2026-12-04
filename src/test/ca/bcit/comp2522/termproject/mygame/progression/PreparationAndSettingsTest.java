package ca.bcit.comp2522.termproject.mygame.progression;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.attacks.BossLibrary;
import ca.bcit.comp2522.termproject.mygame.combat.CircularArena;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.engine.Controls;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.GameEvent;
import ca.bcit.comp2522.termproject.mygame.engine.InputState;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks starting a run with a chosen loadout and bonus, saving settings,
 * and the events the world records for sound effects.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class PreparationAndSettingsTest
{
    private static final double DELTA     = 1e-9;
    private static final String FILE_NAME = "test_settings_save.txt";

    @Test
    void runStartsWithTheChosenLoadout()
    {
        final List<String> loadout;
        final RunState     run;

        loadout = Arrays.asList(AbilityLibrary.FLAME_WAVE, null, AbilityLibrary.BOLT, null, null,
                                AbilityLibrary.SECOND_WIND);
        run     = new RunState(UnlockCatalog.getDefaultUnlocks(), 2, loadout, null);

        assertEquals(AbilityLibrary.FLAME_WAVE, run.getLoadout().getAbility(0).getId());
        assertNull(run.getLoadout().getAbility(1));
        assertEquals(AbilityLibrary.SECOND_WIND, run.getLoadout().getAbility(5).getId());
        assertEquals(3, run.getOwnedAbilities().size());
        assertFalse(run.owns(AbilityLibrary.CLEAVE));
    }

    @Test
    void startingBonusIsAppliedAtTheStart()
    {
        final Passive  vitality;
        final RunState run;

        vitality = PassiveLibrary.getStartingBonuses().get(0);
        run      = new RunState(UnlockCatalog.getDefaultUnlocks(), 2,
                                AbilityLibrary.getStartingLoadout(), vitality);

        assertTrue(run.hasPassive(PassiveLibrary.VITALITY));
        assertEquals(run.getMaxHealth(), run.getPlayerHealth(), DELTA);
        assertEquals(GameConfig.PLAYER_MAX_HEALTH + PassiveLibrary.VITALITY_HEALTH, run.getMaxHealth(), DELTA);
    }

    @Test
    void badLoadoutsAreRejected()
    {
        final List<String> empty;

        empty = new ArrayList<>();
        empty.add(null);

        assertThrows(IllegalArgumentException.class,
                     () -> new RunState(UnlockCatalog.getDefaultUnlocks(), 2, empty, null));
        assertThrows(IllegalArgumentException.class,
                     () -> new RunState(UnlockCatalog.getDefaultUnlocks(), 2,
                                        List.of(AbilityLibrary.BOLT, AbilityLibrary.BOLT), null));
        assertThrows(IllegalArgumentException.class,
                     () -> new RunState(UnlockCatalog.getDefaultUnlocks(), 2,
                                        List.of("a", "b", "c", "d", "e", "f", "g"), null));
    }

    @Test
    void settingsAreSavedAndLoaded() throws IOException
    {
        final SaveFile file;
        final SaveData data;
        final SaveData loaded;

        Files.deleteIfExists(Path.of(FILE_NAME));
        file = new SaveFile(FILE_NAME);
        data = SaveData.createNew();
        data.setVolume(35);
        data.setFullscreen(true);
        data.setShowDamageNumbers(false);

        try
        {
            file.save(data);
            loaded = file.load();
        }
        finally
        {
            Files.deleteIfExists(Path.of(FILE_NAME));
        }

        assertEquals(35, loaded.getVolume());
        assertTrue(loaded.isFullscreen());
        assertFalse(loaded.isShowDamageNumbers());
    }

    @Test
    void volumeIsKeptBetweenZeroAndOneHundred()
    {
        final SaveData data;

        data = SaveData.createNew();

        data.setVolume(250);
        assertEquals(100, data.getVolume());

        data.setVolume(-5);
        assertEquals(0, data.getVolume());
    }

    @Test
    void worldRecordsEventsForSounds()
    {
        final CircularArena   arena;
        final GameWorld       world;
        final InputState      input;
        final List<GameEvent> events;

        arena = GameWorld.createStandardArena();
        world = new GameWorld(arena, BossLibrary.createTrainingSentinel(arena));
        input = new InputState();

        input.mouseMoved(arena.getCenter());
        input.keyPressed(Controls.DODGE);
        input.keyPressed(Controls.getAbilityKey(0));
        world.update(1.0 / 60.0, input);

        events = world.takeEvents();

        assertTrue(events.contains(GameEvent.DODGE));
        /* slot 1 holds Arcane Bolt, which has its own zap sound */
        assertTrue(events.contains(GameEvent.ABILITY_ZAP));
        assertTrue(world.takeEvents().isEmpty());
    }
}
