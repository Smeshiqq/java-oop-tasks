package kriegspiel;

import java.io.PrintStream;
import java.util.List;

/**
 * Движок боя: раунды, исполнение приказов командиров и проверка победы.
 *
 * Движок не зависит от конкретных типов юнитов и тактик: он работает
 * с Unit, Commander и Order через интерфейсы.
 */
public class BattleEngine {

    private final Battlefield field;
    private final Commander redCommander;
    private final Commander blueCommander;
    private final int maxRounds;
    private final PrintStream out;

    public BattleEngine(Battlefield field, Commander redCommander,
                        Commander blueCommander, int maxRounds) {
        this(field, redCommander, blueCommander, maxRounds, System.out);
    }

    public BattleEngine(Battlefield field, Commander redCommander,
                        Commander blueCommander, int maxRounds, PrintStream out) {
        if (field == null || redCommander == null || blueCommander == null || out == null) {
            throw new IllegalArgumentException("Аргументы не могут быть null");
        }
        if (maxRounds <= 0) {
            throw new IllegalArgumentException("Число раундов должно быть положительным");
        }
        this.field = field;
        this.redCommander = redCommander;
        this.blueCommander = blueCommander;
        this.maxRounds = maxRounds;
        this.out = out;
    }

    /** Запускает бой и возвращает победителя (или null, если лимит раундов вышел). */
    public Side run() {
        out.println("Красные: " + redCommander.name());
        out.println("Синие: " + blueCommander.name());
        field.displayTo(out);

        for (int round = 1; round <= maxRounds; round++) {
            out.println();
            out.println("--- Раунд " + round + " ---");

            executeOrders(Side.RED, redCommander);
            Side winner = winner();
            if (winner != null) {
                field.displayTo(out);
                announce(winner);
                return winner;
            }

            executeOrders(Side.BLUE, blueCommander);
            field.displayTo(out);

            winner = winner();
            if (winner != null) {
                announce(winner);
                return winner;
            }
        }

        out.println("Лимит раундов исчерпан: победителя нет.");
        return null;
    }

    private void executeOrders(Side side, Commander commander) {
        List<PlannedOrder> plans = commander.issueOrders(field, side);
        for (PlannedOrder plan : plans) {
            if (plan == null || plan.unit() == null || plan.order() == null) {
                continue;
            }
            if (!plan.unit().isAlive()) {
                continue;
            }
            out.println("  " + plan.unit().getName() + ": " + plan.order().description());
            plan.order().execute(field, plan.unit());
        }
    }

    private Side winner() {
        boolean redAlive = !field.unitsOfSide(Side.RED).isEmpty();
        boolean blueAlive = !field.unitsOfSide(Side.BLUE).isEmpty();

        if (redAlive && blueAlive) {
            return null;
        }
        if (redAlive) {
            return Side.RED;
        }
        if (blueAlive) {
            return Side.BLUE;
        }
        return null;
    }

    private void announce(Side winner) {
        out.println();
        out.println("Победили " + winner.title() + "!");
    }
}
