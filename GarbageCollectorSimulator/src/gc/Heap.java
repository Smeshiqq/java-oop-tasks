package gc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Модель кучи: объекты, корни (ссылки из стека/статики) и лимит памяти.
 *
 * Куча не знает, какой алгоритм сборки используется. Она только хранит
 * объекты и даёт коллекторам безопасные операции: удалить объект,
 * сбросить пометки, получить список объектов и корней.
 */
public class Heap {

    private final int capacity;
    private final List<HeapObject> objects = new ArrayList<>();
    private final List<HeapObject> roots = new ArrayList<>();
    private int nextId = 1;

    public Heap(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Ёмкость кучи должна быть положительной");
        }
        this.capacity = capacity;
    }

    public int capacity() {
        return capacity;
    }

    public int usedBytes() {
        int used = 0;
        for (HeapObject object : objects) {
            used += object.size();
        }
        return used;
    }

    public int freeBytes() {
        return capacity - usedBytes();
    }

    /**
     * Выделяет объект заданного размера.
     *
     * @return новый объект или null, если в куче не хватает места
     */
    public HeapObject allocate(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Размер объекта должен быть положительным");
        }
        if (usedBytes() + size > capacity) {
            return null;
        }

        HeapObject object = new HeapObject(nextId++, size);
        objects.add(object);
        return object;
    }

    public void addRoot(HeapObject object) {
        if (object == null) {
            throw new IllegalArgumentException("Корень не может быть null");
        }
        if (!roots.contains(object)) {
            roots.add(object);
        }
    }

    public void removeRoot(HeapObject object) {
        roots.remove(object);
    }

    /** Копия списка: снаружи нельзя менять внутреннее состояние кучи. */
    public List<HeapObject> roots() {
        return Collections.unmodifiableList(new ArrayList<>(roots));
    }

    /** Копия списка объектов. */
    public List<HeapObject> objects() {
        return Collections.unmodifiableList(new ArrayList<>(objects));
    }

    public boolean contains(HeapObject object) {
        return objects.contains(object);
    }

    public void clearMarks() {
        for (HeapObject object : objects) {
            object.setMarked(false);
        }
    }

    /** Удаляет объект из кучи (используется сборщиками мусора). */
    public void removeObject(HeapObject object) {
        objects.remove(object);
        roots.remove(object);
    }
}
