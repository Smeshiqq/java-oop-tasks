package gc;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Mark-and-Sweep: объекты, достижимые из корней, помечаются, все
 * остальные удаляются.
 *
 * Такой сборщик корректно собирает и циклические ссылки: цикл, недостижимый
 * из корней, не будет помечен и уйдёт целиком.
 */
public class MarkSweepGC extends AbstractGCStrategy {

    public MarkSweepGC() {
        super("Mark-and-Sweep");
    }

    @Override
    public CollectionReport collect(Heap heap) {
        int bytesBefore = heap.usedBytes();

        // 1. Снять старые пометки и пометить всё, что достижимо из корней.
        heap.clearMarks();
        Deque<HeapObject> stack = new ArrayDeque<>(heap.roots());

        while (!stack.isEmpty()) {
            HeapObject object = stack.pop();
            if (object.isMarked()) {
                continue;
            }
            object.setMarked(true);
            for (HeapObject reference : object.references()) {
                if (!reference.isMarked()) {
                    stack.push(reference);
                }
            }
        }

        // 2. Всё непомеченное - мусор.
        List<HeapObject> garbage = new ArrayList<>();
        for (HeapObject object : heap.objects()) {
            if (!object.isMarked()) {
                garbage.add(object);
            }
        }
        for (HeapObject object : garbage) {
            heap.removeObject(object);
        }

        return report(bytesBefore, garbage.size(), heap);
    }
}
