package ca.bcit.comp2522.termproject.mygame.graphics;

import java.util.List;
import java.util.Map;
import java.util.Random;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import ca.bcit.comp2522.termproject.mygame.attacks.ActiveAttack;
import ca.bcit.comp2522.termproject.mygame.attacks.AttackShape;
import ca.bcit.comp2522.termproject.mygame.attacks.CircleShape;
import ca.bcit.comp2522.termproject.mygame.attacks.ConeShape;
import ca.bcit.comp2522.termproject.mygame.attacks.DonutShape;
import ca.bcit.comp2522.termproject.mygame.attacks.LineShape;
import ca.bcit.comp2522.termproject.mygame.attacks.ShapeVisitor;
import ca.bcit.comp2522.termproject.mygame.combat.AreaFlash;
import ca.bcit.comp2522.termproject.mygame.combat.Boss;
import ca.bcit.comp2522.termproject.mygame.combat.CircularArena;
import ca.bcit.comp2522.termproject.mygame.combat.Combatant;
import ca.bcit.comp2522.termproject.mygame.combat.FloatingText;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;
import ca.bcit.comp2522.termproject.mygame.combat.Projectile;
import ca.bcit.comp2522.termproject.mygame.combat.StatusEffect;
import ca.bcit.comp2522.termproject.mygame.combat.StatusType;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.GameEvent;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * Draws the world onto the canvas. It only reads the world and never changes it.
 *
 * All drawing is done in virtual 1280 x 720 coordinates. Before drawing, the
 * canvas is given a scale transform, so the same drawing code fills a small
 * window or a fullscreen monitor. Scaling the drawing (rather than stretching
 * a finished 1280 x 720 picture) keeps lines and pixel art sharp.
 *
 * Layers are drawn from the back: sky, floor, telegraphs and impacts, rim,
 * boss, projectiles, player, floating text. The scenery is drawn by
 * ArenaPainter; attack shapes are drawn by two visitors, one for telegraphs
 * and one for impacts.
 *
 * Purely visual extras (animation, screen shake, sparks) use the renderer's
 * own clock and never touch the game state.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Renderer
{
    private static final Color  MENU_THEME             = Color.web("#5a6a90");
    private static final Color  TELEGRAPH_FILL         = Color.web("#ff8a1f", 0.13);
    private static final Color  TELEGRAPH_EDGE         = Color.web("#ffc078");
    private static final Color  TELEGRAPH_PROGRESS     = Color.web("#ff8a1f", 0.2);
    private static final Color  LETHAL_FILL            = Color.web("#d1006b", 0.15);
    private static final Color  LETHAL_EDGE            = Color.web("#ff6fb5");
    private static final Color  LETHAL_PROGRESS        = Color.web("#d1006b", 0.24);
    private static final Color  HOSTILE_IMPACT         = Color.web("#ff6a3d");
    private static final Color  FRIENDLY_IMPACT        = Color.web("#6fd8ff");
    private static final Color  TRANSITION_GLOW        = Color.web("#ffb057");
    private static final Color  HITBOX_COLOR           = Color.web("#ffffff", 0.25);
    private static final Color  SHADOW_COLOR           = Color.web("#000000", 0.4);
    private static final Color  PLAYER_COLOR           = Color.web("#4fc3f7");
    private static final Color  PLAYER_EDGE_COLOR      = Color.web("#0d47a1");
    private static final Color  SHIELD_COLOR           = Color.web("#80deea", 0.8);
    private static final Color  POINTER_COLOR          = Color.web("#e3f2fd");
    private static final Color  PROJECTILE_COLOR       = Color.web("#6fd8ff");
    private static final Color  BOSS_DAMAGE_COLOR      = Color.web("#ffffff");
    private static final Color  BOSS_CRIT_COLOR        = Color.web("#ffd54f");
    private static final Color  PLAYER_DAMAGE_COLOR    = Color.web("#ff5c5c");
    private static final Color  HEAL_TEXT_COLOR        = Color.web("#7cfc9a");
    private static final Color  INFO_TEXT_COLOR        = Color.web("#ffe082");
    private static final Color  BURN_RING_COLOR        = Color.web("#ff8a1f");
    private static final Color  VULNERABLE_RING_COLOR  = Color.web("#ff4f7a");
    private static final Color  SLOW_RING_COLOR        = Color.web("#6fa8ff");
    private static final double EDGE_WIDTH             = 2.0;
    private static final double EDGE_GLOW_WIDTH        = 7.0;
    private static final double WARNING_PROGRESS       = 0.8;
    private static final double WARNING_FLICKERS       = 40.0;
    private static final double SPARK_SIZE             = 4.0;
    private static final double SPARK_GLOW_SIZE        = 10.0;
    private static final double SPARK_TRAVEL           = 70.0;
    private static final double SHOCKWAVE_GROWTH       = 0.3;
    private static final double BODY_EDGE_WIDTH        = 3.0;
    private static final double HITBOX_DASH_LENGTH     = 6.0;
    private static final double EYE_RADIUS             = 9.0;
    private static final double EYE_DISTANCE_SHARE     = 0.55;
    private static final double SHIELD_GAP             = 6.0;
    private static final double POINTER_LENGTH         = 14.0;
    private static final double POINTER_GAP            = 4.0;
    private static final double INVULNERABLE_OPACITY   = 0.45;
    private static final int    AFTERIMAGES            = 3;
    private static final double AFTERIMAGE_SPACING     = 10.0;
    private static final double GLOW_GAP               = 10.0;
    private static final double GLOW_WIDTH             = 6.0;
    private static final double GLOW_PULSES            = 5.0;
    private static final double STATUS_RING_GAP        = 4.0;
    private static final double STATUS_RING_WIDTH      = 2.0;
    private static final int    TRAIL_LENGTH           = 4;
    private static final double TRAIL_SPACING          = 0.012;
    private static final double FULL_CIRCLE_DEGREES    = 360.0;
    private static final double NANOS_PER_SECOND       = 1e9;
    private static final double TEXT_OUTLINE_WIDTH     = 3.0;
    private static final Font   TEXT_FONT              = Font.font("SansSerif", FontWeight.BOLD, 18);
    private static final Font   CRIT_FONT              = Font.font("SansSerif", FontWeight.BOLD, 25);

    private final Canvas             canvas;
    private final GraphicsContext    graphics;
    private final TelegraphPainter   telegraphs;
    private final ImpactPainter      impacts;
    private final ArenaPainter       scenery;
    private final Map<String, Image> sprites;
    private final Random             shakeRandom;
    private final long               startNanos;
    private double                   scale;
    private boolean                  showTexts;
    private double                   seconds;
    private double                   shakeStrength;
    private double                   shakeSecondsLeft;
    private double                   shakeDuration;

    /**
     * Builds a renderer for a canvas.
     *
     * @param canvas  the canvas to draw on
     * @param sprites pixel-art sprites by name; anything without a sprite is
     *                drawn as a plain shape
     * @throws IllegalArgumentException if a value is null
     */
    public Renderer(final Canvas             canvas,
                    final Map<String, Image> sprites)
    {
        if(canvas == null || sprites == null)
        {
            throw new IllegalArgumentException("The canvas and sprites must not be null");
        }

        this.canvas           = canvas;
        this.graphics         = canvas.getGraphicsContext2D();
        this.telegraphs       = new TelegraphPainter();
        this.impacts          = new ImpactPainter();
        this.scenery          = new ArenaPainter(graphics);
        this.sprites          = sprites;
        this.shakeRandom      = new Random();
        this.startNanos       = System.nanoTime();
        this.scale            = 1.0;
        this.showTexts        = true;
        this.seconds          = 0.0;
        this.shakeStrength    = 0.0;
        this.shakeSecondsLeft = 0.0;
        this.shakeDuration    = 1.0;

        /* keep pixel art crisp when images are scaled up */
        graphics.setImageSmoothing(false);
    }

    /**
     * Sets how many real pixels one virtual pixel takes up.
     *
     * @param scale the new scale
     * @throws IllegalArgumentException if scale is not positive
     */
    public void setScale(final double scale)
    {
        if(scale <= 0.0)
        {
            throw new IllegalArgumentException("The scale must be positive");
        }

        this.scale = scale;
    }

    /**
     * @return how many real pixels one virtual pixel takes up
     */
    public double getScale()
    {
        return scale;
    }

    /**
     * @param show true to draw damage numbers and other floating text
     */
    public void setShowTexts(final boolean show)
    {
        showTexts = show;
    }

    /**
     * @return the canvas being drawn on
     */
    public Canvas getCanvas()
    {
        return canvas;
    }

    /**
     * Reacts to something that happened in the game with a visual effect:
     * getting hit or a defeat shakes the screen.
     *
     * @param event what happened
     */
    public void react(final GameEvent event)
    {
        switch(event)
        {
            case PLAYER_HIT:
                startShake(5.0, 0.25);
                break;

            case BOSS_DEFEATED:
                startShake(10.0, 0.6);
                break;

            case PLAYER_DEFEATED:
                startShake(8.0, 0.5);
                break;

            default:
                break;
        }
    }

    /**
     * Draws just the scenery and an empty arena, e.g. behind the menus.
     *
     * @param arena the arena to draw
     */
    public void renderEmptyArena(final CircularArena arena)
    {
        advanceClock();
        graphics.setTransform(scale, 0.0, 0.0, scale, 0.0, 0.0);
        graphics.setGlobalAlpha(1.0);

        scenery.paintBackground(arena, MENU_THEME, seconds);
        scenery.paintFloor(arena, MENU_THEME);
        scenery.paintRim(arena, MENU_THEME, seconds);
    }

    /**
     * Draws one frame of a fight.
     *
     * @param world the world to draw
     */
    public void render(final GameWorld world)
    {
        final double        lastSeconds;
        final Color         theme;
        final CircularArena arena;

        lastSeconds = seconds;
        advanceClock();
        applyShake(seconds - lastSeconds);

        graphics.setGlobalAlpha(1.0);
        arena = world.getArena();
        theme = Color.web(world.getBoss().getDefinition().getColor());

        scenery.paintBackground(arena, theme, seconds);
        scenery.paintFloor(arena, theme);
        drawFloorEffects(world);
        scenery.paintRim(arena, theme, seconds);
        drawBoss(world.getBoss(), world.getPlayer().getPosition(), theme);
        drawProjectiles(world.getProjectiles());
        drawPlayer(world.getPlayer());

        if(showTexts)
        {
            drawTexts(world.getTexts());
        }
    }

    private void advanceClock()
    {
        seconds = (System.nanoTime() - startNanos) / NANOS_PER_SECOND;
    }

    private void startShake(final double strength,
                            final double duration)
    {
        if(strength >= shakeStrength * (shakeSecondsLeft / shakeDuration))
        {
            shakeStrength    = strength;
            shakeDuration    = duration;
            shakeSecondsLeft = duration;
        }
    }

    /* moves the whole picture by a small random amount that fades out */
    private void applyShake(final double frameSeconds)
    {
        double offsetX;
        double offsetY;

        offsetX = 0.0;
        offsetY = 0.0;

        if(shakeSecondsLeft > 0.0)
        {
            final double strength;

            strength          = shakeStrength * shakeSecondsLeft / shakeDuration;
            offsetX           = (shakeRandom.nextDouble() * 2.0 - 1.0) * strength;
            offsetY           = (shakeRandom.nextDouble() * 2.0 - 1.0) * strength;
            shakeSecondsLeft -= frameSeconds;
        }

        graphics.setTransform(scale, 0.0, 0.0, scale, offsetX * scale, offsetY * scale);
    }

    /*
     * Telegraphs and impacts are painted on the floor, clipped to the arena
     * so that zones reaching past the edge (like a donut covering
     * "everything") stop at the wall.
     */
    private void drawFloorEffects(final GameWorld world)
    {
        final CircularArena arena;

        arena = world.getArena();

        graphics.save();
        graphics.beginPath();
        graphics.arc(arena.getCenter().getX(), arena.getCenter().getY(),
                     arena.getRadius(), arena.getRadius(), 0.0, FULL_CIRCLE_DEGREES);
        graphics.closePath();
        graphics.clip();

        /* lethal attacks get their own colour so they are recognised at a glance */
        for(final ActiveAttack attack : world.getAttacks())
        {
            if(attack.getDefinition().isLethal())
            {
                telegraphs.paint(attack.getShapes(), LETHAL_FILL, LETHAL_EDGE, LETHAL_PROGRESS,
                                 attack.getProgress());
            }
            else
            {
                telegraphs.paint(attack.getShapes(), TELEGRAPH_FILL, TELEGRAPH_EDGE, TELEGRAPH_PROGRESS,
                                 attack.getProgress());
            }
        }

        for(final AreaFlash flash : world.getFlashes())
        {
            final Color color;

            if(flash.isFriendly())
            {
                color = FRIENDLY_IMPACT;
            }
            else
            {
                color = HOSTILE_IMPACT;
            }

            /* the flash's identity seeds its sparks, so they keep the same path each frame */
            impacts.paint(flash.getShapes(), color, 1.0 - flash.getStrength(), System.identityHashCode(flash));
        }

        graphics.restore();
    }

    /*
     * The boss stands on a shadow with a soft glow of its colour. It flashes
     * white when hit, and glows and pulses during a phase transition, while
     * it cannot be damaged. The dashed ring shows exactly where it can be hit.
     */
    private void drawBoss(final Boss    boss,
                          final Vector2 playerPosition,
                          final Color   theme)
    {
        final Vector2 position;
        final double  radius;
        final double  pulse;

        position = boss.getPosition();
        radius   = boss.getVisualRadius();
        pulse    = (1.0 + Math.sin(seconds * 3.0)) / 2.0;

        drawShadow(position, radius);

        graphics.setFill(new RadialGradient(0.0, 0.0, position.getX(), position.getY(), radius * 1.7,
                                            false, CycleMethod.NO_CYCLE,
                                            new Stop(0.0, fade(theme.brighter(), 0.25 + 0.1 * pulse)),
                                            new Stop(1.0, Color.TRANSPARENT)));
        fillCircle(position, radius * 1.7);

        if(boss.isTransitioning())
        {
            final double transitionPulse;

            transitionPulse = (Math.sin(boss.getTransitionProgress() * GLOW_PULSES * 2.0 * Math.PI) + 1.0) / 2.0;

            graphics.setStroke(fade(TRANSITION_GLOW, 0.3 + 0.5 * transitionPulse));
            graphics.setLineWidth(GLOW_WIDTH);
            strokeCircle(position, radius + GLOW_GAP * (1.0 + transitionPulse));
        }

        if(sprites.containsKey(boss.getDefinition().getSprite()))
        {
            drawSprite(sprites.get(boss.getDefinition().getSprite()), position, radius * 2.0,
                       boss.getHitFlash());
        }
        else
        {
            drawPlainBoss(boss, theme, playerPosition);
        }

        graphics.setStroke(HITBOX_COLOR);
        graphics.setLineWidth(EDGE_WIDTH);
        graphics.setLineDashes(HITBOX_DASH_LENGTH);
        strokeCircle(boss.getHitboxCenter(), boss.getRadius());
        graphics.setLineDashes(null);
    }

    /* a boss with no sprite: a coloured circle whose eye looks at the player */
    private void drawPlainBoss(final Boss    boss,
                               final Color   color,
                               final Vector2 playerPosition)
    {
        final Vector2 toPlayer;
        final Vector2 eye;

        graphics.setFill(color.interpolate(Color.WHITE, boss.getHitFlash() * 0.7));
        fillCircle(boss.getPosition(), boss.getVisualRadius());

        graphics.setStroke(color.brighter().brighter());
        graphics.setLineWidth(BODY_EDGE_WIDTH);
        strokeCircle(boss.getPosition(), boss.getVisualRadius());

        toPlayer = playerPosition.subtract(boss.getPosition()).normalize();
        eye      = boss.getPosition().add(toPlayer.multiply(boss.getVisualRadius() * EYE_DISTANCE_SHARE));

        graphics.setFill(INFO_TEXT_COLOR);
        fillCircle(eye, EYE_RADIUS);
    }

    /* each projectile: fading trail behind it, a soft glow, a bright core */
    private void drawProjectiles(final List<Projectile> projectiles)
    {
        for(final Projectile projectile : projectiles)
        {
            final Vector2 position;
            final double  radius;

            position = projectile.getPosition();
            radius   = projectile.getRadius();

            for(int i = TRAIL_LENGTH; i >= 1; i--)
            {
                graphics.setFill(fade(PROJECTILE_COLOR, 0.45 / i));
                fillCircle(position.subtract(projectile.getVelocity().multiply(TRAIL_SPACING * i)),
                           radius * (1.0 - 0.15 * i));
            }

            graphics.setFill(new RadialGradient(0.0, 0.0, position.getX(), position.getY(), radius * 3.0,
                                                false, CycleMethod.NO_CYCLE,
                                                new Stop(0.0, fade(PROJECTILE_COLOR, 0.6)),
                                                new Stop(1.0, Color.TRANSPARENT)));
            fillCircle(position, radius * 3.0);

            graphics.setFill(PROJECTILE_COLOR);
            fillCircle(position, radius);
            graphics.setFill(Color.WHITE);
            fillCircle(position, radius * 0.5);
        }
    }

    /*
     * The player: a shadow, afterimages while dodging, the sprite (see-
     * through while invulnerable, flashing when hit), the aim pointer, the
     * shield ring and one ring per status effect.
     */
    private void drawPlayer(final Player player)
    {
        final Vector2 position;
        final Vector2 aim;

        position = player.getPosition();
        aim      = player.getAimDirection();

        drawShadow(position, player.getRadius() * 1.3);

        if(player.isDodging())
        {
            for(int i = AFTERIMAGES; i >= 1; i--)
            {
                graphics.setGlobalAlpha(0.35 / i);
                drawPlayerBody(player, position.subtract(player.getDodgeDirection()
                                                               .multiply(AFTERIMAGE_SPACING * i)));
            }
        }

        if(player.isInvulnerable())
        {
            graphics.setGlobalAlpha(INVULNERABLE_OPACITY);
        }
        else
        {
            graphics.setGlobalAlpha(1.0);
        }

        drawPlayerBody(player, position);

        graphics.setStroke(POINTER_COLOR);
        graphics.setLineWidth(EDGE_WIDTH);
        graphics.setLineCap(StrokeLineCap.ROUND);
        drawLine(position.add(aim.multiply(player.getRadius() + POINTER_GAP)),
                 position.add(aim.multiply(player.getRadius() + POINTER_GAP + POINTER_LENGTH)));

        if(player.getShield() > 0.0)
        {
            graphics.setStroke(SHIELD_COLOR);
            graphics.setLineWidth(BODY_EDGE_WIDTH);
            strokeCircle(position, player.getRadius() + SHIELD_GAP);
        }

        drawStatusRings(player);
        graphics.setGlobalAlpha(1.0);
    }

    private void drawPlayerBody(final Player  player,
                                final Vector2 position)
    {
        if(sprites.containsKey(GameConfig.PLAYER_SPRITE))
        {
            final Image sprite;

            sprite = sprites.get(GameConfig.PLAYER_SPRITE);
            drawSprite(sprite, position, sprite.getWidth() * GameConfig.PLAYER_SPRITE_SCALE, player.getHitFlash());
        }
        else
        {
            graphics.setFill(PLAYER_COLOR.interpolate(Color.WHITE, player.getHitFlash() * 0.7));
            fillCircle(position, player.getRadius());

            graphics.setStroke(PLAYER_EDGE_COLOR);
            graphics.setLineWidth(BODY_EDGE_WIDTH);
            strokeCircle(position, player.getRadius());
        }
    }

    /* one thin coloured ring per status effect, outside the shield ring */
    private void drawStatusRings(final Combatant combatant)
    {
        double radius;

        radius = combatant.getRadius() + SHIELD_GAP + STATUS_RING_GAP;
        graphics.setLineWidth(STATUS_RING_WIDTH);

        for(final StatusEffect effect : combatant.getStatusEffects().getAll())
        {
            graphics.setStroke(statusColor(effect.getType()));
            strokeCircle(combatant.getPosition(), radius);
            radius += STATUS_RING_GAP;
        }
    }

    private void drawShadow(final Vector2 position,
                            final double  radius)
    {
        graphics.setFill(SHADOW_COLOR);
        graphics.fillOval(position.getX() - radius * 0.9, position.getY() + radius * 0.6,
                          radius * 1.8, radius * 0.5);
    }

    /*
     * A sprite centred on a point. Image smoothing is off, so pixels stay
     * sharp. A hit flash brightens the sprite towards white for a moment.
     */
    private void drawSprite(final Image   sprite,
                            final Vector2 center,
                            final double  size,
                            final double  flash)
    {
        if(flash > 0.0)
        {
            graphics.setEffect(new ColorAdjust(0.0, 0.0, 0.45 * flash, 0.0));
        }

        graphics.drawImage(sprite, center.getX() - size / 2.0, center.getY() - size / 2.0, size, size);
        graphics.setEffect(null);
    }

    /* damage numbers with a dark outline, so they read over any background */
    private void drawTexts(final List<FloatingText> texts)
    {
        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.setTextBaseline(VPos.CENTER);
        graphics.setLineWidth(TEXT_OUTLINE_WIDTH);

        for(final FloatingText text : texts)
        {
            final double x;
            final double y;

            x = text.getPosition().getX();
            y = text.getPosition().getY();

            if(text.getKind() == FloatingText.Kind.BOSS_CRIT)
            {
                graphics.setFont(CRIT_FONT);
            }
            else
            {
                graphics.setFont(TEXT_FONT);
            }

            graphics.setStroke(fade(Color.BLACK, 0.8 * text.getStrength()));
            graphics.strokeText(text.getText(), x, y);
            graphics.setFill(fade(textColor(text.getKind()), text.getStrength()));
            graphics.fillText(text.getText(), x, y);
        }
    }

    private static Color textColor(final FloatingText.Kind kind)
    {
        switch(kind)
        {
            case BOSS_DAMAGE:
                return BOSS_DAMAGE_COLOR;

            case BOSS_CRIT:
                return BOSS_CRIT_COLOR;

            case PLAYER_DAMAGE:
                return PLAYER_DAMAGE_COLOR;

            case HEAL:
                return HEAL_TEXT_COLOR;

            default:
                return INFO_TEXT_COLOR;
        }
    }

    private static Color statusColor(final StatusType type)
    {
        switch(type)
        {
            case BURN:
                return BURN_RING_COLOR;

            case VULNERABLE:
                return VULNERABLE_RING_COLOR;

            default:
                return SLOW_RING_COLOR;
        }
    }

    private static Color fade(final Color  color,
                              final double opacity)
    {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                         Math.max(0.0, Math.min(1.0, opacity)));
    }

    private void drawLine(final Vector2 from,
                          final Vector2 to)
    {
        graphics.strokeLine(from.getX(), from.getY(), to.getX(), to.getY());
    }

    private void fillCircle(final Vector2 center,
                            final double  radius)
    {
        graphics.fillOval(center.getX() - radius, center.getY() - radius,
                          radius * 2.0, radius * 2.0);
    }

    private void strokeCircle(final Vector2 center,
                              final double  radius)
    {
        graphics.strokeOval(center.getX() - radius, center.getY() - radius,
                            radius * 2.0, radius * 2.0);
    }

    /* a ring is an outer circle with an inner circle cut out of it */
    private void fillRing(final Vector2 center,
                          final double  inner,
                          final double  outer)
    {
        graphics.setFillRule(FillRule.EVEN_ODD);
        graphics.beginPath();
        graphics.arc(center.getX(), center.getY(), outer, outer, 0.0, FULL_CIRCLE_DEGREES);
        graphics.closePath();
        graphics.moveTo(center.getX() + inner, center.getY());
        graphics.arc(center.getX(), center.getY(), inner, inner, 0.0, FULL_CIRCLE_DEGREES);
        graphics.closePath();
        graphics.fill();
        graphics.setFillRule(FillRule.NON_ZERO);
    }

    private void fillCone(final ConeShape shape,
                          final double    range)
    {
        graphics.fillArc(shape.getOrigin().getX() - range, shape.getOrigin().getY() - range,
                         range * 2.0, range * 2.0, arcStart(shape), arcExtent(shape), ArcType.ROUND);
    }

    private void strokeCone(final ConeShape shape,
                            final double    range)
    {
        graphics.strokeArc(shape.getOrigin().getX() - range, shape.getOrigin().getY() - range,
                           range * 2.0, range * 2.0, arcStart(shape), arcExtent(shape), ArcType.ROUND);
    }

    /*
     * JavaFX measures arc angles in degrees, turning anticlockwise on
     * screen, while the game's angles turn clockwise (y points down). So the
     * game angle is negated, and the arc starts at the cone's clockwise-most
     * edge.
     */
    private static double arcStart(final ConeShape shape)
    {
        return -Math.toDegrees(shape.getDirection() + shape.getHalfAngle());
    }

    private static double arcExtent(final ConeShape shape)
    {
        return Math.toDegrees(shape.getHalfAngle() * 2.0);
    }

    /* a fill that is soft in the middle and stronger towards the edges */
    private static RadialGradient edgeGradient(final Vector2 center,
                                               final double  radius,
                                               final double  innerShare,
                                               final Color   fill)
    {
        return new RadialGradient(0.0, 0.0, center.getX(), center.getY(), radius,
                                  false, CycleMethod.NO_CYCLE,
                                  new Stop(innerShare, fade(fill, fill.getOpacity() * 2.2)),
                                  new Stop(Math.min(1.0, innerShare + 0.2), fade(fill, fill.getOpacity() * 0.6)),
                                  new Stop(0.88, fade(fill, fill.getOpacity())),
                                  new Stop(1.0, fade(fill, fill.getOpacity() * 2.6)));
    }

    /*
     * Draws telegraphs (the Visitor: each shape's accept() calls back the
     * visit() method for its own kind). A telegraph has:
     * - a gradient fill, soft in the middle and bright at the edges
     * - a glowing double outline, which flickers just before the attack lands
     * - a stronger fill that grows from the origin as the wind-up runs, with
     *   a bright leading edge, so the player can see how long is left
     * It is an inner class because it draws with the renderer's GraphicsContext.
     */
    private class TelegraphPainter implements ShapeVisitor
    {
        private Color  fill;
        private Color  edge;
        private Color  progressFill;
        private double progress;

        TelegraphPainter()
        {
            fill         = Color.TRANSPARENT;
            edge         = Color.TRANSPARENT;
            progressFill = Color.TRANSPARENT;
            progress     = 0.0;
        }

        void paint(final List<AttackShape> shapes,
                   final Color             fill,
                   final Color             edge,
                   final Color             progressFill,
                   final double            progress)
        {
            this.fill         = fill;
            this.edge         = edge;
            this.progressFill = progressFill;
            this.progress     = progress;

            for(final AttackShape shape : shapes)
            {
                shape.accept(this);
            }
        }

        @Override
        public void visit(final CircleShape shape)
        {
            final Vector2 center;
            final double  radius;

            center = shape.getCenter();
            radius = shape.getRadius();

            graphics.setFill(edgeGradient(center, radius, 0.0, fill));
            fillCircle(center, radius);

            graphics.setFill(progressFill);
            fillCircle(center, radius * progress);
            setLeadingEdge();
            strokeCircle(center, radius * progress);

            outline();
            strokeCircle(center, radius);
            glowEdge();
            strokeCircle(center, radius);
        }

        @Override
        public void visit(final DonutShape shape)
        {
            final Vector2 center;
            final double  inner;
            final double  outer;
            final double  sweep;

            center = shape.getCenter();
            inner  = shape.getInnerRadius();
            outer  = shape.getOuterRadius();
            sweep  = inner + (outer - inner) * progress;

            /* the safe hole's edge matters most, so the gradient is brightest there */
            graphics.setFill(edgeGradient(center, outer, inner / outer, fill));
            fillRing(center, inner, outer);

            graphics.setFill(progressFill);
            fillRing(center, inner, sweep);
            setLeadingEdge();
            strokeCircle(center, sweep);

            outline();
            strokeCircle(center, inner);
            glowEdge();
            strokeCircle(center, inner);
        }

        @Override
        public void visit(final ConeShape shape)
        {
            graphics.setFill(edgeGradient(shape.getOrigin(), shape.getRange(), 0.0, fill));
            fillCone(shape, shape.getRange());

            graphics.setFill(progressFill);
            fillCone(shape, shape.getRange() * progress);
            setLeadingEdge();
            strokeCone(shape, shape.getRange() * progress);

            outline();
            strokeCone(shape, shape.getRange());
            glowEdge();
            strokeCone(shape, shape.getRange());
        }

        @Override
        public void visit(final LineShape shape)
        {
            final double halfWidth;
            final double length;
            final Paint  across;

            halfWidth = shape.getHalfWidth();
            length    = shape.getLength();

            /* draw in the line's own frame: start at (0, 0), running along +x */
            graphics.save();
            graphics.translate(shape.getStart().getX(), shape.getStart().getY());
            graphics.rotate(Math.toDegrees(shape.getAngle()));

            across = new LinearGradient(0.0, -halfWidth, 0.0, halfWidth, false, CycleMethod.NO_CYCLE,
                                        new Stop(0.0, fade(fill, fill.getOpacity() * 2.6)),
                                        new Stop(0.5, fade(fill, fill.getOpacity() * 0.7)),
                                        new Stop(1.0, fade(fill, fill.getOpacity() * 2.6)));
            graphics.setFill(across);
            graphics.fillRect(0.0, -halfWidth, length, halfWidth * 2.0);

            graphics.setFill(progressFill);
            graphics.fillRect(0.0, -halfWidth, length * progress, halfWidth * 2.0);
            setLeadingEdge();
            graphics.strokeLine(length * progress, -halfWidth, length * progress, halfWidth);

            outline();
            graphics.strokeRect(0.0, -halfWidth, length, halfWidth * 2.0);
            glowEdge();
            graphics.strokeRect(0.0, -halfWidth, length, halfWidth * 2.0);

            graphics.restore();
        }

        /* near the end of the wind-up the outline flickers as a last warning */
        private double warning()
        {
            if(progress < WARNING_PROGRESS)
            {
                return 1.0;
            }

            return 0.55 + 0.45 * Math.abs(Math.sin(progress * WARNING_FLICKERS));
        }

        private void outline()
        {
            graphics.setStroke(fade(edge, 0.3 * warning()));
            graphics.setLineWidth(EDGE_GLOW_WIDTH);
        }

        private void glowEdge()
        {
            graphics.setStroke(fade(edge, 0.95 * warning()));
            graphics.setLineWidth(EDGE_WIDTH);
        }

        private void setLeadingEdge()
        {
            graphics.setStroke(fade(edge, 0.7 * progress));
            graphics.setLineWidth(EDGE_WIDTH);
        }
    }

    /*
     * Draws the moment an attack (or a player ability) lands, as a second
     * Visitor over the same shapes: a bright flash that fades fast, a
     * shockwave outline that grows outwards, and sparks thrown out of the
     * shape. Everything is worked out from the flash's age, and the sparks
     * from a seed, so nothing has to be stored between frames.
     */
    private class ImpactPainter implements ShapeVisitor
    {
        private Color  color;
        private double age;
        private long   seed;

        ImpactPainter()
        {
            color = Color.TRANSPARENT;
            age   = 0.0;
            seed  = 0L;
        }

        void paint(final List<AttackShape> shapes,
                   final Color             impactColor,
                   final double            impactAge,
                   final long              impactSeed)
        {
            this.color = impactColor;
            this.age   = impactAge;
            this.seed  = impactSeed;

            for(final AttackShape shape : shapes)
            {
                shape.accept(this);
                seed++;
            }
        }

        @Override
        public void visit(final CircleShape shape)
        {
            final Random random;

            graphics.setFill(flashFill());
            fillCircle(shape.getCenter(), shape.getRadius());

            shockwave();
            strokeCircle(shape.getCenter(), shape.getRadius() * (1.0 + SHOCKWAVE_GROWTH * age));

            random = new Random(seed);

            for(int i = 0; i < sparkCount(shape.getRadius()); i++)
            {
                final Vector2 direction;

                direction = Vector2.fromAngle(random.nextDouble() * 2.0 * Math.PI);
                spark(shape.getCenter().add(direction.multiply(random.nextDouble() * shape.getRadius())),
                      direction);
            }
        }

        @Override
        public void visit(final DonutShape shape)
        {
            final Random random;

            graphics.setFill(flashFill());
            fillRing(shape.getCenter(), shape.getInnerRadius(), shape.getOuterRadius());

            shockwave();
            strokeCircle(shape.getCenter(), shape.getInnerRadius() * (1.0 - SHOCKWAVE_GROWTH * age * 0.5));

            random = new Random(seed);

            for(int i = 0; i < sparkCount(shape.getInnerRadius() * 2.0); i++)
            {
                final Vector2 direction;
                final double  distance;

                direction = Vector2.fromAngle(random.nextDouble() * 2.0 * Math.PI);
                distance  = shape.getInnerRadius() + random.nextDouble() * shape.getInnerRadius();
                spark(shape.getCenter().add(direction.multiply(distance)), direction);
            }
        }

        @Override
        public void visit(final ConeShape shape)
        {
            final Random random;

            graphics.setFill(flashFill());
            fillCone(shape, shape.getRange());

            shockwave();
            strokeCone(shape, shape.getRange() * (1.0 + SHOCKWAVE_GROWTH * age * 0.5));

            random = new Random(seed);

            for(int i = 0; i < sparkCount(shape.getRange()); i++)
            {
                final Vector2 direction;

                direction = Vector2.fromAngle(shape.getDirection() +
                                              (random.nextDouble() * 2.0 - 1.0) * shape.getHalfAngle());
                spark(shape.getOrigin().add(direction.multiply(random.nextDouble() * shape.getRange())),
                      direction);
            }
        }

        @Override
        public void visit(final LineShape shape)
        {
            final Random  random;
            final Vector2 along;
            final Vector2 side;
            final double  halfWidth;

            halfWidth = shape.getHalfWidth();

            graphics.save();
            graphics.translate(shape.getStart().getX(), shape.getStart().getY());
            graphics.rotate(Math.toDegrees(shape.getAngle()));
            graphics.setFill(flashFill());
            graphics.fillRect(0.0, -halfWidth, shape.getLength(), halfWidth * 2.0);
            shockwave();
            graphics.strokeRect(0.0, -halfWidth * (1.0 + age), shape.getLength(), halfWidth * 2.0 * (1.0 + age));
            graphics.restore();

            random = new Random(seed);
            along  = Vector2.fromAngle(shape.getAngle());
            side   = along.rotate(Math.PI / 2.0);

            for(int i = 0; i < sparkCount(shape.getLength() / 2.0); i++)
            {
                final Vector2 start;

                start = shape.getStart().add(along.multiply(random.nextDouble() * shape.getLength()));

                if(random.nextBoolean())
                {
                    spark(start, side);
                }
                else
                {
                    spark(start, side.multiply(-1.0));
                }
            }
        }

        /* a strong flash that fades over the first part of the impact */
        private Color flashFill()
        {
            return fade(color.interpolate(Color.WHITE, 0.35), 0.7 * Math.pow(Math.max(0.0, 1.0 - age * 1.6), 1.5));
        }

        private void shockwave()
        {
            graphics.setStroke(fade(color.brighter(), 1.0 - age));
            graphics.setLineWidth(1.0 + 3.0 * (1.0 - age));
        }

        /* bigger shapes throw more sparks, within reason */
        private int sparkCount(final double size)
        {
            return (int) Math.max(6.0, Math.min(28.0, size / 8.0));
        }

        /*
         * A small square with a coloured glow that flies outwards, slowing
         * down, and fades from white to the impact colour.
         */
        private void spark(final Vector2 start,
                           final Vector2 direction)
        {
            final Vector2 position;
            final double  travel;

            travel   = 1.0 - Math.pow(1.0 - age, 2.0);
            position = start.add(direction.multiply(SPARK_TRAVEL * travel));

            graphics.setFill(fade(color, 0.35 * (1.0 - age)));
            graphics.fillOval(position.getX() - SPARK_GLOW_SIZE / 2.0, position.getY() - SPARK_GLOW_SIZE / 2.0,
                              SPARK_GLOW_SIZE, SPARK_GLOW_SIZE);
            graphics.setFill(fade(Color.WHITE.interpolate(color, age), 1.0 - age));
            graphics.fillRect(Math.floor(position.getX() - SPARK_SIZE / 2.0),
                              Math.floor(position.getY() - SPARK_SIZE / 2.0), SPARK_SIZE, SPARK_SIZE);
        }
    }
}
