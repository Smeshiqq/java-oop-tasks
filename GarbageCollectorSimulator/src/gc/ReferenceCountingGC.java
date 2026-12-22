package gc;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Подсчёт ссылок (reference counting).
 *
 * Объект удаляется, если на него не ссылается ни один корень и ни один
 * оставшийся объект. Удаление повторяется каскадом: после удаления
 * объекта счётчики его «детей» уменьшаются.
 *
 * Циклические ссылки такой алгоритм не собирает - это его известное
 * ограничение и хорошая демонстрация отличия от Mark-and-Sweep.
 */
public class ReferenceCountingGC extends AbstractGCStrategy {

    public ReferenceCountingGC() {
        super("Reference Counting");
    }

    @Override
    public CollectionReport collect(Heap heap) {
        int bytesBefore = heap.usedBytes();
        int freed = 0;

        while (true) {
            Map<HeapObject, Integer> incoming = new IdentityHashMap<>();

            for (HeapObject object : heap.objects()) {
                incoming.put(object, 0);
            }
            for (HeapObject root : heap.roots()) {
                incoming.merge(root, 1, Integer::sum);
            }
            for (HeapObject object : heap.objects()) {
                for (HeapObject reference : object.references()) {
                    incoming.merge(reference, 1, Integer::sum);
                }
            }

            List<HeapObject> garbage = new ArrayList<>();
            for (HeapObject object : heap.objects()) {
                if (incoming.getOrDefault(object, 0) == 0) {
                    garbage.add(object);
                }
            }
            if (garbage.isEmpty()) {
                break;
            }

            for (HeapObject object : garbage) {
                heap.removeObject(object);
            }
            freed += garbage.size();
        }

        return report(bytesBefore, freed, heap);
    }
}
