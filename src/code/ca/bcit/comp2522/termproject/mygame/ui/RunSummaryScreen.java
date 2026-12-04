package ca.bcit.comp2522.termproject.mygame.ui;

import java.util.stream.Collectors;
import javafx.scene.control.Label;

import ca.bcit.comp2522.termproject.mygame.engine.GameSession;
import ca.bcit.comp2522.termproject.mygame.progression.Ability;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityBar;
import ca.bcit.comp2522.termproject.mygame.progression.Passive;
import ca.bcit.comp2522.termproject.mygame.progression.RunState;
import ca.bcit.comp2522.termproject.mygame.progression.SynergyGuide;

/**
 * The screen shown when a run ends, by defeat, by abandoning it, or by
 * beating every boss: the run's statistics, the final build with its
 * evolutions and passives, and the Embers earned.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class RunSummaryScreen extends MenuScreen
{
    private static final double PANEL_WIDTH = 720.0;
    private static final double PANEL_Y     = 70.0;

    private final GameSession session;
    private final Label       title;
    private final Label       statistics;
    private final Label       build;
    private RunState          run;
    private int               gauntletSize;

    /**
     * Builds the screen, hidden.
     *
     * @param session the session the screen belongs to
     * @throws IllegalArgumentException if session is null
     */
    public RunSummaryScreen(final GameSession session)
    {
        super(PANEL_WIDTH, PANEL_Y);

        if(session == null)
        {
            throw new IllegalArgumentException("The session must not be null");
        }

        this.session = session;

        title      = UiStyles.label("", UiStyles.TITLE);
        statistics = UiStyles.label("", UiStyles.TEXT);
        build      = UiStyles.label("", UiStyles.SMALL);

        getPanel().getChildren().addAll(title,
                                        statistics,
                                        UiStyles.label("Final build", UiStyles.HEADING),
                                        build,
                                        UiStyles.button("Main menu", session::openMainMenu));
    }

    /**
     * Shows the screen for a finished run.
     *
     * @param finishedRun the finished run
     * @param bossCount   the number of bosses in the gauntlet
     */
    public void show(final RunState finishedRun,
                     final int      bossCount)
    {
        this.run          = finishedRun;
        this.gauntletSize = bossCount;

        show();
    }

    @Override
    protected void refresh()
    {
        if(run.getBossesDefeated() >= gauntletSize)
        {
            title.setText("GAUNTLET COMPLETE!");
        }
        else
        {
            title.setText("RUN OVER");
        }

        statistics.setText(String.format("Bosses defeated: %d of %d\nTime fighting: %s\n" +
                                         "Damage dealt: %d     Damage taken: %d\n" +
                                         "Embers earned: %d     Embers now: %d",
                                         run.getBossesDefeated(), gauntletSize,
                                         formatTime(run.getSecondsPlayed()),
                                         Math.round(run.getDamageDealt()),
                                         Math.round(run.getDamageTaken()),
                                         run.getEmbersEarned(),
                                         session.getSave().getEmbers()));
        build.setText(describeBuild(run));
    }

    /* equipped abilities with their levels and evolutions, then passives */
    private static String describeBuild(final RunState run)
    {
        final StringBuilder text;
        final String        passives;

        text = new StringBuilder();

        for(int slot = 0; slot < AbilityBar.NUM_SLOTS; slot++)
        {
            final Ability ability;

            ability = run.getLoadout().getAbility(slot);

            if(ability != null)
            {
                text.append(slot + 1).append(". ").append(ability.getDisplayName())
                    .append("  (Lv ").append(ability.getLevel()).append(")\n");
            }
        }

        passives = run.getPassives()
                      .stream()
                      .map(Passive::getName)
                      .collect(Collectors.joining(", "));

        if(passives.isEmpty())
        {
            text.append("Passives: none");
        }
        else
        {
            text.append("Passives: ").append(passives);
        }

        for(final String synergy : SynergyGuide.describe(run))
        {
            text.append("\n").append(synergy);
        }

        return text.toString();
    }

    private static String formatTime(final double seconds)
    {
        final long wholeSeconds;

        wholeSeconds = (long) seconds;

        return String.format("%d:%02d", wholeSeconds / 60, wholeSeconds % 60);
    }
}
