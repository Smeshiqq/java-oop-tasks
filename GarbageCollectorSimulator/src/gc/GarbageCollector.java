package gc;

/**
 * Контекст, который вызывает выбранную стратегию сборки.
 *
 * Хранит ссылку на интерфейс GCStrategy, поэтому алгоритм можно
 * заменить во время работы (полиморфизм).
 */
public class GarbageCollector {

    private GCStrategy strategy;

    public GarbageCollector(GCStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Стратегия не может быть null");
        }
        this.strategy = strategy;
    }

    public void setStrategy(GCStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Стратегия не может быть null");
        }
        this.strategy = strategy;
    }

    public GCStrategy strategy() {
        return strategy;
    }

    public CollectionReport collect(Heap heap) {
        return strategy.collect(heap);
    }
}
