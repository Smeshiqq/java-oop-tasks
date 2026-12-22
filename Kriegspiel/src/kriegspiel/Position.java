package kriegspiel;

/** Клетка поля: координаты x (столбец) и y (строка). */
public record Position(int x, int y) {

    /** Манхэттенское расстояние - юниты ходят по горизонтали и вертикали. */
    public int distanceTo(Position other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    @Override
    public String toString() {
        return "(" + x + "; " + y + ")";
    }
}
