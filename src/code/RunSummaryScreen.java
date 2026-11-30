import java.util.stream.Collectors;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The screen shown when a run ends, by defeat or by beating every boss:
 * the run's statistics, the final build, the Embers earned, the permanent
 * unlocks that can be bought, and a button to start a new run.
 *
 * (Once the main menu exists, the shop and the new-run button move there.)
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class RunSummaryScreen
{
    private static final double PANEL_WIDTH = 820.0;
    private static final double PANEL_Y     = 40.0;
    private static final double SPACING     = 8.0;
    private static final double BUY_WIDTH   = 130.0;

    private final GameSession session;
    private final VBox        panel;
    private final Label       title;
    private final Label       statistics;
    private final Label       build;
    private final Label       embers;
    private final VBox        shop;

    /**
     * Builds the screen, hidden.
     *
     * @param session the session the screen belongs to
     */
    public RunSummaryScreen(final GameSession session)
    {
        this.session = session;

        title      = UiStyles.label("", UiStyles.TITLE);
        statistics = UiStyles.label("", UiStyles.TEXT);
        build      = UiStyles.label("", UiStyles.SMALL);
        embers     = UiStyles.label("", UiStyles.TEXT);
        shop       = new VBox(SPACING);

        panel = new VBox(SPACING,
                         title,
                         statistics,
                         UiStyles.label("Final build", UiStyles.HEADING),
                         build,
                         UiStyles.label("Permanent unlocks", UiStyles.HEADING),
                         embers,
                         shop,
                         UiStyles.button("Start a new run", session::startNewRun));
        panel.setStyle(UiStyles.PANEL);
        panel.setPrefWidth(PANEL_WIDTH);
        panel.setMaxWidth(PANEL_WIDTH);
        panel.relocate((GameConfig.VIRTUAL_WIDTH - PANEL_WIDTH) / 2.0, PANEL_Y);
        panel.setVisible(false);
    }

    /**
     * @return the node to add to the HUD layer
     */
    public VBox getNode()
    {
        return panel;
    }

    /**
     * Fills in the screen for a finished run and shows it.
     *
     * @param run          the finished run
     * @param gauntletSize the number of bosses in the gauntlet
     */
    public void show(final RunState run,
                     final int      gauntletSize)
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
                                         "Damage dealt: %d     Damage taken: %d\nEmbers earned: %d",
                                         run.getBossesDefeated(), gauntletSize,
                                         formatTime(run.getSecondsPlayed()),
                                         Math.round(run.getDamageDealt()),
                                         Math.round(run.getDamageTaken()),
                                         run.getEmbersEarned()));
        build.setText(describeBuild(run));
        refreshShop();
        panel.setVisible(true);
    }

    /**
     * Hides the screen.
     */
    public void hide()
    {
        panel.setVisible(false);
    }

    // equipped abilities with their levels and evolutions, then passives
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

        text.append("Passives: ").append(passives.isEmpty() ? "none" : passives);

        return text.toString();
    }

    private void refreshShop()
    {
        final SaveData save;

        save = session.getSave();
        embers.setText("You have " + save.getEmbers() + " Embers.");
        shop.getChildren().clear();

        for(final Unlock unlock : UnlockCatalog.getAll())
        {
            final Label  description;
            final Button buy;
            final Region gap;
            final HBox   row;

            description = UiStyles.label(unlock.getName() + ": " + unlock.getDescription(), UiStyles.TEXT);
            gap         = new Region();
            HBox.setHgrow(gap, Priority.ALWAYS);

            if(save.isUnlocked(unlock.getId()))
            {
                buy = UiStyles.button("Owned", () -> { });
                buy.setDisable(true);
            }
            else
            {
                buy = UiStyles.button("Buy (" + unlock.getCost() + ")", () -> buy(unlock));
                buy.setDisable(save.getEmbers() < unlock.getCost());
            }

            buy.setPrefWidth(BUY_WIDTH);

            row = new HBox(SPACING, description, gap, buy);
            row.setAlignment(Pos.CENTER_LEFT);
            shop.getChildren().add(row);
        }
    }

    private void buy(final Unlock unlock)
    {
        session.purchase(unlock);
        refreshShop();
    }

    private static String formatTime(final double seconds)
    {
        final long wholeSeconds;

        wholeSeconds = (long) seconds;

        return String.format("%d:%02d", wholeSeconds / 60, wholeSeconds % 60);
    }
}
