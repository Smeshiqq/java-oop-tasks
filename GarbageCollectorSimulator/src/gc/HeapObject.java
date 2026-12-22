package gc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Объект в моделируемой куче.
 *
 * У объекта есть размер и ссылки на другие объекты. Флаг marked нужен
 * сборщику с маркировкой: он помечает объекты, достижимые из корней.
 */
public class HeapObject {

    private final int id;
    private final int size;
    private final List<HeapObject> references = new ArrayList<>();
    private boolean marked;

    public HeapObject(int id, int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Размер объекта должен быть положительным");
        }
        this.id = id;
        this.size = size;
    }

    public int id() {
        return id;
    }

    public int size() {
        return size;
    }

    /** Добавить ссылку на другой объект. */
    public void addReference(HeapObject target) {
        if (target == null) {
            throw new IllegalArgumentException("Ссылка не может быть null");
        }
        references.add(target);
    }

    /** Ссылки только для чтения: извне нельзя незаметно изменить граф. */
    public List<HeapObject> references() {
        return Collections.unmodifiableList(references);
    }

    public boolean isMarked() {
        return marked;
    }

    public void setMarked(boolean marked) {
        this.marked = marked;
    }

    @Override
    public String toString() {
        return "#" + id + " (" + size + " Б)";
    }
}
