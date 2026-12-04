package ca.bcit.comp2522.termproject.mygame.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import ca.bcit.comp2522.termproject.mygame.engine.GameSession;
import ca.bcit.comp2522.termproject.mygame.progression.SaveData;
import ca.bcit.comp2522.termproject.mygame.progression.Unlock;
import ca.bcit.comp2522.termproject.mygame.progression.UnlockCatalog;

/**
 * The permanent unlock shop: spend Embers on new options for future runs.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class UnlocksScreen extends MenuScreen
{
    private static final double PANEL_WIDTH = 760.0;
    private static final double PANEL_Y     = 120.0;
    private static final double BUY_WIDTH   = 130.0;
    private static final double SPACING     = 8.0;

    private final GameSession session;
    private final Label       embers;
    private final VBox        rows;

    /**
     * Builds the screen, hidden.
     *
     * @param session the session the screen belongs to
     * @throws IllegalArgumentException if session is null
     */
    public UnlocksScreen(final GameSession session)
    {
        super(PANEL_WIDTH, PANEL_Y);

        if(session == null)
        {
            throw new IllegalArgumentException("The session must not be null");
        }

        this.session = session;
        this.embers  = UiStyles.label("", UiStyles.TEXT);
        this.rows    = new VBox(SPACING);

        getPanel().getChildren().addAll(UiStyles.label("Unlocks", UiStyles.TITLE),
                                        UiStyles.label("Unlocks last for every future run. " +
                                                       "Earn Embers by defeating bosses.", UiStyles.SMALL),
                                        embers,
                                        rows,
                                        UiStyles.button("Back", session::openMainMenu));
    }

    @Override
    protected void refresh()
    {
        final SaveData save;

        save = session.getSave();
        embers.setText("You have " + save.getEmbers() + " Embers.");
        rows.getChildren().clear();

        for(final Unlock unlock : UnlockCatalog.getAll())
        {
            rows.getChildren().add(buildRow(unlock, save));
        }
    }

    private HBox buildRow(final Unlock   unlock,
                          final SaveData save)
    {
        final Button buy;
        final Region gap;
        final HBox   row;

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
        gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        row = new HBox(SPACING,
                       UiStyles.label(unlock.getName() + ": " + unlock.getDescription(), UiStyles.TEXT),
                       gap,
                       buy);
        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private void buy(final Unlock unlock)
    {
        session.purchase(unlock);
        refresh();
    }
}
