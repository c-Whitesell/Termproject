package ca.bcit.comp2522.termproject.mygame.graphics;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

import ca.bcit.comp2522.termproject.mygame.combat.CircularArena;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * Draws the scenery: the starry background, the stone floor of the arena,
 * and its glowing rim. Nothing here affects the game; it is only looks.
 *
 * The floor is a small pixel-art texture of stone tiles, made once for each
 * boss colour and drawn scaled up without smoothing, so it matches the
 * pixel-art sprites. Animated parts (twinkling stars, drifting embers,
 * pulsing runes) are worked out from the time alone, so nothing has to be
 * stored or updated between frames.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class ArenaPainter
{
    private static final Color  SKY_COLOR          = Color.web("#07080d");
    private static final Color  STONE_COLOR        = Color.web("#2a2f3d");
    private static final Color  GROUT_COLOR        = Color.web("#14171f");
    private static final Color  RIM_COLOR          = Color.web("#10131a");
    private static final Color  RIM_EDGE_COLOR     = Color.web("#3b4256");
    private static final Color  CARVING_DARK       = Color.web("#000000", 0.35);
    private static final Color  CARVING_LIGHT      = Color.web("#ffffff", 0.06);
    private static final double PIXEL_SIZE         = 4.0;
    private static final int    TILE_SIZE          = 8;
    private static final double THEME_MIX          = 0.22;
    private static final double STONE_JITTER       = 0.06;
    private static final double RIM_WIDTH          = 16.0;
    private static final double RIM_GLOW_WIDTH     = 10.0;
    private static final int    RUNE_COUNT         = 24;
    private static final double RUNE_SIZE          = 4.0;
    private static final int    RUNE_POINTS        = 4;
    private static final double RUNE_TURN_SPEED    = 0.04;
    private static final int    STAR_COUNT         = 110;
    private static final int    EMBER_COUNT        = 40;
    private static final double EMBER_RISE_SPEED   = 14.0;
    private static final double EMBER_SIZE         = 2.0;
    private static final int    FLOOR_RINGS        = 3;
    private static final long   SCENERY_SEED       = 2522L;

    private final GraphicsContext    graphics;
    private final Map<String, Image> floors;
    private final double[]           starX;
    private final double[]           starY;
    private final double[]           starPhase;
    private final double[]           emberX;
    private final double[]           emberY;

    /**
     * Builds a painter and places the stars and embers.
     *
     * @param graphics where to draw
     * @throws IllegalArgumentException if graphics is null
     */
    public ArenaPainter(final GraphicsContext graphics)
    {
        final Random random;

        if(graphics == null)
        {
            throw new IllegalArgumentException("The graphics must not be null");
        }

        this.graphics  = graphics;
        this.floors    = new HashMap<>();
        this.starX     = new double[STAR_COUNT];
        this.starY     = new double[STAR_COUNT];
        this.starPhase = new double[STAR_COUNT];
        this.emberX    = new double[EMBER_COUNT];
        this.emberY    = new double[EMBER_COUNT];

        /* a fixed seed, so the sky looks the same every time */
        random = new Random(SCENERY_SEED);

        for(int i = 0; i < STAR_COUNT; i++)
        {
            starX[i]     = random.nextDouble() * GameConfig.VIRTUAL_WIDTH;
            starY[i]     = random.nextDouble() * GameConfig.VIRTUAL_HEIGHT;
            starPhase[i] = random.nextDouble() * 2.0 * Math.PI;
        }

        for(int i = 0; i < EMBER_COUNT; i++)
        {
            emberX[i] = random.nextDouble() * GameConfig.VIRTUAL_WIDTH;
            emberY[i] = random.nextDouble() * GameConfig.VIRTUAL_HEIGHT;
        }
    }

    /**
     * Draws the sky: dark, with twinkling stars, drifting embers in the
     * theme colour, and a faint glow of that colour behind the arena.
     *
     * @param arena   the arena (the glow is centred on it)
     * @param theme   the current boss's colour
     * @param seconds the time, for animation
     */
    public void paintBackground(final CircularArena arena,
                                final Color         theme,
                                final double        seconds)
    {
        graphics.setFill(SKY_COLOR);
        graphics.fillRect(0.0, 0.0, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);

        graphics.setFill(new RadialGradient(0.0, 0.0, arena.getCenter().getX(), arena.getCenter().getY(),
                                            arena.getRadius() * 2.2, false, CycleMethod.NO_CYCLE,
                                            new Stop(0.0, fade(theme, 0.18)),
                                            new Stop(1.0, Color.TRANSPARENT)));
        graphics.fillRect(0.0, 0.0, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);

        for(int i = 0; i < STAR_COUNT; i++)
        {
            final double twinkle;

            twinkle = 0.25 + 0.35 * (1.0 + Math.sin(seconds * 1.5 + starPhase[i])) / 2.0;
            graphics.setFill(fade(Color.WHITE, twinkle));
            graphics.fillRect(Math.floor(starX[i]), Math.floor(starY[i]), 2.0, 2.0);
        }

        graphics.setFill(fade(theme.brighter(), 0.45));

        for(int i = 0; i < EMBER_COUNT; i++)
        {
            final double y;

            /* embers drift up and wrap around to the bottom */
            y = floorMod(emberY[i] - seconds * EMBER_RISE_SPEED, GameConfig.VIRTUAL_HEIGHT);
            graphics.fillRect(Math.floor(emberX[i] + Math.sin(seconds + i) * 6.0), Math.floor(y),
                              EMBER_SIZE, EMBER_SIZE);
        }
    }

    /**
     * Draws the arena floor: stone tiles tinted by the theme, lit from the
     * centre and darker towards the edge, with carved distance rings.
     *
     * @param arena the arena
     * @param theme the current boss's colour
     */
    public void paintFloor(final CircularArena arena,
                           final Color         theme)
    {
        final Vector2 center;
        final double  radius;

        center = arena.getCenter();
        radius = arena.getRadius();

        graphics.save();
        clipToCircle(center, radius);

        graphics.drawImage(floorTexture(arena, theme),
                           center.getX() - radius, center.getY() - radius, radius * 2.0, radius * 2.0);

        /* light in the middle, shadow at the edge */
        graphics.setFill(new RadialGradient(0.0, 0.0, center.getX(), center.getY(), radius,
                                            false, CycleMethod.NO_CYCLE,
                                            new Stop(0.0, fade(theme.brighter(), 0.16)),
                                            new Stop(0.6, Color.TRANSPARENT),
                                            new Stop(1.0, fade(Color.BLACK, 0.6))));
        graphics.fillRect(center.getX() - radius, center.getY() - radius, radius * 2.0, radius * 2.0);

        paintCarvings(center, radius);
        graphics.restore();
    }

    /**
     * Draws the stone rim around the arena, with a glowing inner edge and
     * runes that pulse and slowly turn.
     *
     * @param arena   the arena
     * @param theme   the current boss's colour
     * @param seconds the time, for animation
     */
    public void paintRim(final CircularArena arena,
                         final Color         theme,
                         final double        seconds)
    {
        final Vector2 center;
        final double  radius;
        final double  pulse;

        center = arena.getCenter();
        radius = arena.getRadius();
        pulse  = (1.0 + Math.sin(seconds * 2.0)) / 2.0;

        graphics.setStroke(RIM_COLOR);
        graphics.setLineWidth(RIM_WIDTH);
        strokeCircle(center, radius + RIM_WIDTH / 2.0);

        graphics.setStroke(RIM_EDGE_COLOR);
        graphics.setLineWidth(2.0);
        strokeCircle(center, radius + RIM_WIDTH);

        graphics.setStroke(fade(theme.brighter(), 0.15 + 0.15 * pulse));
        graphics.setLineWidth(RIM_GLOW_WIDTH);
        strokeCircle(center, radius);

        graphics.setStroke(fade(theme.brighter().brighter(), 0.85));
        graphics.setLineWidth(2.0);
        strokeCircle(center, radius);

        paintRunes(center, radius + RIM_WIDTH / 2.0, theme, seconds);
    }

    /* small diamonds around the rim, each pulsing a little after the one before */
    private void paintRunes(final Vector2 center,
                            final double  radius,
                            final Color   theme,
                            final double  seconds)
    {
        for(int i = 0; i < RUNE_COUNT; i++)
        {
            final double  angle;
            final Vector2 spot;
            final double  glow;

            angle = i * 2.0 * Math.PI / RUNE_COUNT + seconds * RUNE_TURN_SPEED;
            spot  = center.add(Vector2.fromAngle(angle).multiply(radius));
            glow  = 0.35 + 0.65 * (1.0 + Math.sin(seconds * 2.5 - i * 0.6)) / 2.0;

            graphics.setFill(fade(theme.brighter().brighter(), glow));
            /* a diamond: top, right, bottom and left points */
            graphics.fillPolygon(new double[] { spot.getX(), spot.getX() + RUNE_SIZE,
                                                spot.getX(), spot.getX() - RUNE_SIZE },
                                 new double[] { spot.getY() - RUNE_SIZE, spot.getY(),
                                                spot.getY() + RUNE_SIZE, spot.getY() },
                                 RUNE_POINTS);
        }
    }

    /* rings and a cross cut into the floor: a dark line with a light line below it */
    private void paintCarvings(final Vector2 center,
                               final double  radius)
    {
        graphics.setLineWidth(2.0);

        for(int ring = 1; ring < FLOOR_RINGS; ring++)
        {
            graphics.setStroke(CARVING_DARK);
            strokeCircle(center, radius * ring / FLOOR_RINGS);
            graphics.setStroke(CARVING_LIGHT);
            strokeCircle(center.add(0.0, 2.0), radius * ring / FLOOR_RINGS);
        }

        graphics.setStroke(CARVING_DARK);
        graphics.strokeLine(center.getX() - radius, center.getY(), center.getX() + radius, center.getY());
        graphics.strokeLine(center.getX(), center.getY() - radius, center.getX(), center.getY() + radius);
    }

    /* made the first time a colour is needed, then reused */
    private Image floorTexture(final CircularArena arena,
                               final Color         theme)
    {
        final String key;

        key = theme.toString();

        if(!floors.containsKey(key))
        {
            floors.put(key, buildFloorTexture((int) Math.ceil(arena.getRadius() * 2.0 / PIXEL_SIZE), theme));
        }

        return floors.get(key);
    }

    /*
     * Stone tiles laid like bricks (every other row shifted by half a tile),
     * with dark grout between them. Each tile, and each pixel in it, is a
     * slightly different shade, so the floor does not look flat.
     */
    private static Image buildFloorTexture(final int   size,
                                           final Color theme)
    {
        final WritableImage image;
        final PixelWriter   pixels;
        final Random        random;
        final Color         stone;

        image  = new WritableImage(size, size);
        pixels = image.getPixelWriter();
        random = new Random(SCENERY_SEED);
        stone  = STONE_COLOR.interpolate(theme, THEME_MIX);

        for(int y = 0; y < size; y++)
        {
            final int row;
            final int shift;

            row   = y / TILE_SIZE;
            shift = (row % 2) * TILE_SIZE / 2;

            for(int x = 0; x < size; x++)
            {
                final int    column;
                final double tileShade;

                column    = (x + shift) / TILE_SIZE;
                tileShade = new Random(row * 7919L + column * 104729L).nextDouble() * STONE_JITTER * 2.0;

                if(y % TILE_SIZE == 0 || (x + shift) % TILE_SIZE == 0)
                {
                    pixels.setColor(x, y, GROUT_COLOR);
                }
                else
                {
                    pixels.setColor(x, y, shade(stone, tileShade - STONE_JITTER +
                                                       (random.nextDouble() - 0.5) * STONE_JITTER));
                }
            }
        }

        return image;
    }

    private void clipToCircle(final Vector2 center,
                              final double  radius)
    {
        graphics.beginPath();
        graphics.arc(center.getX(), center.getY(), radius, radius, 0.0, 360.0);
        graphics.closePath();
        graphics.clip();
    }

    private void strokeCircle(final Vector2 center,
                              final double  radius)
    {
        graphics.strokeOval(center.getX() - radius, center.getY() - radius, radius * 2.0, radius * 2.0);
    }

    /* lighter for positive amounts, darker for negative ones */
    private static Color shade(final Color  color,
                               final double amount)
    {
        return new Color(clamp(color.getRed() + amount),
                         clamp(color.getGreen() + amount),
                         clamp(color.getBlue() + amount),
                         1.0);
    }

    private static Color fade(final Color  color,
                              final double opacity)
    {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), clamp(opacity));
    }

    private static double clamp(final double value)
    {
        return Math.max(0.0, Math.min(1.0, value));
    }

    private static double floorMod(final double value,
                                   final double modulus)
    {
        return ((value % modulus) + modulus) % modulus;
    }
}
