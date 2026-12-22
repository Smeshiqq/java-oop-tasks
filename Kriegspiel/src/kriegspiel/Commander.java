package kriegspiel;

import java.util.List;

/**
 * Командир армии: принимает решение, какие приказы отдать своим юнитам.
 *
 * Движок боя работает с этим интерфейсом, поэтому новую тактику можно
 * добавить отдельным классом, не меняя правила боя (принцип открытости-закрытости).
 */
public interface Commander {

    String name();

    /** Формирует список запланированных приказов для юнитов стороны. */
    List<PlannedOrder> issueOrders(Battlefield field, Side side);
}
