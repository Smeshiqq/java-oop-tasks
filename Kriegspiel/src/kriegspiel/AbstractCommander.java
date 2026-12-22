package kriegspiel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Общая логика командиров: поиск врагов и доступных клеток для хода.
 * Конкретные стратегии наследуются от этого класса.
 */
public abstract class AbstractCommander implements Commander {

    protected List<Unit> enemiesOf(Battlefield field, Side side) {
        return field.unitsOfSide(side.opposite());
    }

    protected Unit nearestEnemy(Unit unit, List<Unit> enemies) {
        return enemies.stream()
                .min(Comparator
                        .comparingInt((Unit enemy) -> unit.getPosition().distanceTo(enemy.getPosition()))
                        .thenComparingInt(Unit::getHealth))
                .orElse(null);
    }

    /** Свободные клетки в пределах дальности хода юнита. */
    protected List<Position> reachableCells(Battlefield field, Unit unit) {
        List<Position> result = new ArrayList<>();
        int range = unit.getMoveRange();

        for (int dx = -range; dx <= range; dx++) {
            for (int dy = -range; dy <= range; dy++) {
                if (Math.abs(dx) + Math.abs(dy) == 0
                        || Math.abs(dx) + Math.abs(dy) > range) {
                    continue;
                }
                Position candidate = new Position(
                        unit.getPosition().x() + dx,
                        unit.getPosition().y() + dy);
                if (field.isFree(candidate)) {
                    result.add(candidate);
                }
            }
        }
        return result;
    }

    protected int distanceToNearestEnemy(Position from, List<Unit> enemies) {
        int best = Integer.MAX_VALUE;
        for (Unit enemy : enemies) {
            int distance = from.distanceTo(enemy.getPosition());
            if (distance < best) {
                best = distance;
            }
        }
        return best;
    }
}
