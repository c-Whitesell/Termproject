package ca.bcit.comp2522.termproject.mygame.progression;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.attacks.BossLibrary;
import ca.bcit.comp2522.termproject.mygame.combat.CircularArena;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.InputState;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks a run's abilities, loadout, levels, evolutions, passives, health
 * carried between bosses, and rerolls.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class RunStateTest
{
    private static final double DELTA = 1e-9;

    private RunState run;

    @BeforeEach
    void setUp()
    {
        run = new RunState(UnlockCatalog.getDefaultUnlocks(), 2);
    }

    @Test
    void runStartsWithTheStartingAbilitiesEquipped()
    {
        assertEquals(5, run.getOwnedAbilities().size());
        assertEquals(AbilityLibrary.BOLT, run.getLoadout().getAbility(0).getId());
        assertNull(run.getLoadout().getAbility(5));
        assertEquals(run.getMaxHealth(), run.getPlayerHealth(), DELTA);
    }

    @Test
    void newAbilityIsOwnedButNotEquipped()
    {
        final Ability wave;

        wave = AbilityLibrary.create(AbilityLibrary.FLAME_WAVE);
        run.addAbility(wave);

        assertTrue(run.owns(AbilityLibrary.FLAME_WAVE));
        assertEquals(-1, run.getLoadout().findSlot(wave));
    }

    @Test
    void equippingAnEquippedAbilitySwapsTheSlots()
    {
        final Ability bolt;
        final Ability cleave;

        bolt   = run.getLoadout().getAbility(0);
        cleave = run.getLoadout().getAbility(1);

        run.equip(1, bolt);

        assertSame(bolt, run.getLoadout().getAbility(1));
        assertSame(cleave, run.getLoadout().getAbility(0));
    }

    @Test
    void equippingAnUnownedAbilityIsRejected()
    {
        assertThrows(IllegalArgumentException.class,
                     () -> run.equip(5, AbilityLibrary.create(AbilityLibrary.SHATTER)));
    }

    @Test
    void abilityLevelsUpThenEvolvesOnce()
    {
        final Ability bolt;

        bolt = run.getLoadout().getAbility(0);

        assertFalse(bolt.canEvolve());
        bolt.levelUp();
        bolt.levelUp();
        assertFalse(bolt.canLevelUp());
        assertTrue(bolt.canEvolve());

        bolt.evolve(bolt.getEvolutionOptions().get(1));

        assertFalse(bolt.canEvolve());
        assertEquals("Arcane Bolt (Corruption)", bolt.getDisplayName());
        assertThrows(IllegalStateException.class, () -> bolt.evolve(bolt.getEvolutionOptions().get(0)));
    }

    @Test
    void vitalityRaisesMaximumAndCurrentHealth()
    {
        final Passive vitality;

        vitality = PassiveLibrary.getAll().get(0);
        run.addPassive(vitality);

        assertEquals(GameConfig.PLAYER_MAX_HEALTH + PassiveLibrary.VITALITY_HEALTH, run.getMaxHealth(), DELTA);
        assertEquals(run.getMaxHealth(), run.getPlayerHealth(), DELTA);
        assertTrue(run.hasPassive(PassiveLibrary.VITALITY));
    }

    @Test
    void healthCarriesOverWithPartialRecoveryAfterAVictory()
    {
        final CircularArena arena;
        final GameWorld     world;

        arena = GameWorld.createStandardArena();
        world = new GameWorld(arena, BossLibrary.createTrainingSentinel(arena), run::createPlayer);

        world.getPlayer().getHealth().damage(70.0);
        world.getBoss().takeDamage(1e9);
        world.update(1.0 / 60.0, new InputState());

        run.recordEncounter(world);

        /* 30 left + 40% of 100 recovered */
        assertEquals(70.0, run.getPlayerHealth(), DELTA);
        assertEquals(1, run.getBossesDefeated());
    }

    @Test
    void nextPlayerStartsWithTheCarriedHealth()
    {
        final RunState hurt;
        final Player   player;

        hurt = new RunState(UnlockCatalog.getDefaultUnlocks(), 0);
        hurt.addPassive(PassiveLibrary.getAll().get(0));
        player = hurt.createPlayer(Vector2.ZERO);

        assertEquals(hurt.getMaxHealth(), player.getHealth().getMaximum(), DELTA);
        assertEquals(hurt.getPlayerHealth(), player.getHealth().getCurrent(), DELTA);
    }

    @Test
    void rerollsRunOut()
    {
        run.useReroll();
        run.useReroll();

        assertEquals(0, run.getRerollsLeft());
        assertThrows(IllegalStateException.class, run::useReroll);
    }
}
