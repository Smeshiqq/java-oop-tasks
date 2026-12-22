package gc;

/**
 * Общий предок всех стратегий: хранит имя и умеет собирать отчёт.
 * Наследники реализуют сам алгоритм collect().
 */
public abstract class AbstractGCStrategy implements GCStrategy {

    private final String name;

    protected AbstractGCStrategy(String name) {
        this.name = name;
    }

    @Override
    public final String name() {
        return name;
    }

    /** Формирует отчёт по состоянию кучи после сборки. */
    protected CollectionReport report(int bytesBefore, int freedObjects, Heap heap) {
        return new CollectionReport(
                name(),
                freedObjects,
                bytesBefore - heap.usedBytes(),
                heap.objects().size(),
                heap.usedBytes());
    }
}
