package ca.bcit.comp2522.termproject.mygame.attacks;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.combat.CircularArena;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that boss files are read correctly and that mistakes in them are
 * reported clearly instead of crashing the game.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class BossLoaderTest
{
    private static final double        DELTA = 1e-9;
    private static final CircularArena ARENA = GameWorld.createStandardArena();

    private static final String VALID =
        "# a comment\n" +
        "[boss]\n" +
        "name: Test Boss\n" +
        "health: 1000\n" +
        "hitbox: 40\n" +
        "size: 50\n" +
        "opening: 1.5\n" +
        "color: #123abc\n" +
        "\n" +
        "[phase]\n" +
        "name: Second\n" +
        "health: 0.5\n" +
        "attacks: orb, ring\n" +
        "pace: 0.5\n" +
        "combos: orb + ring\n" +
        "combo chance: 0.25\n" +
        "\n" +
        "[phase]\n" +
        "name: First\n" +
        "health: 1.0\n" +
        "attacks: orb\n" +
        "\n" +
        "[attack orb]\n" +
        "name: Orb\n" +
        "shape: circle 80\n" +
        "targeting: track 0.5\n" +
        "damage: 20\n" +
        "windup: 2.0\n" +
        "recovery: 1.0\n" +
        "effect: burn 4 3\n" +
        "\n" +
        "[attack ring]\n" +
        "name: Ring\n" +
        "shape: donut 100 400\n" +
        "targeting: fixed\n" +
        "damage: 30\n" +
        "windup: 2.4\n" +
        "recovery: 0.8\n";

    @Test
    void validFileIsReadCompletely() throws BossDataException
    {
        final BossDefinition boss;

        boss = load(VALID);

        assertEquals("Test Boss", boss.getName());
        assertEquals(1000.0, boss.getMaxHealth(), DELTA);
        assertEquals("#123abc", boss.getColor());
        assertEquals(2, boss.getPhases().size());
    }

    @Test
    void phasesAreSortedFromFullHealthDown() throws BossDataException
    {
        final BossDefinition boss;

        boss = load(VALID);

        assertEquals("First", boss.getPhases().get(0).getName());
        assertEquals("Second", boss.getPhases().get(1).getName());
    }

    @Test
    void paceScalesThePhasesTimings() throws BossDataException
    {
        final AttackDefinition fastOrb;

        fastOrb = load(VALID).getPhases().get(1).getAttacks().get(0);

        assertEquals(1.0, fastOrb.getWindupSeconds(), DELTA);
        assertEquals(0.25, fastOrb.getLockSeconds(), DELTA);
        assertEquals(Targeting.TRACK_PLAYER, fastOrb.getTargeting());
        assertTrue(fastOrb.hasEffect());
    }

    @Test
    void combosAreRead() throws BossDataException
    {
        final BossPhase second;

        second = load(VALID).getPhases().get(1);

        assertEquals(1, second.getCombos().size());
        assertEquals(2, second.getCombos().get(0).size());
        assertEquals(0.25, second.getComboChance(), DELTA);
    }

    @Test
    void unknownAttackIsReported()
    {
        assertProblem(VALID.replace("attacks: orb\n", "attacks: orbb\n"), "unknown attack");
    }

    @Test
    void misspelledKeyIsReported()
    {
        /* a misspelled required key is reported as missing; an optional one as unknown */
        assertProblem(VALID.replace("damage: 30", "damgae: 30"), "missing \"damage\"");
        assertProblem(VALID.replace("effect: burn", "efect: burn"), "unknown key");
    }

    @Test
    void badNumberIsReported()
    {
        assertProblem(VALID.replace("health: 1000", "health: lots"), "not a number");
    }

    @Test
    void badShapeIsReported()
    {
        assertProblem(VALID.replace("donut 100 400", "donut 400 100"), "bad shape size");
        assertProblem(VALID.replace("circle 80", "square 80"), "shape must be");
    }

    @Test
    void badColourIsReported()
    {
        assertProblem(VALID.replace("#123abc", "red"), "color");
    }

    @Test
    void missingFirstPhaseIsReported()
    {
        assertProblem(VALID.replace("health: 1.0\n", "health: 0.9\n"), "full health");
    }

    @Test
    void missingFileIsReported()
    {
        assertThrows(BossDataException.class,
                     () -> BossLoader.loadFile("no/such/boss.txt", ARENA));
    }

    @Test
    void realFirstBossFileLoads() throws BossDataException
    {
        final BossDefinition boss;

        boss = BossLoader.loadFile(GameConfig.FIRST_BOSS_FILE, ARENA);

        assertEquals("Ember Warden", boss.getName());
        assertEquals(2, boss.getPhases().size());
    }

    @Test
    void everyGauntletBossFileLoads() throws BossDataException
    {
        for(final String file : GameConfig.GAUNTLET_FILES)
        {
            assertTrue(BossLoader.loadFile(file, ARENA).getPhases().size() >= 1, file);
        }
    }

    private static BossDefinition load(final String text) throws BossDataException
    {
        return BossLoader.load(new Scanner(text), ARENA, "test");
    }

    private static void assertProblem(final String text,
                                      final String expectedWords)
    {
        final BossDataException problem;

        problem = assertThrows(BossDataException.class, () -> load(text));

        assertTrue(problem.getMessage().contains(expectedWords),
                   "Message was: " + problem.getMessage());
    }
}
