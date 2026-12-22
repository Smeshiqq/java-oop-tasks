package kriegspiel;

import java.util.ArrayList;
import java.util.List;

/**
 * Атакующая тактика: каждый юнит идёт к ближайшему врагу и атакует,
 * как только враг оказывается в зоне поражения.
 */
public class AggressiveCommander extends AbstractCommander {

    @Override
    public String name() {
        return "Атакующий командир";
    }

    @Override
    public List<PlannedOrder> issueOrders(Battlefield field, Side side) {
        List<PlannedOrder> plans = new ArrayList<>();
        List<Unit> enemies = enemiesOf(field, side);

        for (Unit unit : field.unitsOfSide(side)) {
            if (!unit.isAlive()) {
                continue;
            }
            Unit nearest = nearestEnemy(unit, enemies);
            if (nearest == null) {
                continue;
            }

            if (unit.getPosition().distanceTo(nearest.getPosition()) <= unit.getAttackRange()) {
                plans.add(new PlannedOrder(unit, new AttackOrder(nearest)));
            } else {
                Position best = null;
                int bestDistance = Integer.MAX_VALUE;
                for (Position candidate : reachableCells(field, unit)) {
                    int distance = candidate.distanceTo(nearest.getPosition());
                    if (distance < bestDistance) {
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
