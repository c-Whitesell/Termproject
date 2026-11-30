import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import javafx.scene.layout.Pane;

/**
 * Runs MyGame from fight to fight: it owns the current run and the current
 * encounter, decides which screen is showing, awards Embers and saves
 * progress.
 *
 * The flow of a run:
 *   fight -> short result pause -> intermission (reward + loadout) -> next fight
 *   ... until the player dies or every boss is defeated -> run summary
 *
 * Dying to a milestone boss does not end the run: after the result pause
 * the same fight starts again, with the build and health the player had
 * when it began.
 *
 * GameLoop calls update() and render() every frame; the screens call the
 * public methods when the player clicks something.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class GameSession
{
    // which part of the flow is showing
    private enum Screen
    {
        COMBAT,
        RESULT,
        INTERMISSION,
        SUMMARY
    }

    private final CircularArena        arena;
    private final List<BossDefinition> gauntlet;
    private final SaveFile             saveFile;
    private final SaveData             save;
    private final Random               random;
    private final CombatHud            hud;
    private final IntermissionScreen   intermission;
    private final RunSummaryScreen     summary;
    private final Pane                 uiRoot;
    private RunState                   run;
    private GameWorld                  world;
    private Screen                     screen;
    private double                     resultSecondsLeft;
    private boolean                    runOver;
    private boolean                    retrying;
    private String                     earnedText;

    /**
     * Loads the saved progress and starts the first run.
     *
     * @param arena    the arena every fight takes place in
     * @param gauntlet the bosses, in the order they are fought
     * @param saveFile where progress is kept
     * @throws IllegalArgumentException if a value is null or the gauntlet is empty
     */
    public GameSession(final CircularArena        arena,
                       final List<BossDefinition> gauntlet,
                       final SaveFile             saveFile)
    {
        if(arena == null || gauntlet == null || gauntlet.isEmpty() || saveFile == null)
        {
            throw new IllegalArgumentException("A session needs an arena, bosses and a save file");
        }

        this.arena        = arena;
        this.gauntlet     = List.copyOf(gauntlet);
        this.saveFile     = saveFile;
        this.save         = saveFile.load();
        this.random       = new Random();
        this.hud          = new CombatHud();
        this.intermission = new IntermissionScreen(this);
        this.summary      = new RunSummaryScreen(this);
        this.uiRoot       = new Pane(hud.getNode(), intermission.getNode(), summary.getNode());

        // clicks on empty parts of the UI layer fall through to the game
        uiRoot.setPickOnBounds(false);
        hud.getNode().setMouseTransparent(true);

        startNewRun();
    }

    /**
     * @return the node holding the HUD and the menu screens
     */
    public Pane getUiNode()
    {
        return uiRoot;
    }

    /**
     * Starts a new run with the unlocked abilities and rerolls, at the first boss.
     */
    public void startNewRun()
    {
        final int rerolls;

        if(save.isUnlocked(UnlockCatalog.EXTRA_REROLL))
        {
            rerolls = GameConfig.BASE_REROLLS + 1;
        }
        else
        {
            rerolls = GameConfig.BASE_REROLLS;
        }

        run      = new RunState(unlockedAbilityIds(), rerolls);
        runOver  = false;
        retrying = false;

        startEncounter();
    }

    /**
     * Leaves the intermission and starts the fight with the next boss.
     */
    public void continueToNextBoss()
    {
        startEncounter();
    }

    /**
     * Moves the session forward by one update.
     *
     * @param seconds the length of the update
     * @param input   what the player is pressing
     */
    public void update(final double     seconds,
                       final InputState input)
    {
        if(screen == Screen.COMBAT)
        {
            world.update(seconds, input);

            if(world.getState() != EncounterState.IN_PROGRESS)
            {
                finishEncounter();
            }
        }
        else if(screen == Screen.RESULT)
        {
            // effects keep fading while the result is shown
            world.update(seconds, input);
            resultSecondsLeft -= seconds;

            if(resultSecondsLeft <= 0.0)
            {
                showNextScreen();
            }
        }
    }

    /**
     * Draws the current encounter and the HUD.
     *
     * @param renderer draws the world
     */
    public void render(final Renderer renderer)
    {
        renderer.render(world);

        if(screen == Screen.COMBAT || screen == Screen.RESULT)
        {
            hud.update(world);
        }
    }

    /**
     * @return a new set of reward choices for the current run
     */
    public List<Reward> rollRewards()
    {
        return RewardGenerator.generate(run, random, GameConfig.REWARD_CHOICES);
    }

    /**
     * Buys a permanent unlock and saves at once.
     *
     * @param unlock the unlock to buy
     * @return true if it was bought
     */
    public boolean purchase(final Unlock unlock)
    {
        final boolean bought;

        bought = save.purchase(unlock);

        if(bought)
        {
            saveProgress();
        }

        return bought;
    }

    /**
     * @return the current run
     */
    public RunState getRun()
    {
        return run;
    }

    /**
     * @return the saved progress
     */
    public SaveData getSave()
    {
        return save;
    }

    /**
     * @return the current (or just finished) encounter
     */
    public GameWorld getWorld()
    {
        return world;
    }

    private List<String> unlockedAbilityIds()
    {
        return AbilityLibrary.getAllIds()
                             .stream()
                             .filter(save::isUnlocked)
                             .collect(Collectors.toList());
    }

    private void startEncounter()
    {
        world  = new GameWorld(arena, gauntlet.get(run.getBossesDefeated()), run::createPlayer);
        screen = Screen.COMBAT;

        intermission.hide();
        summary.hide();
        hud.getNode().setVisible(true);

        // take the keyboard back from any menu control
        if(uiRoot.getScene() != null)
        {
            uiRoot.getScene().getRoot().requestFocus();
        }
    }

    /*
     * Called once when a fight ends: the run records it, a victory earns
     * Embers, a defeat or the last victory ends the run, and the progress
     * is saved straight away so nothing is lost if the game is closed.
     */
    private void finishEncounter()
    {
        if(world.getState() == EncounterState.PLAYER_DEFEATED && world.getBoss().getDefinition().isMilestone())
        {
            run.recordFailedAttempt(world);
            retrying          = true;
            screen            = Screen.RESULT;
            resultSecondsLeft = GameConfig.RESULT_PAUSE_SECONDS;
            return;
        }

        run.recordEncounter(world);

        if(world.getState() == EncounterState.BOSS_DEFEATED)
        {
            awardEmbers();
        }

        if(world.getState() == EncounterState.PLAYER_DEFEATED ||
           run.getBossesDefeated() >= gauntlet.size())
        {
            endRun();
        }

        saveProgress();

        screen            = Screen.RESULT;
        resultSecondsLeft = GameConfig.RESULT_PAUSE_SECONDS;
    }

    // the guaranteed reward grows with each boss; the bonuses are optional extras
    private void awardEmbers()
    {
        final boolean flawless;
        final boolean swift;
        int           total;

        flawless = world.getDamageTaken() <= 0.0;
        swift    = world.getElapsedSeconds() <= GameConfig.SWIFT_SECONDS;
        total    = GameConfig.EMBERS_PER_BOSS * run.getBossesDefeated();

        if(flawless)
        {
            total += GameConfig.FLAWLESS_BONUS;
        }

        if(swift)
        {
            total += GameConfig.SWIFT_BONUS;
        }

        if(world.getBoss().getDefinition().isMilestone())
        {
            total += GameConfig.MILESTONE_BONUS;
        }

        run.addEmbers(total);
        save.addEmbers(total);
        earnedText = "+" + total + " Embers" + describeBonuses(flawless, swift);
    }

    // e.g. " (flawless bonus, swift bonus)", or "" with no bonus
    private static String describeBonuses(final boolean flawless,
                                          final boolean swift)
    {
        if(flawless && swift)
        {
            return " (flawless bonus, swift bonus)";
        }

        if(flawless)
        {
            return " (flawless bonus)";
        }

        if(swift)
        {
            return " (swift bonus)";
        }

        return "";
    }

    private void endRun()
    {
        final boolean completed;

        completed = run.getBossesDefeated() >= gauntlet.size();

        if(completed)
        {
            run.addEmbers(GameConfig.GAUNTLET_BONUS);
            save.addEmbers(GameConfig.GAUNTLET_BONUS);
        }

        save.recordRun(run.getBossesDefeated(), completed);
        runOver = true;
    }

    private void showNextScreen()
    {
        if(retrying)
        {
            // same fight, same build, same starting health
            retrying = false;
            world.restart();
            screen = Screen.COMBAT;
            return;
        }

        hud.getNode().setVisible(false);

        if(runOver)
        {
            screen = Screen.SUMMARY;
            summary.show(run, gauntlet.size());
        }
        else
        {
            screen = Screen.INTERMISSION;
            intermission.show(world.getBoss().getName(), earnedText,
                              gauntlet.get(run.getBossesDefeated()));
        }
    }

    private void saveProgress()
    {
        try
        {
            saveFile.save(save);
        }
        catch(final IOException e)
        {
            System.out.println("Progress could not be saved: " + e.getMessage());
        }
    }
}
