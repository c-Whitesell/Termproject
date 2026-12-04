package ca.bcit.comp2522.termproject.mygame.attacks;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

import ca.bcit.comp2522.termproject.mygame.combat.CircularArena;
import ca.bcit.comp2522.termproject.mygame.combat.StatusEffect;
import ca.bcit.comp2522.termproject.mygame.combat.StatusType;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * Reads a boss from a text file, so bosses can be designed and tuned without
 * changing any Java code.
 *
 * The file is made of sections. Each starts with a header in square brackets
 * and holds "key: value" lines. Blank lines and lines starting with # are
 * ignored (only whole lines, so colours such as #8a3324 still work).
 * <pre>
 * [boss]              name, health, hitbox, size, opening, color (optional),
 *                     description (optional), milestone (optional yes/no),
 *                     speed (optional, for scripted moves),
 *                     sprite (optional, a file in src/resources/sprites without .txt)
 * [phase]             name, health (share of max health at which it starts),
 *                     attacks (comma separated) and/or script, pace (optional),
 *                     combos (optional, e.g. "a + b | c + d"), combo chance (optional)
 * [attack some_id]    name, shape, targeting, damage, windup, recovery,
 *                     effect (optional), lethal (optional yes/no)
 * </pre>
 * A script is a comma-separated list of steps, run in order and repeated:
 * <pre>
 *   a + b      start attacks a and b together
 *   move X Y   walk to X, Y (relative to the arena centre; Y grows downwards)
 *   wait S     do nothing for S seconds
 * </pre>
 * Shapes:    circle R | self_circle R | donut INNER OUTER | cone HALF_ANGLE RANGE |
 *            line LENGTH HALF_WIDTH | spokes COUNT LENGTH HALF_WIDTH [ANGLE] |
 *            ring_circles COUNT DISTANCE R | scatter COUNT R
 * Targeting: snapshot | track LOCK_SECONDS | fixed
 * Effects:   burn DAMAGE_PER_SECOND SECONDS | vulnerable SHARE SECONDS | slow SHARE SECONDS
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class BossLoader
{
    private static final char   COMMENT_START    = '#';
    private static final char   KEY_SEPARATOR    = ':';
    private static final String LIST_SEPARATOR   = ",";
    private static final String COMBO_SEPARATOR  = "\\|";
    private static final String GROUP_SEPARATOR  = "\\+";
    private static final String WHITESPACE       = "\\s+";
    private static final String BOSS_SECTION     = "boss";
    private static final String PHASE_SECTION    = "phase";
    private static final String ATTACK_SECTION   = "attack";
    private static final String DEFAULT_COLOR    = "#7a3b55";
    private static final String YES              = "yes";
    private static final String NO               = "no";
    private static final String MOVE_STEP        = "move";
    private static final String WAIT_STEP        = "wait";
    private static final String COLOR_PATTERN    = "#[0-9a-fA-F]{6}";
    private static final double DEFAULT_PACE     = 1.0;
    private static final double NO_COMBOS        = 0.0;

    private BossLoader()
    {
    }

    /**
     * Loads a boss from a file.
     *
     * @param path  the file to read
     * @param arena the arena the boss will fight in (scattered attacks need it)
     * @return the boss definition
     * @throws BossDataException if the file is missing, unreadable or not in the expected format
     */
    public static BossDefinition loadFile(final String        path,
                                          final CircularArena arena) throws BossDataException
    {
        try(Scanner scanner = new Scanner(new File(path), StandardCharsets.UTF_8))
        {
            return load(scanner, arena, path);
        }
        catch(final IOException e)
        {
            throw new BossDataException("The boss file " + path + " could not be read", e);
        }
    }

    /**
     * Loads a boss from any text source, such as a file or a string in a test.
     *
     * @param scanner    reads the text
     * @param arena      the arena the boss will fight in
     * @param sourceName a name for the source, used in error messages
     * @return the boss definition
     * @throws BossDataException if the text is not in the expected format
     */
    public static BossDefinition load(final Scanner       scanner,
                                      final CircularArena arena,
                                      final String        sourceName) throws BossDataException
    {
        final List<Section>                 sections;
        final List<Section>                 phaseSections;
        final Map<String, AttackDefinition> attacks;
        final List<BossPhase>               phases;
        Section                             bossSection;

        sections      = readSections(scanner, sourceName);
        phaseSections = new ArrayList<>();
        attacks       = new LinkedHashMap<>();
        phases        = new ArrayList<>();
        bossSection   = null;

        for(final Section section : sections)
        {
            if(section.kind.equals(BOSS_SECTION))
            {
                if(bossSection != null)
                {
                    throw section.error("there is more than one [boss] section");
                }

                bossSection = section;
            }
            else if(section.kind.equals(PHASE_SECTION))
            {
                phaseSections.add(section);
            }
            else if(section.kind.equals(ATTACK_SECTION))
            {
                if(section.id.isEmpty() || attacks.containsKey(section.id))
                {
                    throw section.error("every attack needs its own id, e.g. [attack fire_ring]");
                }

                attacks.put(section.id, buildAttack(section, arena));
            }
            else
            {
                throw section.error("unknown section [" + section.kind + "]");
            }
        }

        if(bossSection == null || phaseSections.isEmpty())
        {
            throw new BossDataException(sourceName + " needs a [boss] section and at least one [phase]");
        }

        for(final Section section : phaseSections)
        {
            phases.add(buildPhase(section, attacks));
        }

        /* highest threshold first, so the phases are in the order they happen */
        phases.sort(Comparator.comparingDouble(BossPhase::getHealthThreshold).reversed());

        return buildBoss(bossSection, phases);
    }

    /* splits the text into sections of key-value pairs */
    private static List<Section> readSections(final Scanner scanner,
                                              final String  sourceName) throws BossDataException
    {
        final List<Section> sections;
        Section             current;
        int                 lineNumber;

        sections   = new ArrayList<>();
        current    = null;
        lineNumber = 0;

        while(scanner.hasNextLine())
        {
            final String line;

            lineNumber++;
            line = scanner.nextLine().trim();

            if(line.isEmpty() || line.charAt(0) == COMMENT_START)
            {
                continue;
            }

            if(line.charAt(0) == '[' && line.charAt(line.length() - 1) == ']')
            {
                current = new Section(line.substring(1, line.length() - 1), sourceName, lineNumber);
                sections.add(current);
            }
            else if(current == null)
            {
                throw new BossDataException(sourceName + " line " + lineNumber +
                                            ": expected a [section] header first");
            }
            else
            {
                current.addLine(line, lineNumber);
            }
        }

        return sections;
    }

    private static BossDefinition buildBoss(final Section         section,
                                            final List<BossPhase> phases) throws BossDataException
    {
        final String         color;
        BossDefinition       boss;

        color = section.optionalText("color", DEFAULT_COLOR);

        if(!color.matches(COLOR_PATTERN))
        {
            throw section.error("color must look like #8a3324");
        }

        try
        {
            boss = new BossDefinition(section.text("name"),
                                      section.number("health"),
                                      section.number("hitbox"),
                                      section.number("size"),
                                      section.number("opening"),
                                      color,
                                      section.optionalText("description", ""),
                                      phases);
        }
        catch(final IllegalArgumentException e)
        {
            throw section.error(e.getMessage());
        }

        boss = boss.withMilestone(section.yesNo("milestone"));

        if(section.has("speed"))
        {
            boss = boss.withMoveSpeed(section.number("speed"));
        }

        boss = boss.withSprite(section.optionalText("sprite", ""));

        section.checkAllKeysUsed();

        return boss;
    }

    private static BossPhase buildPhase(final Section                       section,
                                        final Map<String, AttackDefinition> attacks) throws BossDataException
    {
        final double                       pace;
        final List<AttackDefinition>       phaseAttacks;
        final List<List<AttackDefinition>> combos;
        final List<ScriptStep>             script;
        final BossPhase                    phase;

        pace         = section.optionalNumber("pace", DEFAULT_PACE);
        phaseAttacks = new ArrayList<>();
        combos       = new ArrayList<>();
        script       = new ArrayList<>();

        if(section.has("attacks"))
        {
            phaseAttacks.addAll(lookUpAttacks(section, section.text("attacks").split(LIST_SEPARATOR),
                                              attacks, pace));
        }

        if(section.has("script"))
        {
            for(final String step : section.text("script").split(LIST_SEPARATOR))
            {
                script.add(parseStep(section, step.trim(), attacks, pace));
            }
        }

        if(section.has("combos"))
        {
            for(final String combo : section.text("combos").split(COMBO_SEPARATOR))
            {
                combos.add(lookUpAttacks(section, combo.split(GROUP_SEPARATOR), attacks, pace));
            }
        }

        try
        {
            phase = new BossPhase(section.text("name"),
                                  section.number("health"),
                                  phaseAttacks,
                                  combos,
                                  section.optionalNumber("combo chance", NO_COMBOS),
                                  script);
        }
        catch(final IllegalArgumentException e)
        {
            throw section.error(e.getMessage());
        }

        section.checkAllKeysUsed();

        return phase;
    }

    /* one script step: "move X Y", "wait S", or attacks joined by "+" */
    private static ScriptStep parseStep(final Section                       section,
                                        final String                        step,
                                        final Map<String, AttackDefinition> attacks,
                                        final double                        pace) throws BossDataException
    {
        final String[] parts;

        parts = step.split(WHITESPACE);

        try
        {
            if(parts[0].equals(MOVE_STEP))
            {
                section.expectCount(parts, 3, "move X Y");
                return new MoveStep(new Vector2(section.parse(parts[1]), section.parse(parts[2])));
            }

            if(parts[0].equals(WAIT_STEP))
            {
                section.expectCount(parts, 2, "wait SECONDS");
                return new WaitStep(section.parse(parts[1]) * pace);
            }
        }
        catch(final IllegalArgumentException e)
        {
            throw section.error("bad script step \"" + step + "\": " + e.getMessage());
        }

        return new AttackStep(lookUpAttacks(section, step.split(GROUP_SEPARATOR), attacks, pace));
    }

    private static List<AttackDefinition> lookUpAttacks(final Section                       section,
                                                        final String[]                      ids,
                                                        final Map<String, AttackDefinition> attacks,
                                                        final double                        pace) throws BossDataException
    {
        final List<AttackDefinition> found;

        found = new ArrayList<>();

        for(final String rawId : ids)
        {
            final String id;

            id = rawId.trim();

            if(!attacks.containsKey(id))
            {
                throw section.error("unknown attack \"" + id + "\"");
            }

            try
            {
                found.add(attacks.get(id).withPace(pace));
            }
            catch(final IllegalArgumentException e)
            {
                throw section.error(e.getMessage());
            }
        }

        return found;
    }

    private static AttackDefinition buildAttack(final Section       section,
                                                final CircularArena arena) throws BossDataException
    {
        final String[]         targeting;
        final ShapeFactory     shapes;
        final Targeting        type;
        final double           lockSeconds;
        AttackDefinition       attack;

        shapes    = parseShape(section, arena);
        targeting = section.text("targeting").split(WHITESPACE);

        switch(targeting[0])
        {
            case "snapshot":
                type        = Targeting.SNAPSHOT_PLAYER;
                lockSeconds = 0.0;
                break;

            case "track":
                section.expectCount(targeting, 2, "targeting: track LOCK_SECONDS");
                type        = Targeting.TRACK_PLAYER;
                lockSeconds = section.parse(targeting[1]);
                break;

            case "fixed":
                type        = Targeting.FIXED;
                lockSeconds = 0.0;
                break;

            default:
                throw section.error("targeting must be snapshot, track or fixed");
        }

        try
        {
            attack = new AttackDefinition(section.text("name"),
                                          type,
                                          shapes,
                                          section.number("damage"),
                                          section.number("windup"),
                                          lockSeconds,
                                          section.number("recovery"),
                                          parseEffect(section));
        }
        catch(final IllegalArgumentException e)
        {
            throw section.error(e.getMessage());
        }

        if(section.yesNo("lethal"))
        {
            attack = attack.asLethal();
        }

        section.checkAllKeysUsed();

        return attack;
    }

    private static ShapeFactory parseShape(final Section       section,
                                           final CircularArena arena) throws BossDataException
    {
        final String[]     parts;
        final ShapeFactory factory;

        parts = section.text("shape").split(WHITESPACE);

        switch(parts[0])
        {
            case "circle":
                section.expectCount(parts, 2, "shape: circle RADIUS");
                factory = ShapeFactories.circleOnTarget(section.parse(parts[1]));
                break;

            case "self_circle":
                section.expectCount(parts, 2, "shape: self_circle RADIUS");
                factory = ShapeFactories.circleOnOrigin(section.parse(parts[1]));
                break;

            case "spokes":
                factory = parseSpokes(section, parts);
                break;

            case "ring_circles":
                section.expectCount(parts, 4, "shape: ring_circles COUNT DISTANCE RADIUS");
                factory = ShapeFactories.ringOfCircles((int) section.parse(parts[1]),
                                                       section.parse(parts[2]),
                                                       section.parse(parts[3]));
                break;

            case "donut":
                section.expectCount(parts, 3, "shape: donut INNER OUTER");
                factory = ShapeFactories.donutOnOrigin(section.parse(parts[1]), section.parse(parts[2]));
                break;

            case "cone":
                section.expectCount(parts, 3, "shape: cone HALF_ANGLE RANGE");
                factory = ShapeFactories.coneTowardTarget(section.parse(parts[1]), section.parse(parts[2]));
                break;

            case "line":
                section.expectCount(parts, 3, "shape: line LENGTH HALF_WIDTH");
                factory = ShapeFactories.lineTowardTarget(section.parse(parts[1]), section.parse(parts[2]));
                break;

            case "scatter":
                section.expectCount(parts, 3, "shape: scatter COUNT RADIUS");
                factory = ShapeFactories.scatter(arena, (int) section.parse(parts[1]), section.parse(parts[2]));
                break;

            default:
                throw section.error("shape must be circle, self_circle, donut, cone, line, " +
                                    "spokes, ring_circles or scatter");
        }

        /*
         * build the shape once now, so bad sizes are reported while loading
         * instead of in the middle of a fight
         */
        try
        {
            factory.create(arena.getCenter(), arena.getCenter().add(1.0, 0.0), new Random());
        }
        catch(final IllegalArgumentException e)
        {
            throw section.error("bad shape size: " + e.getMessage());
        }

        return factory;
    }

    /* spokes at a random angle, or at a fixed angle if a fourth number is given */
    private static ShapeFactory parseSpokes(final Section  section,
                                            final String[] parts) throws BossDataException
    {
        if(parts.length == 5)
        {
            return ShapeFactories.spokesAt((int) section.parse(parts[1]),
                                           section.parse(parts[2]),
                                           section.parse(parts[3]),
                                           section.parse(parts[4]));
        }

        section.expectCount(parts, 4, "shape: spokes COUNT LENGTH HALF_WIDTH [ANGLE]");

        return ShapeFactories.spokes((int) section.parse(parts[1]),
                                     section.parse(parts[2]),
                                     section.parse(parts[3]));
    }

    private static StatusEffect parseEffect(final Section section) throws BossDataException
    {
        final String[]   parts;
        final StatusType type;

        if(!section.has("effect"))
        {
            return null;
        }

        parts = section.text("effect").split(WHITESPACE);
        section.expectCount(parts, 3, "effect: burn|vulnerable|slow STRENGTH SECONDS");

        try
        {
            type = StatusType.valueOf(parts[0].toUpperCase());
            return new StatusEffect(type, section.parse(parts[1]), section.parse(parts[2]));
        }
        catch(final IllegalArgumentException e)
        {
            throw section.error("bad effect \"" + section.text("effect") + "\"");
        }
    }

    /*
     * One [section] of the file and its key-value lines. It remembers which
     * keys were read, so a misspelled key is reported instead of being
     * silently ignored.
     */
    private static class Section
    {
        private final String              kind;
        private final String              id;
        private final String              sourceName;
        private final int                 lineNumber;
        private final Map<String, String> values;
        private final Set<String>         usedKeys;

        Section(final String header,
                final String sourceName,
                final int    lineNumber)
        {
            final String[] parts;

            parts           = header.trim().split(WHITESPACE, 2);
            this.kind       = parts[0].toLowerCase();
            this.id         = parts.length > 1 ? parts[1].trim() : "";
            this.sourceName = sourceName;
            this.lineNumber = lineNumber;
            this.values     = new LinkedHashMap<>();
            this.usedKeys   = new HashSet<>();
        }

        void addLine(final String line,
                     final int    number) throws BossDataException
        {
            final int    separator;
            final String key;

            separator = line.indexOf(KEY_SEPARATOR);

            if(separator < 0)
            {
                throw new BossDataException(sourceName + " line " + number +
                                            ": expected \"key: value\"");
            }

            key = line.substring(0, separator).trim().toLowerCase();

            if(values.containsKey(key))
            {
                throw new BossDataException(sourceName + " line " + number +
                                            ": \"" + key + "\" appears twice");
            }

            values.put(key, line.substring(separator + 1).trim());
        }

        boolean has(final String key)
        {
            return values.containsKey(key);
        }

        String text(final String key) throws BossDataException
        {
            if(!has(key))
            {
                throw error("missing \"" + key + "\"");
            }

            usedKeys.add(key);

            return values.get(key);
        }

        String optionalText(final String key,
                            final String defaultValue) throws BossDataException
        {
            if(has(key))
            {
                return text(key);
            }

            return defaultValue;
        }

        double number(final String key) throws BossDataException
        {
            return parse(text(key));
        }

        double optionalNumber(final String key,
                              final double defaultValue) throws BossDataException
        {
            if(has(key))
            {
                return number(key);
            }

            return defaultValue;
        }

        double parse(final String text) throws BossDataException
        {
            try
            {
                return Double.parseDouble(text);
            }
            catch(final NumberFormatException e)
            {
                throw error("\"" + text + "\" is not a number");
            }
        }

        /* an optional yes/no key; missing means no */
        boolean yesNo(final String key) throws BossDataException
        {
            final String value;

            if(!has(key))
            {
                return false;
            }

            value = text(key).toLowerCase();

            if(value.equals(YES))
            {
                return true;
            }

            if(value.equals(NO))
            {
                return false;
            }

            throw error("\"" + key + "\" must be yes or no");
        }

        void expectCount(final String[] parts,
                         final int      count,
                         final String   format) throws BossDataException
        {
            if(parts.length != count)
            {
                throw error("expected " + format);
            }
        }

        void checkAllKeysUsed() throws BossDataException
        {
            for(final String key : values.keySet())
            {
                if(!usedKeys.contains(key))
                {
                    throw error("unknown key \"" + key + "\"");
                }
            }
        }

        BossDataException error(final String problem)
        {
            final String label;

            if(id.isEmpty())
            {
                label = "[" + kind + "]";
            }
            else
            {
                label = "[" + kind + " " + id + "]";
            }

            return new BossDataException(sourceName + " " + label + " (line " + lineNumber + "): " + problem);
        }
    }
}
