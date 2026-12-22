package kriegspiel;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Поле боя: местность, юниты и правила перемещения/атаки.
 *
 * Поле не знает, как принимаются решения и какие бывают типы юнитов:
 * оно работает с абстрактным Unit и выполняет проверки.
 */
public class Battlefield {

    private final int width;
    private final int height;
    private final Terrain[][] terrain;
    private final Map<Position, Unit> units = new LinkedHashMap<>();

    public Battlefield(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Размеры поля должны быть положительными");
        }
        this.width = width;
        this.height = height;
        this.terrain = new Terrain[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                terrain[x][y] = Terrain.PLAIN;
            }
        }
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public boolean inBounds(Position position) {
        return position != null
                && position.x() >= 0 && position.x() < width
                && position.y() >= 0 && position.y() < height;
    }

    public void setTerrain(int x, int y, Terrain type) {
        Position position = new Position(x, y);
        if (!inBounds(position)) {
            throw new IllegalArgumentException("Клетка вне поля: " + position);
        }
        terrain[x][y] = type;
    }

    public Terrain terrainAt(Position position) {
        if (!inBounds(position)) {
            throw new IllegalArgumentException("Клетка вне поля: " + position);
        }
        return terrain[position.x()][position.y()];
    }

    /** Поставить юнит на поле. Два юнита в одной клетке стоять не могут. */
    public void placeUnit(Unit unit, int x, int y) {
        if (unit == null) {
            throw new IllegalArgumentException("Юнит не может быть null");
        }
        Position position = new Position(x, y);
        if (!inBounds(position)) {
            throw new IllegalArgumentException("Клетка вне поля: " + position);
        }
        if (units.containsKey(position)) {
            throw new IllegalArgumentException("Клетка уже занята: " + position);
        }
        unit.setPosition(position);
        units.put(position, unit);
    }

    public Unit unitAt(Position position) {
        return units.get(position);
    }

    public Unit unitAt(int x, int y) {
        return units.get(new Position(x, y));
    }

    public boolean isFree(Position position) {
        return inBounds(position) && !units.containsKey(position);
    }

    public List<Unit> units() {
        return new ArrayList<>(units.values());
    }

    public List<Unit> unitsOfSide(Side side) {
        List<Unit> result = new ArrayList<>();
        for (Unit unit : units.values()) {
            if (unit.getSide() == side) {
                result.add(unit);
            }
        }
        return result;
    }

    /** Перемещает юнит, если клетка свободна и укладывается в дальность хода. */
    public boolean moveUnit(Unit unit, Position target) {
        if (unit == null || !unit.isAlive() || !inBounds(target)) {
            return false;
        }
        if (units.get(unit.getPosition()) != unit) {
            return false;
        }
        if (!isFree(target)) {
            return false;
        }
        if (unit.getPosition().distanceTo(target) > unit.getMoveRange()) {
            return false;
        }

        units.remove(unit.getPosition());
        unit.setPosition(target);
        units.put(target, unit);
        return true;
    }

    /**
     * Атакует цель. Возвращает нанесённый урон (0, если атака запрещена).
     * Защита цели учитывает бонус местности, на которой она стоит.
     */
    public int attack(Unit attacker, Unit target) {
        if (attacker == null || target == null) {
            return 0;
        }
        if (!attacker.isAlive() || !target.isAlive()) {
            return 0;
        }
        if (attacker.getSide() == target.getSide()) {
            return 0;
        }
        if (units.get(attacker.getPosition()) != attacker) {
            return 0;
        }
        if (units.get(target.getPosition()) != target) {
            return 0;
        }
        if (attacker.getPosition().distanceTo(target.getPosition()) > attacker.getAttackRange()) {
            return 0;
        }

        int damage = Math.max(1,
                attacker.getAttack() - target.effectiveDefense(terrainAt(target.getPosition())));
        target.receiveDamage(damage);

        if (!target.isAlive()) {
            units.remove(target.getPosition());
        }
        return damage;
    }

    /** Печатает поле. Заглавные буквы - Красные, строчные - Синие. */
    public void display() {
        displayTo(System.out);
    }

    /** Печатает поле в указанный поток (удобно для тестов). */
    public void displayTo(PrintStream out) {
        out.print("    ");
        for (int x = 0; x < width; x++) {
            out.print(x + " ");
        }
        out.println();

        for (int y = 0; y < height; y++) {
            out.printf("%2d  ", y);
            for (int x = 0; x < width; x++) {
                Unit unit = units.get(new Position(x, y));
                char symbol;
                if (unit != null) {
                    symbol = unit.symbol();
                    if (unit.getSide() == Side.BLUE) {
                        symbol = Character.toLowerCase(symbol);
                    }
                } else {
                    symbol = terrain[x][y].symbol();
                }
                out.print(symbol + " ");
            }
            out.println();
        }
    }
}
