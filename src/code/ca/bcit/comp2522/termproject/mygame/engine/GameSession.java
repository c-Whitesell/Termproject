package ca.bcit.comp2522.termproject.mygame.engine;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javafx.scene.layout.Pane;

import ca.bcit.comp2522.termproject.mygame.attacks.BossDefinition;
import ca.bcit.comp2522.termproject.mygame.combat.CircularArena;
import ca.bcit.comp2522.termproject.mygame.combat.EncounterState;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.graphics.Renderer;
import ca.bcit.comp2522.termproject.mygame.graphics.SoundEffects;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityLibrary;
import ca.bcit.comp2522.termproject.mygame.progression.Passive;
import ca.bcit.comp2522.termproject.mygame.progression.Reward;
import ca.bcit.comp2522.termproject.mygame.progression.RewardGenerator;
import ca.bcit.comp2522.termproject.mygame.progression.RunState;
import ca.bcit.comp2522.termproject.mygame.progression.SaveData;
import ca.bcit.comp2522.termproject.mygame.progression.SaveFile;
import ca.bcit.comp2522.termproject.mygame.progression.Unlock;
import ca.bcit.comp2522.termproject.mygame.progression.UnlockCatalog;
import ca.bcit.comp2522.termproject.mygame.ui.CombatHud;
import ca.bcit.comp2522.termproject.mygame.ui.IntermissionScreen;
import ca.bcit.comp2522.termproject.mygame.ui.MainMenuScreen;
import ca.bcit.comp2522.termproject.mygame.ui.MenuScreen;
import ca.bcit.comp2522.termproject.mygame.ui.PauseScreen;
import ca.bcit.comp2522.termproject.mygame.ui.PreparationScreen;
import ca.bcit.comp2522.termproject.mygame.ui.RunSummaryScreen;
import ca.bcit.comp2522.termproject.mygame.ui.SettingsScreen;
import ca.bcit.comp2522.termproject.mygame.ui.UnlocksScreen;

