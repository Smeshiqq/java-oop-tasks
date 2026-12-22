package kriegspiel;

/** Связка "юнит - приказ": командир планирует действия, движок их исполняет. */
public record PlannedOrder(Unit unit, Order order) {
}
