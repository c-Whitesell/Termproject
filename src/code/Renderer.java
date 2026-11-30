import java.util.List;
import java.util.Map;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Draws the world onto the canvas. It only reads the world and never changes it.
 *
 * All drawing is done in virtual 1280 x 720 coordinates. Before drawing, the
 * canvas is given a scale transform, so the same drawing code fills a small
 * window or a fullscreen monitor. Scaling the drawing (rather than stretching
 * a finished 1280 x 720 picture) keeps lines and future pixel art sharp.
 *
 * Layers are drawn from the floor up: arena, telegraphs, hit flashes, boss,
 * projectiles, player, floating text.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Renderer
{
    private static final Color  BACKGROUND_COLOR       = Color.web("#0b0d12");
    private static final Color  FLOOR_COLOR            = Color.web("#1b2130");
    private static final Color  FLOOR_LINE_COLOR       = Color.web("#262e40");
    private static final Color  EDGE_COLOR             = Color.web("#7d8db0");
    private static final Color  EDGE_GLOW_COLOR        = Color.web("#7d8db0", 0.25);
    private static final Color  TELEGRAPH_FILL         = Color.web("#ff8a1f", 0.22);
    private static final Color  TELEGRAPH_EDGE         = Color.web("#ffb057", 0.9);
    private static final Color  TELEGRAPH_PROGRESS     = Color.web("#ff8a1f", 0.28);
    private static final Color  LETHAL_FILL            = Color.web("#d1006b", 0.24);
    private static final Color  LETHAL_EDGE            = Color.web("#ff4fa3", 0.95);
    private static final Color  LETHAL_PROGRESS        = Color.web("#d1006b", 0.32);
    private static final Color  HOSTILE_FLASH          = Color.web("#ff4a2e");
    private static final Color  FRIENDLY_FLASH         = Color.web("#4fc3f7");
    private static final double HOSTILE_FLASH_OPACITY  = 0.55;
    private static final double FRIENDLY_FLASH_OPACITY = 0.35;
    private static final Color  BOSS_EYE_COLOR         = Color.web("#ffd166");
    private static final Color  HITBOX_COLOR           = Color.web("#ffffff", 0.3);
    private static final Color  TRANSITION_GLOW        = Color.web("#ffb057");
    private static final Color  BURN_RING_COLOR        = Color.web("#ff8a1f");
    private static final Color  VULNERABLE_RING_COLOR  = Color.web("#ff4f7a");
    private static final Color  SLOW_RING_COLOR        = Color.web("#6fa8ff");
    private static final Color  PLAYER_COLOR           = Color.web("#4fc3f7");
    private static final Color  PLAYER_EDGE_COLOR      = Color.web("#0d47a1");
    private static final Color  SHIELD_COLOR           = Color.web("#80deea", 0.8);
    private static final Color  POINTER_COLOR          = Color.web("#e3f2fd");
    private static final Color  PROJECTILE_COLOR       = Color.web("#b3e5fc");
    private static final Color  BOSS_DAMAGE_COLOR      = Color.web("#ffffff");
    private static final Color  BOSS_CRIT_COLOR        = Color.web("#ffd54f");
    private static final Color  PLAYER_DAMAGE_COLOR    = Color.web("#ff5c5c");
    private static final Color  HEAL_TEXT_COLOR        = Color.web("#7cfc9a");
    private static final Color  INFO_TEXT_COLOR        = Color.web("#ffe082");
    private static final double EDGE_WIDTH             = 4.0;
    private static final double EDGE_GLOW_WIDTH        = 12.0;
    private static final double FLOOR_LINE_WIDTH       = 2.0;
    private static final double TELEGRAPH_EDGE_WIDTH   = 2.0;
    private static final double BODY_EDGE_WIDTH        = 3.0;
    private static final double HITBOX_DASH_LENGTH     = 6.0;
    private static final double EYE_RADIUS             = 9.0;
    private static final double EYE_DISTANCE_SHARE     = 0.55;
    private static final double SHIELD_GAP             = 6.0;
    private static final double POINTER_LENGTH         = 14.0;
    private static final double POINTER_GAP            = 4.0;
    private static final double INVULNERABLE_OPACITY   = 0.45;
    private static final double GLOW_GAP               = 10.0;
    private static final double GLOW_WIDTH             = 6.0;
    private static final double GLOW_PULSES            = 5.0;
    private static final double STATUS_RING_GAP        = 4.0;
    private static final double STATUS_RING_WIDTH      = 2.0;
    private static final double FULL_CIRCLE_DEGREES    = 360.0;
    private static final int    FLOOR_RINGS            = 3;
    private static final Font   TEXT_FONT              = Font.font("SansSerif", FontWeight.BOLD, 18);

    private final Canvas             canvas;
    private final GraphicsContext    graphics;
    private final ShapePainter       painter;
    private final Map<String, Image> sprites;
    private double                   scale;
    private boolean                  showTexts;

    /**
     * Builds a renderer for a canvas.
     *
     * @param canvas  the canvas to draw on
     * @param sprites pixel-art sprites by name; anything without a sprite is
     *                drawn as a plain shape
     */
    public Renderer(final Canvas             canvas,
                    final Map<String, Image> sprites)
    {
        this.canvas    = canvas;
        this.graphics  = canvas.getGraphicsContext2D();
        this.painter   = new ShapePainter();
        this.sprites   = sprites;
        this.scale     = 1.0;
        this.showTexts = true;

        // keep pixel art crisp when images are scaled up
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
     * Draws just the background and an empty arena, e.g. behind the menus.
     *
     * @param arena the arena to draw
     */
    public void renderEmptyArena(final CircularArena arena)
    {
        graphics.setTransform(scale, 0.0, 0.0, scale, 0.0, 0.0);
        graphics.setGlobalAlpha(1.0);

        graphics.setFill(BACKGROUND_COLOR);
        graphics.fillRect(0.0, 0.0, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);

        drawArena(arena);
    }

    /**
     * @return the canvas being drawn on
     */
    public Canvas getCanvas()
    {
        return canvas;
    }

    /**
     * Draws one frame.
     *
     * @param world the world to draw
     */
    public void render(final GameWorld world)
    {
        graphics.setTransform(scale, 0.0, 0.0, scale, 0.0, 0.0);
        graphics.setGlobalAlpha(1.0);

        graphics.setFill(BACKGROUND_COLOR);
        graphics.fillRect(0.0, 0.0, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);

        drawArena(world.getArena());
        drawFloorEffects(world);
        drawBoss(world.getBoss(), world.getPlayer().getPosition());
        drawProjectiles(world.getProjectiles());
        drawPlayer(world.getPlayer());

        if(showTexts)
        {
            drawTexts(world.getTexts());
        }
    }

    private void drawArena(final CircularArena arena)
    {
        final Vector2 center;
        final double  radius;

        center = arena.getCenter();
        radius = arena.getRadius();

        graphics.setFill(FLOOR_COLOR);
        fillCircle(center, radius);

        drawFloorMarkings(center, radius);

        graphics.setStroke(EDGE_GLOW_COLOR);
        graphics.setLineWidth(EDGE_GLOW_WIDTH);
        strokeCircle(center, radius);

        graphics.setStroke(EDGE_COLOR);
        graphics.setLineWidth(EDGE_WIDTH);
        strokeCircle(center, radius);
    }

    // faint rings and a cross help the player judge distances from the centre
    private void drawFloorMarkings(final Vector2 center,
                                   final double  radius)
    {
        graphics.setStroke(FLOOR_LINE_COLOR);
        graphics.setLineWidth(FLOOR_LINE_WIDTH);

        for(int ring = 1; ring < FLOOR_RINGS; ring++)
        {
            strokeCircle(center, radius * ring / FLOOR_RINGS);
        }

        graphics.strokeLine(center.getX() - radius, center.getY(),
                            center.getX() + radius, center.getY());
        graphics.strokeLine(center.getX(), center.getY() - radius,
                            center.getX(), center.getY() + radius);
    }

    /*
     * Telegraphs and hit flashes are painted on the floor, clipped to the
     * arena so that zones reaching past the edge (like a donut covering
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

        // lethal attacks get their own colour so they are recognised at a glance
        for(final ActiveAttack attack : world.getAttacks())
        {
            if(attack.getDefinition().isLethal())
            {
                painter.paint(attack.getShapes(), LETHAL_FILL, LETHAL_EDGE, LETHAL_PROGRESS,
                              attack.getProgress());
            }
            else
            {
                painter.paint(attack.getShapes(), TELEGRAPH_FILL, TELEGRAPH_EDGE, TELEGRAPH_PROGRESS,
                              attack.getProgress());
            }
        }

        for(final AreaFlash flash : world.getFlashes())
        {
            final Color color;

            if(flash.isFriendly())
            {
                color = fade(FRIENDLY_FLASH, FRIENDLY_FLASH_OPACITY * flash.getStrength());
            }
            else
            {
                color = fade(HOSTILE_FLASH, HOSTILE_FLASH_OPACITY * flash.getStrength());
            }

            painter.paint(flash.getShapes(), color, color, color, ShapePainter.NO_PROGRESS);
        }

        graphics.restore();
    }

    /*
     * The boss is drawn in its own colour. Its eye looks at the player, so
     * it is clear who it is facing, and it glows and pulses during a phase
     * transition, while it cannot be damaged.
     */
    private void drawBoss(final Boss    boss,
                          final Vector2 playerPosition)
    {
        final Color   color;
        final Vector2 toPlayer;
        final Vector2 eye;

        color = Color.web(boss.getDefinition().getColor());

        if(boss.isTransitioning())
        {
            final double pulse;

            pulse = (Math.sin(boss.getTransitionProgress() * GLOW_PULSES * 2.0 * Math.PI) + 1.0) / 2.0;

            graphics.setStroke(fade(TRANSITION_GLOW, 0.3 + 0.5 * pulse));
            graphics.setLineWidth(GLOW_WIDTH);
            strokeCircle(boss.getPosition(), boss.getVisualRadius() + GLOW_GAP * (1.0 + pulse));
        }

        if(sprites.containsKey(boss.getDefinition().getSprite()))
        {
            drawSprite(sprites.get(boss.getDefinition().getSprite()), boss.getPosition(),
                       boss.getVisualRadius() * 2.0);
        }
        else
        {
            drawPlainBoss(boss, color, playerPosition);
        }

        // the hitbox ring shows exactly where the boss can be hit
        graphics.setStroke(HITBOX_COLOR);
        graphics.setLineWidth(FLOOR_LINE_WIDTH);
        graphics.setLineDashes(HITBOX_DASH_LENGTH);
        strokeCircle(boss.getHitboxCenter(), boss.getRadius());
        graphics.setLineDashes(null);
    }

    // a boss with no sprite: a coloured circle whose eye looks at the player
    private void drawPlainBoss(final Boss    boss,
                               final Color   color,
                               final Vector2 playerPosition)
    {
        final Vector2 toPlayer;
        final Vector2 eye;

        graphics.setFill(color);
        fillCircle(boss.getPosition(), boss.getVisualRadius());

        graphics.setStroke(color.brighter().brighter());
        graphics.setLineWidth(BODY_EDGE_WIDTH);
        strokeCircle(boss.getPosition(), boss.getVisualRadius());

        toPlayer = playerPosition.subtract(boss.getPosition()).normalize();
        eye      = boss.getPosition().add(toPlayer.multiply(boss.getVisualRadius() * EYE_DISTANCE_SHARE));

        graphics.setFill(BOSS_EYE_COLOR);
        fillCircle(eye, EYE_RADIUS);
    }

    private void drawProjectiles(final List<Projectile> projectiles)
    {
        graphics.setFill(PROJECTILE_COLOR);

        for(final Projectile projectile : projectiles)
        {
            fillCircle(projectile.getPosition(), projectile.getRadius());
        }
    }

    // the player turns see-through while invulnerable from a dodge
    private void drawPlayer(final Player player)
    {
        final Vector2 position;
        final Vector2 aim;

        position = player.getPosition();
        aim      = player.getAimDirection();

        if(player.isInvulnerable())
        {
            graphics.setGlobalAlpha(INVULNERABLE_OPACITY);
        }

        if(sprites.containsKey(GameConfig.PLAYER_SPRITE))
        {
            final Image sprite;

            sprite = sprites.get(GameConfig.PLAYER_SPRITE);
            drawSprite(sprite, position, sprite.getWidth() * GameConfig.PLAYER_SPRITE_SCALE);
        }
        else
        {
            graphics.setFill(PLAYER_COLOR);
            fillCircle(position, player.getRadius());

            graphics.setStroke(PLAYER_EDGE_COLOR);
            graphics.setLineWidth(BODY_EDGE_WIDTH);
            strokeCircle(position, player.getRadius());
        }

        graphics.setStroke(POINTER_COLOR);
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

    // one thin coloured ring per status effect, outside the shield ring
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

    // a sprite centred on a point; image smoothing is off, so pixels stay sharp
    private void drawSprite(final Image   sprite,
                            final Vector2 center,
                            final double  size)
    {
        graphics.drawImage(sprite, center.getX() - size / 2.0, center.getY() - size / 2.0, size, size);
    }

    private void drawTexts(final List<FloatingText> texts)
    {
        graphics.setFont(TEXT_FONT);
        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.setTextBaseline(VPos.CENTER);

        for(final FloatingText text : texts)
        {
            graphics.setFill(fade(textColor(text.getKind()), text.getStrength()));
            graphics.fillText(text.getText(), text.getPosition().getX(), text.getPosition().getY());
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

    /*
     * Draws attack shapes. This is the Visitor: each shape's accept() calls
     * back the visit() method for its own kind, so no type checks are
     * needed. It is an inner class because it draws with the renderer's
     * GraphicsContext.
     *
     * A telegraph is drawn as a light fill and an outline, plus a stronger
     * fill that grows from the origin as the wind-up progresses, so the
     * player can see how long they have left.
     */
    private class ShapePainter implements ShapeVisitor
    {
        // passed as the progress for shapes that should not show a fill-up
        static final double NO_PROGRESS = -1.0;

        private Color  fill;
        private Color  edge;
        private Color  progressFill;
        private double progress;

        ShapePainter()
        {
            fill         = Color.TRANSPARENT;
            edge         = Color.TRANSPARENT;
            progressFill = Color.TRANSPARENT;
            progress     = NO_PROGRESS;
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

            graphics.setLineWidth(TELEGRAPH_EDGE_WIDTH);

            for(final AttackShape shape : shapes)
            {
                shape.accept(this);
            }
        }

        @Override
        public void visit(final CircleShape shape)
        {
            graphics.setFill(fill);
            fillCircle(shape.getCenter(), shape.getRadius());
            graphics.setStroke(edge);
            strokeCircle(shape.getCenter(), shape.getRadius());

            if(showsProgress())
            {
                graphics.setFill(progressFill);
                fillCircle(shape.getCenter(), shape.getRadius() * progress);
            }
        }

        @Override
        public void visit(final DonutShape shape)
        {
            final double inner;
            final double outer;

            inner = shape.getInnerRadius();
            outer = shape.getOuterRadius();

            graphics.setFill(fill);
            fillRing(shape.getCenter(), inner, outer);
            graphics.setStroke(edge);
            strokeCircle(shape.getCenter(), inner);

            if(showsProgress())
            {
                graphics.setFill(progressFill);
                fillRing(shape.getCenter(), inner, inner + (outer - inner) * progress);
            }
        }

        @Override
        public void visit(final ConeShape shape)
        {
            graphics.setFill(fill);
            fillCone(shape, shape.getRange());
            graphics.setStroke(edge);
            strokeCone(shape);

            if(showsProgress())
            {
                graphics.setFill(progressFill);
                fillCone(shape, shape.getRange() * progress);
            }
        }

        @Override
        public void visit(final LineShape shape)
        {
            final double halfWidth;

            halfWidth = shape.getHalfWidth();

            // draw in the line's own frame: start at (0, 0), running along +x
            graphics.save();
            graphics.translate(shape.getStart().getX(), shape.getStart().getY());
            graphics.rotate(Math.toDegrees(shape.getAngle()));

            graphics.setFill(fill);
            graphics.fillRect(0.0, -halfWidth, shape.getLength(), halfWidth * 2.0);
            graphics.setStroke(edge);
            graphics.strokeRect(0.0, -halfWidth, shape.getLength(), halfWidth * 2.0);

            if(showsProgress())
            {
                graphics.setFill(progressFill);
                graphics.fillRect(0.0, -halfWidth, shape.getLength() * progress, halfWidth * 2.0);
            }

            graphics.restore();
        }

        private boolean showsProgress()
        {
            return progress > 0.0;
        }

        // a ring is an outer circle with an inner circle cut out of it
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
                             range * 2.0, range * 2.0,
                             arcStart(shape), arcExtent(shape), ArcType.ROUND);
        }

        private void strokeCone(final ConeShape shape)
        {
            final double range;

            range = shape.getRange();

            graphics.strokeArc(shape.getOrigin().getX() - range, shape.getOrigin().getY() - range,
                               range * 2.0, range * 2.0,
                               arcStart(shape), arcExtent(shape), ArcType.ROUND);
        }

        /*
         * JavaFX measures arc angles in degrees, turning anticlockwise on
         * screen, while the game's angles turn clockwise (y points down).
         * So the game angle is negated, and the arc starts at the cone's
         * clockwise-most edge.
         */
        private double arcStart(final ConeShape shape)
        {
            return -Math.toDegrees(shape.getDirection() + shape.getHalfAngle());
        }

        private double arcExtent(final ConeShape shape)
        {
            return Math.toDegrees(shape.getHalfAngle() * 2.0);
        }
    }
}