/**
 * Runs MyGame from screen to screen: it owns the current run and the
 * current encounter, decides which screen is showing, awards Embers, saves
 * progress and plays sound effects.
 *
 * The flow:
 *   main menu -> preparation -> fight -> result pause -> intermission -> next fight
 *   ... until the player dies, abandons, or defeats every boss -> run summary -> main menu
 *
 * Dying to a milestone boss does not end the run: after the result pause
 * the same fight starts again, with the build and health the player had
 * when it began. Esc pauses a fight; the fight is frozen while paused.
 *
 * GameLoop calls update() and render() every frame; the screens call the
 * public methods when the player clicks something.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class GameSession
{
    /* which part of the flow is showing */
    private enum Screen
    {
        MAIN_MENU,
        PREPARATION,
        UNLOCKS,
        SETTINGS,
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
    private final Runnable             closeWindow;
    private final Consumer<Boolean>    setFullscreen;
    private final SoundEffects         sounds;
    private final CombatHud            hud;
    private final MainMenuScreen       mainMenu;
    private final PreparationScreen    preparation;
    private final UnlocksScreen        unlocks;
    private final SettingsScreen       settings;
    private final PauseScreen          pause;
    private final IntermissionScreen   intermission;
    private final RunSummaryScreen     summary;
    private final List<MenuScreen>     menus;
    private final Pane                 uiRoot;
    private final List<GameEvent>      visualEvents;
    private RunState                   run;
    private GameWorld                  world;
    private Screen                     screen;
    private Screen                     settingsReturn;
    private boolean                    paused;
    private double                     resultSecondsLeft;
    private boolean                    runOver;
    private boolean                    retrying;
    private String                     earnedText;

    /**
     * Loads the saved progress and opens the main menu.
     *
     * @param arena         the arena every fight takes place in
     * @param gauntlet      the bosses, in the order they are fought
     * @param saveFile      where progress is kept
     * @param closeWindow   closes the game window (back to the terminal menu)
     * @param setFullscreen switches the game window in or out of fullscreen
     * @throws IllegalArgumentException if a value is null or the gauntlet is empty
     */
    public GameSession(final CircularArena        arena,
                       final List<BossDefinition> gauntlet,
                       final SaveFile             saveFile,
                       final Runnable             closeWindow,
                       final Consumer<Boolean>    setFullscreen)
    {
        if(arena == null || gauntlet == null || gauntlet.isEmpty() || saveFile == null ||
           closeWindow == null || setFullscreen == null)
        {
            throw new IllegalArgumentException("A session needs an arena, bosses, a save file and window controls");
        }

        this.arena         = arena;
        this.gauntlet      = List.copyOf(gauntlet);
        this.saveFile      = saveFile;
        this.save          = saveFile.load();
        this.random        = new Random();
        this.closeWindow   = closeWindow;
        this.setFullscreen = setFullscreen;
        this.sounds        = new SoundEffects(save.getVolume() / 100.0);
        this.hud           = new CombatHud();
        this.mainMenu      = new MainMenuScreen(this);
        this.preparation   = new PreparationScreen(this);
        this.unlocks       = new UnlocksScreen(this);
        this.settings      = new SettingsScreen(this);
        this.pause         = new PauseScreen(this);
        this.intermission  = new IntermissionScreen(this);
        this.summary       = new RunSummaryScreen(this);
        this.menus         = List.of(mainMenu, preparation, unlocks, settings, pause, intermission, summary);
        this.uiRoot        = new Pane(hud.getNode());
        this.visualEvents  = new ArrayList<>();
        this.paused        = false;

        for(final MenuScreen menu : menus)
        {
            uiRoot.getChildren().add(menu.getNode());
        }

        /* clicks on empty parts of the UI layer fall through to the game */
        uiRoot.setPickOnBounds(false);
        hud.getNode().setMouseTransparent(true);

        openMainMenu();
    }

    /**
     * @return the node holding the HUD and the menu screens
     */
    public Pane getUiNode()
    {
        return uiRoot;
    }

    /**
     * Shows the main menu. Any fight in progress is dropped.
     */
    public void openMainMenu()
    {
        world  = null;
        paused = false;
        showOnly(Screen.MAIN_MENU, mainMenu);
    }

    /**
     * Shows the preparation screen for a new run.
     */
    public void openPreparation()
    {
        showOnly(Screen.PREPARATION, preparation);
    }

    /**
     * Shows the unlock shop.
     */
    public void openUnlocks()
    {
        showOnly(Screen.UNLOCKS, unlocks);
    }

    /**
     * Shows the settings, from the main menu or from the pause menu.
     */
    public void openSettings()
    {
        if(paused)
        {
            settingsReturn = Screen.COMBAT;
        }
        else
        {
            settingsReturn = Screen.MAIN_MENU;
        }

        showOnly(Screen.SETTINGS, settings);
    }

    /**
     * Saves the settings and goes back to where they were opened from.
     */
    public void closeSettings()
    {
        saveProgress();

        if(settingsReturn == Screen.COMBAT)
        {
            /* back to the (still paused) fight's pause menu */
            showOnly(Screen.COMBAT, pause);
        }
        else
        {
            openMainMenu();
        }
    }

    /**
     * Applies the current settings at once (volume and fullscreen).
     */
    public void applySettings()
    {
        sounds.setVolume(save.getVolume() / 100.0);
        setFullscreen.accept(save.isFullscreen());
    }

    /**
     * Starts a run with the chosen loadout and bonus, at the first boss.
     *
     * @param loadoutIds    the ability id for each slot (null for empty)
     * @param startingBonus a passive to start with, or null
     */
    public void startRun(final List<String> loadoutIds,
                         final Passive      startingBonus)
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

        run      = new RunState(getUnlockedAbilityIds(), rerolls, loadoutIds, startingBonus);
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
     * Reacts to Esc: pauses or resumes a fight, leaves a menu, or (on the
     * main menu) goes back to the terminal menu.
     */
    public void handleBack()
    {
        switch(screen)
        {
            case COMBAT:
                if(paused)
                {
                    resume();
                }
                else
                {
                    paused = true;
                    pause.show();
                }
                break;

            case SETTINGS:
                closeSettings();
                break;

            case PREPARATION:
            case UNLOCKS:
            case SUMMARY:
                openMainMenu();
                break;

            case MAIN_MENU:
                quitGame();
                break;

            default:
                /* the result pause and the intermission ignore Esc */
                break;
        }
    }

    /**
     * Unfreezes a paused fight.
     */
    public void resume()
    {
        paused = false;
        pause.hide();
        takeKeyboardFocus();
    }

    /**
     * Ends the current run early, as a loss, and shows its summary.
     */
    public void abandonRun()
    {
        paused = false;

        run.recordFailedAttempt(world);
        endRun();
        saveProgress();
        showSummary();
    }

    /**
     * Saves and closes the game window, going back to the terminal menu.
     */
    public void quitGame()
    {
        saveProgress();
        closeWindow.run();
    }

    /**
     * Moves the session forward by one update. Fights only move while they
     * are being played (not paused, not in a menu).
     *
     * @param seconds the length of the update
     * @param input   what the player is pressing
     */
    public void update(final double     seconds,
                       final InputState input)
    {
        if(paused || (screen != Screen.COMBAT && screen != Screen.RESULT))
        {
            return;
        }

        world.update(seconds, input);
        playSounds();

        if(screen == Screen.COMBAT && world.getState() != EncounterState.IN_PROGRESS)
        {
            finishEncounter();
        }
        else if(screen == Screen.RESULT)
        {
            resultSecondsLeft -= seconds;

            if(resultSecondsLeft <= 0.0)
            {
                showNextScreen();
            }
        }
    }

    /**
     * Draws the current encounter (or an empty arena behind the menus) and the HUD.
     *
     * @param renderer draws the world
     */
    public void render(final Renderer renderer)
    {
        renderer.setShowTexts(save.isShowDamageNumbers());

        for(final GameEvent event : visualEvents)
        {
            renderer.react(event);
        }

        visualEvents.clear();

        if(world == null)
        {
            renderer.renderEmptyArena(arena);
            return;
        }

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
     * @return the ids of every unlocked ability, in the library's order
     */
    public List<String> getUnlockedAbilityIds()
    {
        return AbilityLibrary.getAllIds()
                             .stream()
                             .filter(save::isUnlocked)
                             .collect(Collectors.toList());
    }

    /**
     * @return the current run
     */
    public RunState getRun()
    {
        return run;
    }

    /**
     * @return the saved progress and settings
     */
    public SaveData getSave()
    {
        return save;
    }

    /**
     * @return the current (or just finished) encounter, or null in the menus
     */
    public GameWorld getWorld()
    {
        return world;
    }

    /* hides every menu screen, then shows one; the HUD only shows during fights */
    private void showOnly(final Screen     newScreen,
                          final MenuScreen menu)
    {
        hideAllMenus();
        hud.getNode().setVisible(newScreen == Screen.COMBAT);
        screen = newScreen;
        menu.show();
    }

    private void hideAllMenus()
    {
        for(final MenuScreen menu : menus)
        {
            menu.hide();
        }
    }

    private void startEncounter()
    {
        hideAllMenus();

        world  = new GameWorld(arena, gauntlet.get(run.getBossesDefeated()), run::createPlayer);
        screen = Screen.COMBAT;
        paused = false;

        hud.getNode().setVisible(true);
        takeKeyboardFocus();
    }

    /* takes the keyboard back from any menu control, so Space and 1-6 reach the game */
    private void takeKeyboardFocus()
    {
        if(uiRoot.getScene() != null)
        {
            uiRoot.getScene().getRoot().requestFocus();
        }
    }

    /*
     * each kind of event makes its sound (and visual reaction) at most once
     * per update, so a burst of projectiles does not stack up
     */
    private void playSounds()
    {
        final Set<GameEvent> played;

        played = EnumSet.noneOf(GameEvent.class);

        for(final GameEvent event : world.takeEvents())
        {
            if(played.add(event))
            {
                sounds.play(event);
                visualEvents.add(event);
            }
        }
    }

    /*
     * Called once when a fight ends. A milestone death only records the
     * attempt; otherwise the run records the fight, a victory earns Embers,
     * a defeat or the last victory ends the run, and the progress is saved
     * straight away so nothing is lost if the game is closed.
     */
    private void finishEncounter()
    {
        if(world.getState() == EncounterState.PLAYER_DEFEATED && world.getBoss().getDefinition().isMilestone())
        {
            run.recordFailedAttempt(world);
            retrying = true;
        }
        else
        {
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
        }

        screen            = Screen.RESULT;
        resultSecondsLeft = GameConfig.RESULT_PAUSE_SECONDS;
    }

    /* the guaranteed reward grows with each boss; the bonuses are optional extras */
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

    /* e.g. " (flawless bonus, swift bonus)", or "" with no bonus */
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
            /* same fight, same build, same starting health */
            retrying = false;
            world.restart();
            screen = Screen.COMBAT;
            return;
        }

        if(runOver)
        {
            showSummary();
        }
        else
        {
            hideAllMenus();
            hud.getNode().setVisible(false);
            screen = Screen.INTERMISSION;
            intermission.show(world.getBoss().getName(), earnedText, gauntlet.get(run.getBossesDefeated()));
        }
    }

    private void showSummary()
    {
        hideAllMenus();
        hud.getNode().setVisible(false);
        screen = Screen.SUMMARY;
        summary.show(run, gauntlet.size());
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
