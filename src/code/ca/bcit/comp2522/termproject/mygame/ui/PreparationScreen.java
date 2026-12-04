package ca.bcit.comp2522.termproject.mygame.ui;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import ca.bcit.comp2522.termproject.mygame.engine.GameSession;
import ca.bcit.comp2522.termproject.mygame.progression.Ability;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityBar;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityLibrary;
import ca.bcit.comp2522.termproject.mygame.progression.Passive;
import ca.bcit.comp2522.termproject.mygame.progression.PassiveLibrary;

/**
 * Set up a run before it starts: choose which unlocked abilities go in the
 * six slots (the standard loadout is filled in already), pick an optional
 * starting bonus, review the choices and start.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class PreparationScreen extends MenuScreen
{
    private static final double PANEL_WIDTH = 960.0;
    private static final double PANEL_Y     = 40.0;
    private static final double SLOT_WIDTH  = 145.0;
    private static final double BONUS_WIDTH = 420.0;
    private static final double SPACING     = 5.0;
    private static final String EMPTY_SLOT  = "(empty)";
    private static final String NO_BONUS    = "No starting bonus";

    private final GameSession            session;
    private final List<ComboBox<String>> slotBoxes;
    private final List<String>           choiceIds;
    private final ComboBox<String>       bonusBox;
    private final List<Passive>          bonuses;
    private final VBox                   review;
    private final Button                 startButton;
    private boolean                      refreshing;

    /**
     * Builds the screen, hidden.
     *
     * @param session the session the screen belongs to
     * @throws IllegalArgumentException if session is null
     */
    public PreparationScreen(final GameSession session)
    {
        super(PANEL_WIDTH, PANEL_Y);

        final HBox slotRow;

        if(session == null)
        {
            throw new IllegalArgumentException("The session must not be null");
        }

        this.session     = session;
        this.slotBoxes   = new ArrayList<>();
        this.choiceIds   = new ArrayList<>();
        this.bonusBox    = new ComboBox<>();
        this.bonuses     = PassiveLibrary.getStartingBonuses();
        this.review      = new VBox(2.0);
        this.startButton = UiStyles.button("Start the run", this::start);
        this.refreshing  = false;

        slotRow = new HBox(SPACING);

        for(int slot = 0; slot < AbilityBar.NUM_SLOTS; slot++)
        {
            slotRow.getChildren().add(buildSlotBox(slot));
        }

        bonusBox.getItems().add(NO_BONUS);

        for(final Passive bonus : bonuses)
        {
            bonusBox.getItems().add(bonus.getName() + ": " + bonus.getDescription());
        }

        bonusBox.setPrefWidth(BONUS_WIDTH);
        bonusBox.setFocusTraversable(false);
        bonusBox.getSelectionModel().select(0);

        getPanel().getChildren().addAll(UiStyles.label("Prepare your run", UiStyles.TITLE),
                                        UiStyles.label("Starting loadout (keys 1-6)", UiStyles.HEADING),
                                        slotRow,
                                        review,
                                        UiStyles.label("Starting bonus", UiStyles.HEADING),
                                        bonusBox,
                                        new HBox(SPACING * 2.0, startButton,
                                                 UiStyles.button("Back", session::openMainMenu)));
    }

    @Override
    protected void refresh()
    {
        final List<String> standard;
        final List<String> names;

        refreshing = true;
        standard   = AbilityLibrary.getStartingLoadout();
        names      = new ArrayList<>();

        choiceIds.clear();
        choiceIds.addAll(session.getUnlockedAbilityIds());
        names.add(EMPTY_SLOT);

        for(final String id : choiceIds)
        {
            names.add(AbilityLibrary.create(id).getName());
        }

        for(int slot = 0; slot < AbilityBar.NUM_SLOTS; slot++)
        {
            final ComboBox<String> box;

            box = slotBoxes.get(slot);
            box.getItems().setAll(names);

            if(slot < standard.size())
            {
                box.getSelectionModel().select(choiceIds.indexOf(standard.get(slot)) + 1);
            }
            else
            {
                box.getSelectionModel().select(0);
            }
        }

        refreshing = false;
        updateReview();
    }

    private ComboBox<String> buildSlotBox(final int slot)
    {
        final ComboBox<String> box;

        box = new ComboBox<>();
        box.setPrefWidth(SLOT_WIDTH);
        box.setFocusTraversable(false);
        box.setOnAction(event -> slotChanged(slot));
        slotBoxes.add(box);

        return box;
    }

    /* an ability can only be in one slot, so choosing it empties any other slot holding it */
    private void slotChanged(final int slot)
    {
        final int chosen;

        if(refreshing)
        {
            return;
        }

        refreshing = true;
        chosen     = slotBoxes.get(slot).getSelectionModel().getSelectedIndex();

        for(int other = 0; other < AbilityBar.NUM_SLOTS; other++)
        {
            if(other != slot && chosen > 0 && slotBoxes.get(other).getSelectionModel().getSelectedIndex() == chosen)
            {
                slotBoxes.get(other).getSelectionModel().select(0);
            }
        }

        refreshing = false;
        updateReview();
    }

    /* one line per chosen ability, e.g. "1. Arcane Bolt (GCD, Damage): Fires a projectile for 30 damage." */
    private void updateReview()
    {
        final List<String> loadout;

        loadout = chosenLoadout();
        review.getChildren().clear();

        for(int slot = 0; slot < loadout.size(); slot++)
        {
            if(loadout.get(slot) != null)
            {
                final Ability ability;
                final Label   line;

                ability = AbilityLibrary.create(loadout.get(slot));
                line    = UiStyles.label(String.format("%d. %s (%s, %s): %s", slot + 1, ability.getName(),
                                                       ability.getType(), ability.getCategory().getLabel(),
                                                       ability.describe() + ability.describeCombo()),
                                                       UiStyles.SMALL);
                review.getChildren().add(line);
            }
        }

        if(review.getChildren().isEmpty())
        {
            review.getChildren().add(UiStyles.label("Choose at least one ability.", UiStyles.SMALL));
        }

        startButton.setDisable(loadout.stream().allMatch(id -> id == null));
    }

    /* the chosen ability id for each slot, or null for an empty slot */
    private List<String> chosenLoadout()
    {
        final List<String> loadout;

        loadout = new ArrayList<>();

        for(final ComboBox<String> box : slotBoxes)
        {
            final int index;

            index = box.getSelectionModel().getSelectedIndex();

            if(index <= 0)
            {
                loadout.add(null);
            }
            else
            {
                loadout.add(choiceIds.get(index - 1));
            }
        }

        return loadout;
    }

    private void start()
    {
        final int     bonusIndex;
        final Passive bonus;

        bonusIndex = bonusBox.getSelectionModel().getSelectedIndex();

        if(bonusIndex <= 0)
        {
            bonus = null;
        }
        else
        {
            bonus = bonuses.get(bonusIndex - 1);
        }

        session.startRun(chosenLoadout(), bonus);
    }
}
