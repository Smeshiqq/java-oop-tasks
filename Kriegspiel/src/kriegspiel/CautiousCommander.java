package kriegspiel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Осторожная тактика: атакует, если враг в зоне поражения, а при движении
 * предпочитает лес и холмы (бонус к защите) и только потом сокращает дистанцию.
 */
public class CautiousCommander extends AbstractCommander {

    @Override
    public String name() {
        return "Осторожный командир";
    }

    @Override
    public List<PlannedOrder> issueOrders(Battlefield field, Side side) {
        List<PlannedOrder> plans = new ArrayList<>();
        List<Unit> enemies = enemiesOf(field, side);

        for (Unit unit : field.unitsOfSide(side)) {
            if (!unit.isAlive()) {
                continue;
            }

            List<Unit> inRange = enemies.stream()
                    .filter(enemy -> unit.getPosition().distanceTo(enemy.getPosition())
                            <= unit.getAttackRange())
                    .sorted(Comparator
                            .comparingInt(Unit::getHealth)
                            .thenComparingInt(enemy -> unit.getPosition().distanceTo(enemy.getPosition())))
                    .toList();

            if (!inRange.isEmpty()) {
                plans.add(new PlannedOrder(unit, new AttackOrder(inRange.get(0))));
            } else if (!enemies.isEmpty()) {
                Position best = null;
                int bestDefense = -1;
                int bestDistance = Integer.MAX_VALUE;

                for (Position candidate : reachableCells(field, unit)) {
                    int defense = field.terrainAt(candidate).defenseBonus();
                    int distance = distanceToNearestEnemy(candidate, enemies);

                    if (defense > bestDefense
                            || (defense == bestDefense && distance < bestDistance)) {
                        bestDefense = defense;
                        bestDistance = distance;
                        best = candidate;
                    }
                }

                if (best != null) {
                    plans.add(new PlannedOrder(unit, new MoveOrder(best)));
                }
            }
        }
        return plans;
    }
}
