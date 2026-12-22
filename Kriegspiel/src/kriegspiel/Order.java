package kriegspiel;

/**
 * Приказ юниту. Интерфейс позволяет добавлять новые действия (например,
 * "окопаться" или "лечиться") без изменения движка боя.
 */
public interface Order {

    /** Выполнить приказ для указанного юнита. */
    void execute(Battlefield field, Unit unit);

    /** Описание приказа для журнала. */
    String description();
}
