package ca.bcit.comp2522.termproject.mygame.ui;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import ca.bcit.comp2522.termproject.mygame.attacks.BossDefinition;
import ca.bcit.comp2522.termproject.mygame.engine.GameSession;
import ca.bcit.comp2522.termproject.mygame.progression.Ability;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityBar;
import ca.bcit.comp2522.termproject.mygame.progression.Reward;
import ca.bcit.comp2522.termproject.mygame.progression.RunState;
import ca.bcit.comp2522.termproject.mygame.progression.SynergyGuide;

/**
 * The screen between two bosses, kept to one page:
 * 1. what was earned and how much health was recovered
 * 2. three reward cards (pick one), with a limited number of rerolls
 * 3. the six-slot loadout and a (scrolling) list of owned abilities
 * 4. the build's synergies, next to the next boss and a hint about it
 * 5. a Continue button, enabled once a reward has been picked
 *
 * The screen only shows the run and passes the player's choices to
 * RunState and GameSession; it holds no game rules of its own.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class IntermissionScreen extends MenuScreen
{
    private static final double PANEL_WIDTH  = 960.0;
    private static final double PANEL_Y      = 12.0;
    private static final double OWNED_HEIGHT = 96.0;
    private static final double COLUMN_WIDTH = 440.0;
    private static final String CLEAR_STYLE  = "-fx-background: transparent; -fx-background-color: transparent;";
    private static final double CARD_WIDTH   = 280.0;
    private static final double CARD_HEIGHT  = 120.0;
    private static final double SPACING      = 10.0;
    private static final double SLOT_WIDTH   = 145.0;
    private static final String EMPTY_SLOT   = "(empty)";

    private final GameSession            session;
    private final Label                  title;
    private final Label                  earned;
    private final HBox                   rewardRow;
    private final Button                 rerollButton;
    private final HBox                   loadoutRow;
    private final VBox                   ownedList;
    private final Label                  synergies;
    private final Label                  nextBoss;
    private final Button                 continueButton;
    private final List<ComboBox<String>> slotBoxes;
    private boolean                      refreshing;
    private boolean                      rewardTaken;
    private String                       defeatedName;
    private String                       earnedText;
    private BossDefinition               upcoming;

    /**
     * Builds the screen, hidden.
     *
     * @param session the session the screen belongs to
     * @throws IllegalArgumentException if session is null
     */
    public IntermissionScreen(final GameSession session)
    {
        super(PANEL_WIDTH, PANEL_Y);

        final ScrollPane ownedScroll;
        final VBox       synergyColumn;
        final VBox       bossColumn;

        if(session == null)
        {
            throw new IllegalArgumentException("The session must not be null");
        }

        this.session     = session;
        this.slotBoxes   = new ArrayList<>();
        this.refreshing  = false;
        this.rewardTaken = false;

        title          = UiStyles.label("", UiStyles.TITLE);
        earned         = UiStyles.label("", UiStyles.TEXT);
        rewardRow      = new HBox(SPACING);
        rerollButton   = UiStyles.button("", this::reroll);
        loadoutRow     = new HBox(SPACING / 2.0);
        ownedList      = new VBox(2.0);
        synergies      = UiStyles.label("", UiStyles.SMALL);
        nextBoss       = UiStyles.label("", UiStyles.TEXT);
        continueButton = UiStyles.button("Continue", session::continueToNextBoss);

        for(int slot = 0; slot < AbilityBar.NUM_SLOTS; slot++)
        {
            loadoutRow.getChildren().add(buildSlotBox(slot));
        }

        /* a long list of owned abilities scrolls instead of pushing the panel off screen */
        ownedScroll = new ScrollPane(ownedList);
        ownedScroll.setPrefViewportHeight(OWNED_HEIGHT);
        ownedScroll.setFitToWidth(true);
        ownedScroll.setFocusTraversable(false);
        ownedScroll.setStyle(CLEAR_STYLE);

        synergies.setPrefWidth(COLUMN_WIDTH);
        nextBoss.setPrefWidth(COLUMN_WIDTH);
        synergyColumn = new VBox(4.0, UiStyles.label("Synergies", UiStyles.HEADING), synergies);
        bossColumn    = new VBox(4.0, UiStyles.label("Next boss", UiStyles.HEADING), nextBoss);

        getPanel().getChildren().addAll(title,
                                        earned,
                                        UiStyles.label("Choose a reward", UiStyles.HEADING),
                                        rewardRow,
                                        rerollButton,
                                        UiStyles.label("Loadout (keys 1-6)", UiStyles.HEADING),
                                        loadoutRow,
                                        ownedScroll,
                                        new HBox(SPACING * 2.0, synergyColumn, bossColumn),
                                        continueButton);
    }

    /**
     * Shows the screen for the run's latest victory.
     *
     * @param defeated   the boss just defeated
     * @param earnedInfo what the victory earned, e.g. "+30 Embers"
     * @param next       the next boss
     */
    public void show(final String         defeated,
                     final String         earnedInfo,
                     final BossDefinition next)
    {
        this.defeatedName = defeated;
        this.earnedText   = earnedInfo;
        this.upcoming     = next;

        show();
    }

    /* fills in the victory, new reward choices, the loadout and the next boss */
    @Override
    protected void refresh()
    {
        final RunState run;

        run         = session.getRun();
        rewardTaken = false;

        title.setText(defeatedName + " defeated!");
        earned.setText(String.format("%s.  You recover %d health (%d / %d).",
                                     earnedText,
                                     Math.round(run.getLastHealing()),
                                     Math.round(run.getPlayerHealth()),
                                     Math.round(run.getMaxHealth())));
        nextBoss.setText(upcoming.getName() + ": " + upcoming.getDescription());

        showRewards(session.rollRewards());
        refreshLoadout();
    }

    private void reroll()
    {
        session.getRun().useReroll();
        showRewards(session.rollRewards());
    }

    private void showRewards(final List<Reward> rewards)
    {
        final int rerolls;

        rewardRow.getChildren().clear();

        for(final Reward reward : rewards)
        {
            rewardRow.getChildren().add(buildCard(reward));
        }

        rerolls = session.getRun().getRerollsLeft();
        rerollButton.setText("Reroll (" + rerolls + " left)");
        rerollButton.setDisable(rerolls <= 0 || rewardTaken);
        /* with nothing to offer, the player may simply continue */
        continueButton.setDisable(!rewards.isEmpty() && !rewardTaken);
    }

    private Button buildCard(final Reward reward)
    {
        final Button card;
        final VBox   content;

        content = new VBox(4.0,
                           UiStyles.label(reward.getTitle(), UiStyles.TEXT + " -fx-font-weight: bold;"),
                           UiStyles.label(reward.getKind(), UiStyles.SMALL),
                           UiStyles.label(reward.getDescription(), UiStyles.SMALL));
        content.setAlignment(Pos.TOP_LEFT);

        card = new Button();
        card.setGraphic(content);
        card.setStyle(UiStyles.CARD);
        card.setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        card.setAlignment(Pos.TOP_LEFT);
        card.setFocusTraversable(false);
        card.setOnAction(event -> takeReward(reward, card));

        return card;
    }

    private void takeReward(final Reward reward,
                            final Button card)
    {
        if(rewardTaken)
        {
            return;
        }

        rewardTaken = true;
        reward.applyTo(session.getRun());

        for(final Node other : rewardRow.getChildren())
        {
            other.setDisable(other != card);
        }

        card.setStyle(UiStyles.CARD_CHOSEN);
        card.setOnAction(null);
        rerollButton.setDisable(true);
        continueButton.setDisable(false);

        refreshLoadout();
    }

    private ComboBox<String> buildSlotBox(final int slot)
    {
        final ComboBox<String> box;

        box = new ComboBox<>();
        box.setPrefWidth(SLOT_WIDTH);
        box.setFocusTraversable(false);
        box.setOnAction(event -> changeSlot(slot, box.getSelectionModel().getSelectedIndex()));
        slotBoxes.add(box);

        return box;
    }

    /* index 0 is "(empty)"; index i is the (i - 1)th owned ability */
    private void changeSlot(final int slot,
                            final int index)
    {
        final List<Ability> owned;

        if(refreshing || index < 0)
        {
            return;
        }

        owned = session.getRun().getOwnedAbilities();

        if(index == 0)
        {
            session.getRun().equip(slot, null);
        }
        else
        {
            session.getRun().equip(slot, owned.get(index - 1));
        }

        refreshLoadout();
    }

    /*
     * Rebuilds the slot choices and the owned-ability list from the run.
     * The refreshing flag stops the slot boxes' own change events from
     * firing while their values are being set here.
     */
    private void refreshLoadout()
    {
        final RunState      run;
        final List<Ability> owned;
        final List<String>  names;

        refreshing = true;
        run        = session.getRun();
        owned      = run.getOwnedAbilities();
        names      = new ArrayList<>();
        names.add(EMPTY_SLOT);

        for(final Ability ability : owned)
        {
            names.add(ability.getDisplayName());
        }

        for(int slot = 0; slot < AbilityBar.NUM_SLOTS; slot++)
        {
            final ComboBox<String> box;
            final Ability          equipped;

            box      = slotBoxes.get(slot);
            equipped = run.getLoadout().getAbility(slot);

            box.getItems().setAll(names);

            if(equipped == null)
            {
                box.getSelectionModel().select(0);
            }
            else
            {
                box.getSelectionModel().select(owned.indexOf(equipped) + 1);
            }
        }

        ownedList.getChildren().clear();

        for(final Ability ability : owned)
        {
            ownedList.getChildren().add(UiStyles.label(describeOwned(ability, run), UiStyles.SMALL));
        }

        synergies.setText(describeSynergies(run));

        refreshing = false;
    }

    /* the build's synergies, or a pointer to where they come from */
    private static String describeSynergies(final RunState run)
    {
        final List<String> lines;

        lines = SynergyGuide.describe(run);

        if(lines.isEmpty())
        {
            return "None yet. Synergy passives (marked \"Synergy\" on reward cards) make your abilities " +
                   "set each other off. Combo: Arcane Bolt, then Piercing Lance, then Cleave or Flame Wave.";
        }

        return String.join("\n", lines);
    }

    /* e.g. "Arcane Bolt   Lv 2   GCD, Damage   (slot 1)   Fires a projectile for 38 damage." */
    private static String describeOwned(final Ability  ability,
                                        final RunState run)
    {
        final int    slot;
        final String where;

        slot = run.getLoadout().findSlot(ability);

        if(slot >= 0)
        {
            where = "slot " + (slot + 1);
        }
        else
        {
            where = "not equipped";
        }

        return String.format("%s   Lv %d   %s, %s   (%s)   %s",
                             ability.getDisplayName(), ability.getLevel(), ability.getType(),
                             ability.getCategory().getLabel(), where, ability.describe() + ability.describeCombo());
    }
}
