package gc;

import java.util.List;

/** Консольная демонстрация эмуляции сборщика мусора. */
public class Main {

    public static void main(String[] args) {
        runDemo(new MarkSweepGC());
        System.out.println();
        runDemo(new ReferenceCountingGC());
    }

    private static void runDemo(GCStrategy strategy) {
        Heap heap = buildHeap();

        System.out.println("=== Сборщик: " + strategy.name() + " ===");
        printHeap("Куча до сборки", heap);

        GarbageCollector collector = new GarbageCollector(strategy);
        CollectionReport report = collector.collect(heap);

        System.out.println("Результат: " + report.strategy()
                + " освободил " + report.freedObjects() + " объектов ("
                + report.freedBytes() + " Б)");
        System.out.println("Осталось объектов: " + report.liveObjects()
                + ", занято " + report.liveBytes() + " Б");
        printHeap("Куча после сборки", heap);
    }

    /**
     * Строит одну и ту же кучу для обеих стратегий:
     * - достижимые объекты: root1 -> child -> grandchild и root2;
     * - недостижимая цепочка garbage1 -> garbage2;
     * - недостижимый цикл cycle1 <-> cycle2.
     */
    private static Heap buildHeap() {
        Heap heap = new Heap(512);

        HeapObject root1 = heap.allocate(64);
        HeapObject child = heap.allocate(48);
        HeapObject grandchild = heap.allocate(32);
        root1.addReference(child);
        child.addReference(grandchild);

        HeapObject root2 = heap.allocate(40);
        heap.addRoot(root1);
        heap.addRoot(root2);

        HeapObject garbage1 = heap.allocate(80);
        HeapObject garbage2 = heap.allocate(24);
        garbage1.addReference(garbage2);

        HeapObject cycle1 = heap.allocate(36);
        HeapObject cycle2 = heap.allocate(28);
        cycle1.addReference(cycle2);
        cycle2.addReference(cycle1);

        return heap;
    }

    private static void printHeap(String title, Heap heap) {
        System.out.println(title + " (занято " + heap.usedBytes()
                + " из " + heap.capacity() + " Б):");
        System.out.println("  корни: " + ids(heap.roots()));

        for (HeapObject object : heap.objects()) {
            String refs = object.references().isEmpty()
                    ? ""
                    : " -> " + ids(object.references());
            System.out.println("  " + object + refs);
        }
    }

    private static String ids(List<HeapObject> objects) {
        StringBuilder text = new StringBuilder("[");
        for (int i = 0; i < objects.size(); i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(objects.get(i).id());
        }
        return text.append("]").toString();
    }
}
