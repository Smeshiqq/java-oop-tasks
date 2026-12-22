package gc;

/** Простые проверки сборщика мусора (без внешних библиотек). */
public class GarbageCollectorTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testCapacity();
        testMarkSweepCollectsUnreachableAndCycles();
        testReferenceCountingFreesChainButNotCycle();
        testStrategyCanBeReplaced();

        System.out.println();
        System.out.println("Пройдено проверок: " + passed + ", провалено: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testCapacity() {
        System.out.println("Куча: ёмкость");

        Heap heap = new Heap(100);
        HeapObject first = heap.allocate(60);
        HeapObject second = heap.allocate(50);

        check("объект в пределах ёмкости выделен", first != null);
        check("объект сверх ёмкости не выделен", second == null);
        check("занято 60 Б, свободно 40 Б",
                heap.usedBytes() == 60 && heap.freeBytes() == 40);
    }

    private static void testMarkSweepCollectsUnreachableAndCycles() {
        System.out.println("Mark-and-Sweep: цепочка и цикл");

        Heap heap = buildDemoHeap();
        GarbageCollector collector = new GarbageCollector(new MarkSweepGC());
        CollectionReport report = collector.collect(heap);

        check("освобождено 4 объекта (цепочка и цикл)",
                report.freedObjects() == 4);
        check("освобождено 168 Б", report.freedBytes() == 168);
        check("осталось 4 достижимых объекта", report.liveObjects() == 4);
        check("осталось занято 184 Б", report.liveBytes() == 184);
    }

    private static void testReferenceCountingFreesChainButNotCycle() {
        System.out.println("Reference Counting: цепочка и цикл");

        Heap heap = buildDemoHeap();
        GarbageCollector collector = new GarbageCollector(new ReferenceCountingGC());
        CollectionReport report = collector.collect(heap);

        check("освобождено 2 объекта (цепочка, но не цикл)",
                report.freedObjects() == 2);
        check("освобождено 104 Б", report.freedBytes() == 104);
        check("цикл остался в куче: 6 объектов", report.liveObjects() == 6);
        check("занято 248 Б", report.liveBytes() == 248);
    }

    private static void testStrategyCanBeReplaced() {
        System.out.println("GarbageCollector: смена стратегии");

        GarbageCollector collector = new GarbageCollector(new MarkSweepGC());
        check("сначала Mark-and-Sweep",
                collector.strategy().name().equals("Mark-and-Sweep"));

        collector.setStrategy(new ReferenceCountingGC());
        check("после setStrategy - Reference Counting",
                collector.strategy().name().equals("Reference Counting"));
    }

    private static Heap buildDemoHeap() {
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

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("  ok   " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name);
        }
    }
}
