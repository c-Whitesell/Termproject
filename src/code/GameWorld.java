import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Everything that exists in the current encounter, and the rules that move
 * it forward one update at a time.
 *
 * Each update runs in a fixed order:
 * 1. the player   - aims, dodges, uses abilities, moves
 * 2. the boss     - changes phase, or starts its next attack when ready
 * 3. statuses     - status effects age and burns deal damage
 * 4. boss attacks - telegraphs track or count down; finished ones land
 * 5. projectiles  - fly; ones touching the boss deal damage
 * 6. effects      - flashes and floating texts fade
 * 7. outcome      - checks whether the player or the boss has been defeated
 *
 * The world never draws anything and never talks to JavaFX nodes: it only
 * reads the input and changes its own state. Renderer and CombatHud show it
 * afterwards.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class GameWorld
{
    // how far damage numbers are spread sideways so they do not overlap
    private static final double TEXT_SPREAD = 30.0;

    // a CircularArena rather than any Arena, because Renderer needs its radius
    // to draw it; other shapes would each need their own drawing code
    private final CircularArena      arena;
    private final BossDefinition     bossDefinition;
    private final Random             random;
    private final List<ActiveAttack> attacks;
    private final List<Projectile>   projectiles;
    private final List<AreaFlash>    flashes;
    private final List<FloatingText> texts;
    private Player                   player;
    private Boss                     boss;
    private EncounterState           state;
    private double                   elapsedSeconds;
    private double                   damageDealt;
    private double                   damageTaken;

    /**
     * Builds the world and starts the encounter.
     *
     * @param arena          the arena to fight in
     * @param bossDefinition the boss to fight
     * @throws IllegalArgumentException if a value is null
     */
    public GameWorld(final CircularArena  arena,
                     final BossDefinition bossDefinition)
    {
        if(arena == null || bossDefinition == null)
        {
            throw new IllegalArgumentException("The arena and boss must not be null");
        }

        this.arena          = arena;
        this.bossDefinition = bossDefinition;
        this.random         = new Random();
        this.attacks        = new ArrayList<>();
        this.projectiles    = new ArrayList<>();
        this.flashes        = new ArrayList<>();
        this.texts          = new ArrayList<>();

        restart();
    }

    /**
     * @return the standard circular arena in the middle of the screen
     */
    public static CircularArena createStandardArena()
    {
        return new CircularArena(new Vector2(GameConfig.ARENA_CENTER_X, GameConfig.ARENA_CENTER_Y),
                                 GameConfig.ARENA_RADIUS);
    }

    /**
     * Starts the encounter again from the beginning: a fresh player and
     * boss, and nothing else in the arena.
     */
    public void restart()
    {
        attacks.clear();
        projectiles.clear();
        flashes.clear();
        texts.clear();

        player = new Player(arena.getCenter().add(0.0, GameConfig.PLAYER_START_OFFSET),
                            AbilityLibrary.createStarterBar());
        boss   = bossDefinition.createBoss(arena.getCenter());
        state  = EncounterState.IN_PROGRESS;

        elapsedSeconds = 0.0;
        damageDealt    = 0.0;
        damageTaken    = 0.0;
    }

    /**
     * Moves the world forward by one update. Once the encounter is over,
     * only the effects keep fading, and Enter restarts it.
     *
     * @param seconds the length of the update
     * @param input   what the player is pressing
     */
    public void update(final double     seconds,
                       final InputState input)
    {
        if(state != EncounterState.IN_PROGRESS)
        {
            if(input.wasPressed(Controls.RESTART))
            {
                restart();
            }

            updateEffects(seconds);
            return;
        }

        elapsedSeconds += seconds;

        player.update(seconds, input, this);
        boss.update(seconds, this);
        updateStatusEffects(seconds);
        updateAttacks(seconds);
        updateProjectiles(seconds);
        updateEffects(seconds);
        checkOutcome();
    }

    /**
     * Starts a boss attack aimed from the boss's attack origin.
     *
     * @param definition the attack to start
     */
    public void startAttack(final AttackDefinition definition)
    {
        attacks.add(new ActiveAttack(definition, boss.getAttackOrigin(),
                                     player.getPosition(), random));
    }

    /**
     * Adds a player projectile to the arena.
     *
     * @param projectile the projectile
     */
    public void addProjectile(final Projectile projectile)
    {
        projectiles.add(projectile);
    }

    /**
     * Hits an area with a player ability: shows a flash and damages the boss
     * if its hitbox is inside the area.
     *
     * @param shapes the area that was hit
     * @param damage the damage to deal
     */
    public void strikeBoss(final List<AttackShape> shapes,
                           final double            damage)
    {
        final boolean hit;

        flashes.add(new AreaFlash(shapes, true));

        hit = shapes.stream()
                    .anyMatch(shape -> shape.hits(boss.getHitboxCenter(), boss.getRadius()));

        if(hit)
        {
            damageBoss(damage);
        }
    }

    /**
     * @return the arena
     */
    public CircularArena getArena()
    {
        return arena;
    }

    /**
     * @return the player
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * @return the boss
     */
    public Boss getBoss()
    {
        return boss;
    }

    /**
     * @return whether the fight is going on, won or lost
     */
    public EncounterState getState()
    {
        return state;
    }

    /**
     * @return seconds since the encounter started
     */
    public double getElapsedSeconds()
    {
        return elapsedSeconds;
    }

    /**
     * @return the total damage the player has dealt to the boss
     */
    public double getDamageDealt()
    {
        return damageDealt;
    }

    /**
     * @return the total damage the player has taken
     */
    public double getDamageTaken()
    {
        return damageTaken;
    }

    /**
     * @return the shared source of randomness
     */
    public Random getRandom()
    {
        return random;
    }

    /**
     * @return the boss attacks in progress (read-only)
     */
    public List<ActiveAttack> getAttacks()
    {
        return Collections.unmodifiableList(attacks);
    }

    /**
     * @return the projectiles in flight (read-only)
     */
    public List<Projectile> getProjectiles()
    {
        return Collections.unmodifiableList(projectiles);
    }

    /**
     * @return the hit flashes still showing (read-only)
     */
    public List<AreaFlash> getFlashes()
    {
        return Collections.unmodifiableList(flashes);
    }

    /**
     * @return the floating texts still showing (read-only)
     */
    public List<FloatingText> getTexts()
    {
        return Collections.unmodifiableList(texts);
    }

    /*
     * Counts every boss attack down. Attacks whose wind-up is over land:
     * they hit the player if the player is in a zone (also applying their
     * status effect unless the hit was dodged), leave a flash, and are
     * removed. An iterator is used so that attacks can be removed safely
     * while looping over the list.
     */
    private void updateAttacks(final double seconds)
    {
        final Iterator<ActiveAttack> iterator;

        iterator = attacks.iterator();

        while(iterator.hasNext())
        {
            final ActiveAttack attack;

            attack = iterator.next();
            attack.update(seconds, player.getPosition(), random);

            if(attack.isReadyToResolve())
            {
                if(attack.hits(player.getPosition(), player.getRadius()))
                {
                    hitPlayer(attack.getDefinition());
                }

                flashes.add(new AreaFlash(attack.getShapes(), false));
                iterator.remove();
            }
        }
    }

    // moves projectiles; removes ones that hit the boss, leave the arena or expire
    private void updateProjectiles(final double seconds)
    {
        final Iterator<Projectile> iterator;

        iterator = projectiles.iterator();

        while(iterator.hasNext())
        {
            final Projectile projectile;

            projectile = iterator.next();
            projectile.update(seconds);

            if(projectile.touches(boss))
            {
                damageBoss(projectile.getDamage());
                iterator.remove();
            }
            else if(projectile.isExpired() || !arena.contains(projectile.getPosition(), 0.0))
            {
                iterator.remove();
            }
        }
    }

    private void updateEffects(final double seconds)
    {
        flashes.forEach(flash -> flash.update(seconds));
        flashes.removeIf(AreaFlash::isExpired);

        texts.forEach(text -> text.update(seconds));
        texts.removeIf(FloatingText::isExpired);
    }

    // burns tick on both sides; the damage numbers show where it came from
    private void updateStatusEffects(final double seconds)
    {
        final double playerBurn;
        final double bossBurn;

        playerBurn = player.updateStatusEffects(seconds);
        bossBurn   = boss.updateStatusEffects(seconds);

        if(playerBurn > 0.0)
        {
            damageTaken += playerBurn;
            addText(player.getPosition(), "-" + formatNumber(playerBurn), FloatingText.Kind.PLAYER_DAMAGE);
        }

        if(bossBurn > 0.0)
        {
            damageDealt += bossBurn;
            addText(boss.getHitboxCenter(), formatNumber(bossBurn), FloatingText.Kind.BOSS_DAMAGE);
        }
    }

    private void checkOutcome()
    {
        if(player.isDefeated())
        {
            state = EncounterState.PLAYER_DEFEATED;
            attacks.clear();
        }
        else if(boss.isDefeated())
        {
            state = EncounterState.BOSS_DEFEATED;
            attacks.clear();
        }
    }

    private void damageBoss(final double damage)
    {
        final double dealt;

        dealt        = boss.takeDamage(damage);
        damageDealt += dealt;

        if(dealt > 0.0)
        {
            addText(boss.getHitboxCenter(), formatNumber(dealt), FloatingText.Kind.BOSS_DAMAGE);
        }
    }

    // a landed boss attack: damage first, then its status effect
    private void hitPlayer(final AttackDefinition attack)
    {
        final boolean landed;

        landed = damagePlayer(attack.getDamage());

        if(landed && attack.hasEffect())
        {
            final StatusEffect effect;

            effect = attack.createEffect();
            player.applyStatus(effect);
            addText(player.getPosition().add(0.0, -TEXT_SPREAD), effect.getType().getLabel(),
                    FloatingText.Kind.INFO);
        }
    }

    /*
     * Shows what happened: dodged, damaged, and/or partly absorbed by a
     * shield. Returns false if the hit was dodged.
     */
    private boolean damagePlayer(final double damage)
    {
        final double shieldBefore;
        final double lost;

        if(player.isInvulnerable())
        {
            addText(player.getPosition(), "Dodged!", FloatingText.Kind.INFO);
            return false;
        }

        shieldBefore = player.getShield();
        lost         = player.takeDamage(damage);
        damageTaken += lost;

        if(lost > 0.0)
        {
            addText(player.getPosition(), "-" + formatNumber(lost), FloatingText.Kind.PLAYER_DAMAGE);
        }

        if(player.getShield() < shieldBefore)
        {
            addText(player.getPosition().add(0.0, -TEXT_SPREAD), "Absorbed", FloatingText.Kind.INFO);
        }

        return true;
    }

    // places the text a little to the side at random, so repeated hits stay readable
    private void addText(final Vector2           position,
                         final String            text,
                         final FloatingText.Kind kind)
    {
        final double offset;

        offset = (random.nextDouble() - 0.5) * TEXT_SPREAD;

        texts.add(new FloatingText(position.add(offset, 0.0), text, kind));
    }

    private static String formatNumber(final double value)
    {
        return String.valueOf(Math.round(value));
    }
}
