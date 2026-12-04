package ca.bcit.comp2522.termproject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.attacks.ActiveAttack;
import ca.bcit.comp2522.termproject.mygame.attacks.AttackDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.AttackStep;
import ca.bcit.comp2522.termproject.mygame.attacks.CircleShape;
import ca.bcit.comp2522.termproject.mygame.attacks.ConeShape;
import ca.bcit.comp2522.termproject.mygame.attacks.DonutShape;
import ca.bcit.comp2522.termproject.mygame.attacks.LineShape;
import ca.bcit.comp2522.termproject.mygame.attacks.MoveStep;
import ca.bcit.comp2522.termproject.mygame.attacks.ShapeFactories;
import ca.bcit.comp2522.termproject.mygame.attacks.Targeting;
import ca.bcit.comp2522.termproject.mygame.combat.AreaFlash;
import ca.bcit.comp2522.termproject.mygame.combat.Boss;
import ca.bcit.comp2522.termproject.mygame.combat.FloatingText;
import ca.bcit.comp2522.termproject.mygame.combat.Player;
import ca.bcit.comp2522.termproject.mygame.combat.Projectile;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityLibrary;
import ca.bcit.comp2522.termproject.mygame.progression.EvolutionReward;
import ca.bcit.comp2522.termproject.mygame.progression.LevelUpReward;
import ca.bcit.comp2522.termproject.mygame.progression.NewAbilityReward;
import ca.bcit.comp2522.termproject.mygame.progression.PassiveReward;
import ca.bcit.comp2522.termproject.mygame.progression.RunState;
import ca.bcit.comp2522.termproject.mygame.progression.SaveFile;
import ca.bcit.comp2522.termproject.wordgame.Score;
import ca.bcit.comp2522.termproject.wordgame.WordGame;
import ca.bcit.comp2522.termproject.wordgame.World;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Checks that classes refuse bad arguments with a clear exception instead of
 * failing later in a confusing way, and that a damaged score file is
 * reported as an IOException (which WordGame handles) rather than crashing.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class SafetyTest
{
    private static final String SCORE_FILE = "test_safety_score.txt";

    @Test
    void scoreRejectsMissingDateAndNegativeCounts()
    {
        assertThrows(IllegalArgumentException.class, () -> new Score(null, 1, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Score(LocalDateTime.now(), -1, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Score(LocalDateTime.now(), 1, 1, -1, 1));
    }

    @Test
    void damagedScoreFileIsAnIoExceptionNotACrash() throws IOException
    {
        Files.writeString(Path.of(SCORE_FILE),
                          "Date and Time: 2026-12-01 10:00:00\nGames Played: -2\nCorrect First Attempts: 1\n" +
                          "Correct Second Attempts: 1\nIncorrect Attempts: 1\nScore: 3 points\n",
                          StandardCharsets.UTF_8);

        try
        {
            assertThrows(IOException.class, () -> Score.readScoresFromFile(SCORE_FILE));
        }
        finally
        {
            Files.deleteIfExists(Path.of(SCORE_FILE));
        }
    }

    @Test
    void wordGameAndWorldRejectMissingArguments()
    {
        assertThrows(IllegalArgumentException.class, () -> new WordGame(null));
        assertThrows(IllegalArgumentException.class, () -> new World(null));
    }

    @Test
    void shapesRejectMissingPositions()
    {
        assertThrows(IllegalArgumentException.class, () -> new CircleShape(null, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new DonutShape(null, 10.0, 20.0));
        assertThrows(IllegalArgumentException.class, () -> new ConeShape(null, 0.0, 1.0, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new LineShape(null, 0.0, 10.0, 5.0));
    }

    @Test
    void gameObjectsRejectMissingOrBadArguments()
    {
        assertThrows(IllegalArgumentException.class, () -> new Boss(null, Vector2.ZERO));
        assertThrows(IllegalArgumentException.class,
                     () -> new Player(Vector2.ZERO, AbilityLibrary.createStarterBar(), null));
        assertThrows(IllegalArgumentException.class,
                     () -> new Projectile(Vector2.ZERO, Vector2.ZERO, 0.0, 10.0, 1.0, null));
        assertThrows(IllegalArgumentException.class, () -> new AreaFlash(null, true));
        assertThrows(IllegalArgumentException.class,
                     () -> new FloatingText(Vector2.ZERO, null, FloatingText.Kind.INFO));
        assertThrows(IllegalArgumentException.class, () -> new MoveStep(null));
        assertThrows(IllegalArgumentException.class, () -> new SaveFile(null));
        assertThrows(IllegalArgumentException.class, () -> new RunState(null, 2));
    }

    @Test
    void rewardsRejectMissingArguments()
    {
        assertThrows(IllegalArgumentException.class, () -> new LevelUpReward(null));
        assertThrows(IllegalArgumentException.class, () -> new PassiveReward(null));
        assertThrows(IllegalArgumentException.class, () -> new NewAbilityReward(null));
        assertThrows(IllegalArgumentException.class, () -> new NewAbilityReward("no_such_ability"));
        assertThrows(IllegalArgumentException.class,
                     () -> new EvolutionReward(AbilityLibrary.create(AbilityLibrary.BOLT), null));
    }

    @Test
    void attacksRejectMissingArguments()
    {
        final AttackDefinition poke;

        poke = new AttackDefinition("Poke", Targeting.FIXED, ShapeFactories.circleOnOrigin(10.0),
                                    1.0, 1.0, 0.0, 1.0);

        assertThrows(IllegalArgumentException.class, () -> new ActiveAttack(poke, null, Vector2.ZERO, null));
        assertThrows(IllegalArgumentException.class, () -> new AttackStep(List.of()));
    }
}
