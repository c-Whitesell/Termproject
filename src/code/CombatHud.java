import java.util.stream.Collectors;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * The combat HUD, built from JavaFX nodes laid out in virtual coordinates:
 * - top:         boss name, boss health bar and the name of the attack it is casting
 * - bottom-left: player health, shield and dodge readiness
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
    private static final String TEXT_STYLE        = "-fx-text-fill: #e6e9f0; -fx-font-size: 16px;";
    private static final String SMALL_TEXT_STYLE  = "-fx-text-fill: #aab3c5; -fx-font-size: 14px;";
    private static final String CAST_STYLE        = "-fx-text-fill: #ffb057; -fx-font-size: 15px;";
    private static final String OUTCOME_STYLE     =
        "-fx-text-fill: white; -fx-font-size: 34px; -fx-font-weight: bold; " +
        "-fx-background-color: rgba(0, 0, 0, 0.65); -fx-padding: 18 40 18 40;";

    private final Pane         root;
    private final Label        bossName;
    private final Rectangle    bossFill;
    private final Label        castName;
    private final Label        healthText;
    private final Rectangle    healthFill;
    private final Rectangle    shieldFill;
    private final Label        dodgeText;
    private final HotbarSlot[] slots;
    private final Label        outcome;

    /**
     * Builds the HUD.
     */
    public CombatHud()
    {
        final double bossBarX;
        final double hotbarX;

        root     = new Pane();
        bossBarX = (GameConfig.VIRTUAL_WIDTH - BOSS_BAR_WIDTH) / 2.0;

        bossName = centredLabel(TEXT_STYLE, BOSS_NAME_Y);
        bossFill = addBar(bossBarX, BOSS_BAR_Y, BOSS_BAR_WIDTH, BOSS_BAR_HEIGHT, BOSS_BAR_COLOR);
        castName = centredLabel(CAST_STYLE, CAST_Y);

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
        updateOutcome(world.getState());
    }

    // the names of every attack being cast, e.g. "Seeking Orb + Ring of Ruin"
    private void updateBoss(final GameWorld world)
    {
        final Boss boss;

        boss = world.getBoss();

        bossName.setText(boss.getName());
        bossFill.setWidth(BOSS_BAR_WIDTH * boss.getHealth().getFraction());
        castName.setText(world.getAttacks()
                              .stream()
                              .map(attack -> attack.getDefinition().getName())
                              .collect(Collectors.joining(" + ")));
    }

    private void updatePlayer(final Player player)
    {
        final Health   health;
        final Cooldown dodge;

        health = player.getHealth();
        dodge  = player.getDodgeCooldown();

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
            slots[i].update(abilities.getAbility(i), abilities.getGlobalCooldown());
        }
    }

    private void updateOutcome(final EncounterState state)
    {
        if(state == EncounterState.IN_PROGRESS)
        {
            outcome.setVisible(false);
            return;
        }

        if(state == EncounterState.BOSS_DEFEATED)
        {
            outcome.setText("VICTORY\nPress Enter to fight again");
        }
        else
        {
            outcome.setText("DEFEATED\nPress Enter to try again");
        }

        outcome.setVisible(true);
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

    // a label as wide as the screen with its text centred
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

    // adds a bar's dark background and returns its coloured fill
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
            background.setStrokeWidth(2.0);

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

        void update(final Ability  ability,
                    final Cooldown globalCooldown)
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

            name.setText(ability.getShortName());
            showCooldown(cooldown.getFractionRemaining(), cooldown.getRemaining());
        }

        // the cover shrinks from the top, so the slot "fills back in" from the top down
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
