package kriegspiel;

/**
 * Абстрактный боевой юнит.
 *
 * Хранит общие для всех юнитов свойства (здоровье, атаку, защиту, дальность
 * хода и атаки), а конкретный тип юнита определяется наследником.
 */
public abstract class Unit {

    private final String name;
    private final Side side;
    private final int maxHealth;
    private final int attack;
    private final int defense;
    private final int moveRange;
    private final int attackRange;
    private int health;
    private Position position;

    protected Unit(String name, Side side, int maxHealth, int attack, int defense,
                   int moveRange, int attackRange) {
        this.name = name;
        this.side = side;
        this.maxHealth = maxHealth;
        this.attack = attack;
        this.defense = defense;
        this.moveRange = moveRange;
        this.attackRange = attackRange;
        this.health = maxHealth;
    }

    /** Название типа юнита: пехота, кавалерия, артиллерия. */
    public abstract String type();

    /** Буква для отрисовки на поле. */
    public abstract char symbol();

    public String getName() {
        return name;
    }

    public Side getSide() {
        return side;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getHealth() {
        return health;
    }

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public int getMoveRange() {
        return moveRange;
    }

    public int getAttackRange() {
        return attackRange;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public void receiveDamage(int damage) {
        health = Math.max(0, health - Math.max(0, damage));
    }

    /** Защита с учётом местности, на которой стоит юнит. */
    public int effectiveDefense(Terrain terrain) {
        return defense + terrain.defenseBonus();
    }

    @Override
    public String toString() {
        return name + " [" + type() + ", " + side.title() + ", HP "
                + health + "/" + maxHealth + ", " + position + "]";
    }
}
