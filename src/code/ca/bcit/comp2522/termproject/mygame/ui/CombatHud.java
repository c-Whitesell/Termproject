package ca.bcit.comp2522.termproject.mygame.ui;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import ca.bcit.comp2522.termproject.mygame.attacks.ActiveAttack;
import ca.bcit.comp2522.termproject.mygame.attacks.BossPhase;
import ca.bcit.comp2522.termproject.mygame.combat.Boss;
import ca.bcit.comp2522.termproject.mygame.combat.Cooldown;
import ca.bcit.comp2522.termproject.mygame.combat.EncounterState;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Health;
import ca.bcit.comp2522.termproject.mygame.combat.Player;
import ca.bcit.comp2522.termproject.mygame.combat.StatusEffect;
import ca.bcit.comp2522.termproject.mygame.combat.StatusEffects;
import ca.bcit.comp2522.termproject.mygame.combat.StatusType;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.progression.Ability;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityBar;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityType;

/**
 * The combat HUD, built from JavaFX nodes laid out in virtual coordinates:
 * - top:         boss name and phase, boss health bar (with a mark where each
 *                later phase starts) and a cast bar for what the boss is doing
 * - bottom-left: player status effects, health, shield and dodge readiness
 * - bottom:      the six-slot hotbar with cooldown sweeps
 * - centre:      the result once the fight is over
 *
 * Everything sits outside the arena circle, so it never hides a telegraph.
 * The HUD only reads the world; update() is called once per frame.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class CombatHud
{
    private static final double BOSS_BAR_WIDTH    = 520.0;
    private static final double BOSS_BAR_HEIGHT   = 12.0;
    private static final double BOSS_NAME_Y       = 4.0;
    private static final double BOSS_BAR_Y        = 28.0;
    private static final double CAST_Y            = 42.0;
    private static final double CAST_BAR_Y        = 64.0;
    private static final double CAST_BAR_WIDTH    = 260.0;
    private static final double CAST_BAR_HEIGHT   = 6.0;
    private static final double PHASE_MARK_WIDTH  = 2.0;
    private static final double STATUS_Y          = 576.0;
    private static final double STATUS_GAP        = 6.0;
    private static final double PANEL_X           = 28.0;
    private static final double HEALTH_TEXT_Y     = 606.0;
    private static final double HEALTH_BAR_Y      = 632.0;
    private static final double HEALTH_BAR_WIDTH  = 260.0;
    private static final double HEALTH_BAR_HEIGHT = 16.0;
    private static final double SHIELD_BAR_Y      = 650.0;
    private static final double SHIELD_BAR_HEIGHT = 6.0;
    private static final double DODGE_Y           = 664.0;
    private static final double SLOT_SIZE         = 52.0;
    private static final double SLOT_GAP          = 8.0;
    private static final double HOTBAR_Y          = 660.0;
    private static final double OUTCOME_Y         = 300.0;
    private static final Color  BAR_BACK_COLOR    = Color.web("#11141c");
    private static final Color  BAR_EDGE_COLOR    = Color.web("#55607a");
    private static final Color  BOSS_BAR_COLOR    = Color.web("#d0587a");
    private static final Color  HEALTH_BAR_COLOR  = Color.web("#5bd17a");
    private static final Color  SHIELD_BAR_COLOR  = Color.web("#80deea");
    private static final Color  CAST_BAR_COLOR    = Color.web("#ffb057");
    private static final Color  PHASE_MARK_COLOR  = Color.web("#ffffff", 0.8);
    private static final String STATUS_STYLE      =
        "-fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 2 6 2 6; " +
        "-fx-background-radius: 3; -fx-background-color: ";
    private static final String TEXT_STYLE        = "-fx-text-fill: #e6e9f0; -fx-font-size: 16px;";
    private static final String SMALL_TEXT_STYLE  = "-fx-text-fill: #aab3c5; -fx-font-size: 14px;";
    private static final String CAST_STYLE        = "-fx-text-fill: #ffb057; -fx-font-size: 15px;";
    private static final String OUTCOME_STYLE     =
        "-fx-text-fill: white; -fx-font-size: 34px; -fx-font-weight: bold; " +
        "-fx-background-color: rgba(0, 0, 0, 0.65); -fx-padding: 18 40 18 40;";

    private final Pane                   root;
    private final Label                  bossName;
    private final Rectangle              bossFill;
    private final Pane                   phaseMarks;
    private final Label                  castName;
    private final Rectangle              castBack;
    private final Rectangle              castFill;
    private final Map<StatusType, Label> statusLabels;
    private final Label                  healthText;
    private final Rectangle              healthFill;
    private final Rectangle              shieldFill;
    private final Label                  dodgeText;
    private final HotbarSlot[]           slots;
    private final Label                  outcome;
    private final double                 bossBarX;
    private Boss                         shownBoss;

    /**
     * Builds the HUD.
     */
    public CombatHud()
    {
        final double castBarX;
        final double hotbarX;

        root      = new Pane();
        bossBarX  = (GameConfig.VIRTUAL_WIDTH - BOSS_BAR_WIDTH) / 2.0;
        castBarX  = (GameConfig.VIRTUAL_WIDTH - CAST_BAR_WIDTH) / 2.0;
        shownBoss = null;

        bossName   = centredLabel(TEXT_STYLE, BOSS_NAME_Y);
        bossFill   = addBar(bossBarX, BOSS_BAR_Y, BOSS_BAR_WIDTH, BOSS_BAR_HEIGHT, BOSS_BAR_COLOR);
        phaseMarks = new Pane();
        root.getChildren().add(phaseMarks);
        castName   = centredLabel(CAST_STYLE, CAST_Y);
        castBack   = new Rectangle(castBarX, CAST_BAR_Y, CAST_BAR_WIDTH, CAST_BAR_HEIGHT);
        castBack.setFill(BAR_BACK_COLOR);
        castFill   = new Rectangle(castBarX, CAST_BAR_Y, 0.0, CAST_BAR_HEIGHT);
        castFill.setFill(CAST_BAR_COLOR);
        root.getChildren().addAll(castBack, castFill);

        statusLabels = buildStatusRow();

        healthText = addLabel(SMALL_TEXT_STYLE, PANEL_X, HEALTH_TEXT_Y);
        healthFill = addBar(PANEL_X, HEALTH_BAR_Y, HEALTH_BAR_WIDTH, HEALTH_BAR_HEIGHT, HEALTH_BAR_COLOR);
        shieldFill = new Rectangle(PANEL_X, SHIELD_BAR_Y, 0.0, SHIELD_BAR_HEIGHT);
        shieldFill.setFill(SHIELD_BAR_COLOR);
        root.getChildren().add(shieldFill);
        dodgeText = addLabel(SMALL_TEXT_STYLE, PANEL_X, DODGE_Y);

        slots   = new HotbarSlot[AbilityBar.NUM_SLOTS];
        hotbarX = (GameConfig.VIRTUAL_WIDTH - (AbilityBar.NUM_SLOTS * (SLOT_SIZE + SLOT_GAP) - SLOT_GAP)) / 2.0;

        for(int i = 0; i < AbilityBar.NUM_SLOTS; i++)
        {
            slots[i] = new HotbarSlot(i + 1);
            slots[i].getNode().relocate(hotbarX + i * (SLOT_SIZE + SLOT_GAP), HOTBAR_Y);
            root.getChildren().add(slots[i].getNode());
        }

        outcome = centredLabel(OUTCOME_STYLE, OUTCOME_Y);
        outcome.setVisible(false);
    }

    /**
     * @return the node to add to the HUD layer
     */
    public Pane getNode()
    {
        return root;
    }

    /**
     * Refreshes every part of the HUD from the world.
     *
     * @param world the world to show
     */
    public void update(final GameWorld world)
    {
        updateBoss(world);
        updatePlayer(world.getPlayer());
        updateHotbar(world.getPlayer().getAbilities());
        updateOutcome(world);
    }

    private void updateBoss(final GameWorld world)
    {
        final Boss boss;

        boss = world.getBoss();

        if(boss != shownBoss)
        {
            /* a new fight has started: mark where its phases begin */
            shownBoss = boss;
            buildPhaseMarks(boss);
        }

        bossName.setText(describeBoss(boss, world.getAttempt()));

        bossFill.setWidth(BOSS_BAR_WIDTH * boss.getHealth().getFraction());
        updateCastBar(boss, world.getAttacks());
    }

    /* e.g. "Astral Arbiter  ·  Phase 2 of 2  ·  Milestone, attempt 3" */
    private static String describeBoss(final Boss boss,
                                       final int  attempt)
    {
        final StringBuilder text;

        text = new StringBuilder(boss.getName());

        if(boss.getPhaseCount() > 1)
        {
            text.append("  \u00b7  Phase ").append(boss.getPhaseNumber())
                .append(" of ").append(boss.getPhaseCount());
        }

        if(boss.getDefinition().isMilestone())
        {
            text.append("  \u00b7  Milestone, attempt ").append(attempt);
        }

        return text.toString();
    }

    private void buildPhaseMarks(final Boss boss)
    {
        final List<BossPhase> phases;

        phases = boss.getDefinition().getPhases();
        phaseMarks.getChildren().clear();

        for(int i = 1; i < phases.size(); i++)
        {
            final Rectangle mark;

            mark = new Rectangle(bossBarX + BOSS_BAR_WIDTH * phases.get(i).getHealthThreshold(),
                                 BOSS_BAR_Y, PHASE_MARK_WIDTH, BOSS_BAR_HEIGHT);
            mark.setFill(PHASE_MARK_COLOR);
            phaseMarks.getChildren().add(mark);
        }
    }

    /*
     * Shows what the boss is doing: its phase transition, or the names of
     * every attack it is casting (e.g. "Flame Ring + Ember Burst"), with the
     * wind-up of the first one as the bar. Hidden while the boss is idle.
     */
    private void updateCastBar(final Boss               boss,
                               final List<ActiveAttack> attacks)
    {
        final double progress;

        if(boss.isTransitioning())
        {
            castName.setText(boss.getCurrentPhase().getName());
            progress = boss.getTransitionProgress();
        }
        else if(!attacks.isEmpty())
        {
            castName.setText(attacks.stream()
                                    .map(attack -> attack.getDefinition().getName())
                                    .collect(Collectors.joining(" + ")));
            progress = attacks.get(0).getProgress();
        }
        else
        {
            castName.setText("");
            progress = -1.0;
        }

        castBack.setVisible(progress >= 0.0);
        castFill.setVisible(progress >= 0.0);
        castFill.setWidth(CAST_BAR_WIDTH * Math.max(0.0, progress));
    }

    /* one label per kind of status effect, shown only while that effect is active */
    private Map<StatusType, Label> buildStatusRow()
    {
        final Map<StatusType, Label> labels;
        final HBox                   row;

        labels = new EnumMap<>(StatusType.class);
        row    = new HBox(STATUS_GAP);
        row.relocate(PANEL_X, STATUS_Y);

        for(final StatusType type : StatusType.values())
        {
            final Label label;

            label = new Label();
            label.setStyle(STATUS_STYLE + statusColor(type) + ";");
            label.setVisible(false);
            label.setManaged(false);

            labels.put(type, label);
            row.getChildren().add(label);
        }

        root.getChildren().add(row);

        return labels;
    }

    private static String statusColor(final StatusType type)
    {
        switch(type)
        {
            case BURN:
                return "#c75a1a";

            case VULNERABLE:
                return "#a83250";

            default:
                return "#3a6fb0";
        }
    }

    private void updateStatusRow(final StatusEffects effects)
    {
        for(final Label label : statusLabels.values())
        {
            label.setVisible(false);
            label.setManaged(false);
        }

        for(final StatusEffect effect : effects.getAll())
        {
            final Label label;

            label = statusLabels.get(effect.getType());
            label.setText(String.format("%s %.0fs", effect.getType().getLabel(),
                                        Math.ceil(effect.getSecondsLeft())));
            label.setVisible(true);
            label.setManaged(true);
        }
    }

    private void updatePlayer(final Player player)
    {
        final Health   health;
        final Cooldown dodge;

        health = player.getHealth();
        dodge  = player.getDodgeCooldown();

        updateStatusRow(player.getStatusEffects());

        healthText.setText(String.format("HP %d / %d",
                                         Math.round(health.getCurrent()),
                                         Math.round(health.getMaximum())));
        healthFill.setWidth(HEALTH_BAR_WIDTH * health.getFraction());
        shieldFill.setWidth(HEALTH_BAR_WIDTH * Math.min(1.0, player.getShield() / health.getMaximum()));

        if(dodge.isReady())
        {
            dodgeText.setText("Dodge: ready");
        }
        else
        {
            dodgeText.setText(String.format("Dodge: %.1fs", dodge.getRemaining()));
        }
    }

    private void updateHotbar(final AbilityBar abilities)
    {
        for(int i = 0; i < AbilityBar.NUM_SLOTS; i++)
        {
            slots[i].update(abilities.getAbility(i), abilities.getGlobalCooldown(),
                            abilities.isNextInCombo(abilities.getAbility(i)));
        }
    }

    private void updateOutcome(final GameWorld world)
    {
        final EncounterState state;
        final String         stats;

        state = world.getState();

        if(state == EncounterState.IN_PROGRESS)
        {
            outcome.setVisible(false);
            return;
        }

        stats = String.format("Time %s  \u00b7  Damage dealt %d  \u00b7  Damage taken %d",
                              formatTime(world.getElapsedSeconds()),
                              Math.round(world.getDamageDealt()),
                              Math.round(world.getDamageTaken()));

        if(state == EncounterState.BOSS_DEFEATED)
        {
            outcome.setText("VICTORY\n" + stats);
        }
        else if(world.getBoss().getDefinition().isMilestone())
        {
            outcome.setText(String.format("DEFEATED\n%s was at %d%% health\n" +
                                          "Milestone: the fight restarts and your build is kept",
                                          world.getBoss().getName(),
                                          Math.round(world.getBoss().getHealth().getFraction() * 100.0)));
        }
        else
        {
            outcome.setText(String.format("DEFEATED\n%s was at %d%% health\n%s",
                                          world.getBoss().getName(),
                                          Math.round(world.getBoss().getHealth().getFraction() * 100.0),
                                          stats));
        }

        outcome.setVisible(true);
    }

    /* e.g. 72.4 seconds becomes "1:12" */
    private static String formatTime(final double seconds)
    {
        final long wholeSeconds;

        wholeSeconds = (long) seconds;

        return String.format("%d:%02d", wholeSeconds / 60, wholeSeconds % 60);
    }

    private Label addLabel(final String style,
                           final double x,
                           final double y)
    {
        final Label label;

        label = new Label();
        label.setStyle(style);
        label.relocate(x, y);
        root.getChildren().add(label);

        return label;
    }

    /* a label as wide as the screen with its text centred */
    private Label centredLabel(final String style,
                               final double y)
    {
        final Label label;

        label = addLabel(style, 0.0, y);
        label.setPrefWidth(GameConfig.VIRTUAL_WIDTH);
        label.setAlignment(Pos.CENTER);
        label.setStyle(style + " -fx-text-alignment: center;");

        return label;
    }

    /* adds a bar's dark background and returns its coloured fill */
    private Rectangle addBar(final double x,
                             final double y,
                             final double width,
                             final double height,
                             final Color  color)
    {
        final Rectangle back;
        final Rectangle fill;

        back = new Rectangle(x, y, width, height);
        back.setFill(BAR_BACK_COLOR);
        back.setStroke(BAR_EDGE_COLOR);

        fill = new Rectangle(x, y, width, height);
        fill.setFill(color);

        root.getChildren().addAll(back, fill);

        return fill;
    }

    /*
     * One hotbar slot: its key number, the ability's short name, and a dark
     * cover that shrinks as the cooldown runs out. GCD abilities show the
     * shared global cooldown; oGCD abilities show their own. A nested class
     * because it is only used by the HUD.
     */
    private static class HotbarSlot
    {
        private static final Color  SLOT_COLOR      = Color.web("#1e2433");
        private static final Color  GCD_EDGE_COLOR  = Color.web("#4fc3f7");
        private static final Color  OGCD_EDGE_COLOR = Color.web("#ffd166");
        private static final Color  EMPTY_EDGE      = Color.web("#3a4256");
        private static final Color  COMBO_EDGE      = Color.web("#ffe066");
        private static final double EDGE_WIDTH      = 2.0;
        private static final double COMBO_WIDTH     = 4.0;
        private static final Color  COVER_COLOR     = Color.web("#000000", 0.6);
        private static final String NAME_STYLE      = "-fx-text-fill: #e6e9f0; -fx-font-size: 12px;";
        private static final String KEY_STYLE       = "-fx-text-fill: #8d97ad; -fx-font-size: 11px;";
        private static final String TIMER_STYLE     =
            "-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;";
        private static final double KEY_INSET       = 3.0;
        private static final double TIMER_Y         = 12.0;
        private static final double NAME_Y          = 32.0;

        private final Pane      node;
        private final Rectangle background;
        private final Rectangle cover;
        private final Label     name;
        private final Label     timer;

        HotbarSlot(final int keyNumber)
        {
            final Label key;

            background = new Rectangle(SLOT_SIZE, SLOT_SIZE, SLOT_COLOR);
            background.setStrokeWidth(EDGE_WIDTH);

            cover = new Rectangle(SLOT_SIZE, 0.0, COVER_COLOR);

            name = new Label();
            name.setStyle(NAME_STYLE);
            name.setPrefWidth(SLOT_SIZE);
            name.setAlignment(Pos.CENTER);
            name.relocate(0.0, NAME_Y);

            timer = new Label();
            timer.setStyle(TIMER_STYLE);
            timer.setPrefWidth(SLOT_SIZE);
            timer.setAlignment(Pos.CENTER);
            timer.relocate(0.0, TIMER_Y);

            key = new Label(String.valueOf(keyNumber));
            key.setStyle(KEY_STYLE);
            key.relocate(KEY_INSET, 0.0);

            node = new Pane(background, name, cover, timer, key);
        }

        Pane getNode()
        {
            return node;
        }

        /* the next ability in a combo gets a thick gold border */
        void update(final Ability  ability,
                    final Cooldown globalCooldown,
                    final boolean  nextInCombo)
        {
            final Cooldown cooldown;

            if(ability == null)
            {
                background.setStroke(EMPTY_EDGE);
                name.setText("");
                showCooldown(0.0, 0.0);
                return;
            }

            if(ability.getType() == AbilityType.GCD)
            {
                background.setStroke(GCD_EDGE_COLOR);
                cooldown = globalCooldown;
            }
            else
            {
                background.setStroke(OGCD_EDGE_COLOR);
                cooldown = ability.getCooldown();
            }

            if(nextInCombo)
            {
                background.setStroke(COMBO_EDGE);
                background.setStrokeWidth(COMBO_WIDTH);
            }
            else
            {
                background.setStrokeWidth(EDGE_WIDTH);
            }

            name.setText(ability.getShortName());
            showCooldown(cooldown.getFractionRemaining(), cooldown.getRemaining());
        }

        /* the cover shrinks from the top, so the slot "fills back in" from the top down */
        private void showCooldown(final double fraction,
                                  final double secondsLeft)
        {
            cover.setHeight(SLOT_SIZE * fraction);
            cover.setY(SLOT_SIZE * (1.0 - fraction));

            if(secondsLeft > 0.0)
            {
                timer.setText(String.format("%.1f", secondsLeft));
            }
            else
            {
                timer.setText("");
            }
        }
    }
}
