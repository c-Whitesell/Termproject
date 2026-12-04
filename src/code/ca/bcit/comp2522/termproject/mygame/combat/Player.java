package ca.bcit.comp2522.termproject.mygame.combat;

import javafx.scene.input.KeyCode;

import ca.bcit.comp2522.termproject.mygame.engine.Controls;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.GameEvent;
import ca.bcit.comp2522.termproject.mygame.engine.InputState;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityBar;
import ca.bcit.comp2522.termproject.mygame.progression.PlayerStats;

/**
 * The character the player controls: walks with WASD, aims with the mouse,
 * dodges with Space and uses abilities with 1-6.
 *
 * Nothing here locks movement: abilities can be used while walking or
 * dodging, and dodging ignores the ability cooldowns.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Player extends Combatant
{
    /*
     * Cooldown is used here as a general countdown timer: "ready" means
     * the dash, the invulnerability or the shield has run out
     */
    private final AbilityBar  abilities;
    private final PlayerStats stats;
    private final Cooldown    dodgeCooldown;
    private final Cooldown    dashTimer;
    private final Cooldown    invulnerableTimer;
    private final Cooldown    shieldTimer;
    private Vector2           aimDirection;
    private Vector2           dodgeDirection;
    private double            shield;

    /**
     * Builds a player with the base stats of a new run, at full health.
     *
     * @param position  where the player starts
     * @param abilities the equipped abilities
     * @throws IllegalArgumentException if abilities is null
     */
    public Player(final Vector2    position,
                  final AbilityBar abilities)
    {
        this(position, abilities, new PlayerStats());
    }

    /**
     * Builds a player at full health, aiming up. Maximum health includes
     * the stats' health bonus.
     *
     * @param position  where the player starts
     * @param abilities the equipped abilities
     * @param stats     the run's stats
     * @throws IllegalArgumentException if abilities or stats is null
     */
    public Player(final Vector2     position,
                  final AbilityBar  abilities,
                  final PlayerStats stats)
    {
        super(position, GameConfig.PLAYER_RADIUS,
              GameConfig.PLAYER_MAX_HEALTH + requireStats(stats).getMaxHealthBonus());

        if(abilities == null)
        {
            throw new IllegalArgumentException("The ability bar must not be null");
        }

        this.abilities         = abilities;
        this.stats             = stats;
        this.dodgeCooldown     = new Cooldown(GameConfig.DODGE_COOLDOWN_SECONDS);
        this.dashTimer         = new Cooldown(GameConfig.DODGE_SECONDS);
        this.invulnerableTimer = new Cooldown(GameConfig.DODGE_INVULNERABLE_SECONDS);
        this.shieldTimer       = new Cooldown(0.0);
        this.aimDirection      = new Vector2(0.0, -1.0);
        this.dodgeDirection    = Vector2.ZERO;
        this.shield            = 0.0;
    }

    /*
     * Checks the stats before the superclass constructor uses them: a call
     * to super(...) must come first, so they cannot be checked in an if
     * statement beforehand.
     */
    private static PlayerStats requireStats(final PlayerStats stats)
    {
        if(stats == null)
        {
            throw new IllegalArgumentException("The stats must not be null");
        }

        return stats;
    }

    /**
     * Moves the player forward by one update: timers, aiming, dodging,
     * abilities and movement, in that order.
     *
     * @param seconds the length of the update
     * @param input   what the player is pressing
     * @param world   the current encounter
     */
    public void update(final double     seconds,
                       final InputState input,
                       final GameWorld  world)
    {
        final Vector2 moveDirection;

        updateTimers(seconds);
        updateAim(input.getMousePosition());

        moveDirection = readMoveDirection(input);

        if(input.wasPressed(Controls.DODGE) && tryDodge(moveDirection))
        {
            world.recordEvent(GameEvent.DODGE);
        }

        for(int slot = 0; slot < AbilityBar.NUM_SLOTS; slot++)
        {
            if(input.wasPressed(Controls.getAbilityKey(slot)))
            {
                abilities.tryActivate(slot, world, this);
            }
        }

        abilities.update(seconds, world, this);
        move(seconds, moveDirection, world);
    }

    /**
     * {@inheritDoc}
     *
     * Does nothing while the player is invulnerable from a dodge. Otherwise
     * Vulnerable makes the damage bigger, damage reduction makes it smaller,
     * then the shield soaks up what it can before health takes the rest.
     */
    @Override
    public double takeDamage(final double amount)
    {
        final double increased;
        final double absorbed;

        if(isInvulnerable())
        {
            return 0.0;
        }

        increased = amount * getStatusEffects().getDamageTakenMultiplier() *
                    (1.0 - stats.getDamageReduction());
        absorbed  = Math.min(shield, increased);
        shield   -= absorbed;

        return getHealth().damage(increased - absorbed);
    }

    /**
     * Takes a lethal hit: unless a dodge makes the player invulnerable, all
     * remaining health is lost, whatever the shield or damage reduction.
     *
     * @return the hit points lost
     */
    public double takeLethalHit()
    {
        if(isInvulnerable())
        {
            return 0.0;
        }

        shield = 0.0;

        return getHealth().damage(getHealth().getCurrent());
    }

    /**
     * Gives the player a shield, replacing any weaker one.
     *
     * @param amount          how much damage it can absorb
     * @param durationSeconds how long it lasts
     */
    public void addShield(final double amount,
                          final double durationSeconds)
    {
        shield = Math.max(shield, amount);
        shieldTimer.start(Math.max(shieldTimer.getRemaining(), durationSeconds));
    }

    /**
     * Teleports towards the mouse, stopping at the boss and the arena edge,
     * and makes the player invulnerable for a moment.
     *
     * @param distance            how far to teleport
     * @param invulnerableSeconds how long the player cannot be hurt
     * @param world               the current encounter
     */
    public void blink(final double    distance,
                      final double    invulnerableSeconds,
                      final GameWorld world)
    {
        final Vector2 target;

        target = pushOutOf(world.getBoss(), getPosition().add(aimDirection.multiply(distance)));

        setPosition(world.getArena().keepInside(target, getRadius()));
        invulnerableTimer.start(Math.max(invulnerableTimer.getRemaining(), invulnerableSeconds));
    }

    /**
     * @return true while a dodge protects the player from damage
     */
    public boolean isInvulnerable()
    {
        return !invulnerableTimer.isReady();
    }

    /**
     * @return true during the dodge dash
     */
    public boolean isDodging()
    {
        return !dashTimer.isReady();
    }

    /**
     * @return the direction of the current (or last) dodge, of length 1
     */
    public Vector2 getDodgeDirection()
    {
        return dodgeDirection;
    }

    /**
     * @return the direction from the player to the mouse, of length 1
     */
    public Vector2 getAimDirection()
    {
        return aimDirection;
    }

    /**
     * @return the damage the shield can still absorb
     */
    public double getShield()
    {
        return shield;
    }

    /**
     * @return the run's stats
     */
    public PlayerStats getStats()
    {
        return stats;
    }

    /**
     * @return the equipped abilities
     */
    public AbilityBar getAbilities()
    {
        return abilities;
    }

    /**
     * @return the dodge cooldown
     */
    public Cooldown getDodgeCooldown()
    {
        return dodgeCooldown;
    }

    private void updateTimers(final double seconds)
    {
        dodgeCooldown.update(seconds);
        dashTimer.update(seconds);
        invulnerableTimer.update(seconds);
        shieldTimer.update(seconds);

        if(shieldTimer.isReady())
        {
            shield = 0.0;
        }
    }

    /* keeps the last aim if the mouse is exactly on the player */
    private void updateAim(final Vector2 mousePosition)
    {
        final Vector2 toMouse;

        toMouse = mousePosition.subtract(getPosition());

        if(toMouse.length() > 0.0)
        {
            aimDirection = toMouse.normalize();
        }
    }

    /*
     * dodges the way the player is walking, or towards the mouse if standing
     * still; returns false if the dodge is still on cooldown
     */
    private boolean tryDodge(final Vector2 moveDirection)
    {
        if(!dodgeCooldown.isReady())
        {
            return false;
        }

        if(moveDirection.length() > 0.0)
        {
            dodgeDirection = moveDirection;
        }
        else
        {
            dodgeDirection = aimDirection;
        }

        dashTimer.start();
        invulnerableTimer.start();
        dodgeCooldown.start();

        return true;
    }

    /*
     * Walks (or dashes, during a dodge), then pushes the player out of the
     * boss's hitbox and back inside the arena.
     */
    private void move(final double    seconds,
                      final Vector2   moveDirection,
                      final GameWorld world)
    {
        final Vector2 velocity;
        final Vector2 moved;

        if(isDodging())
        {
            velocity = dodgeDirection.multiply(GameConfig.DODGE_SPEED);
        }
        else
        {
            /* a slow affects walking but not the dodge dash */
            velocity = moveDirection.multiply(GameConfig.PLAYER_SPEED *
                                              getStatusEffects().getSpeedMultiplier());
        }

        moved = pushOutOf(world.getBoss(), getPosition().add(velocity.multiply(seconds)));

        setPosition(world.getArena().keepInside(moved, getRadius()));
    }

    private Vector2 pushOutOf(final Combatant other,
                              final Vector2   position)
    {
        final Vector2 away;
        final double  minimumDistance;

        away            = position.subtract(other.getHitboxCenter());
        minimumDistance = getRadius() + other.getRadius();

        if(away.length() >= minimumDistance)
        {
            return position;
        }

        if(away.length() == 0.0)
        {
            /* exactly on top: push straight down */
            return other.getHitboxCenter().add(0.0, minimumDistance);
        }

        return other.getHitboxCenter().add(away.normalize().multiply(minimumDistance));
    }

    /*
     * Turns the held movement keys into a direction of length 1 (or zero).
     * Normalizing stops diagonal movement from being faster than straight
     * movement.
     */
    private static Vector2 readMoveDirection(final InputState input)
    {
        final double dx;
        final double dy;

        dx = axis(input, Controls.MOVE_RIGHT, Controls.MOVE_LEFT);
        dy = axis(input, Controls.MOVE_DOWN, Controls.MOVE_UP);

        return new Vector2(dx, dy).normalize();
    }

    /* +1 if only the positive key is held, -1 if only the negative one, else 0 */
    private static double axis(final InputState input,
                               final KeyCode    positive,
                               final KeyCode    negative)
    {
        double value;

        value = 0.0;

        if(input.isHeld(positive))
        {
            value++;
        }

        if(input.isHeld(negative))
        {
            value--;
        }

        return value;
    }
}
