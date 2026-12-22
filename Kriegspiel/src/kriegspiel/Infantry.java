package kriegspiel;

/** Пехота: средняя защита, ближний бой, ход на 2 клетки. */
public class Infantry extends Unit {

    public Infantry(String name, Side side) {
        super(name, side, 12, 5, 3, 2, 1);
    }

    @Override
    public String type() {
        return "Пехота";
    }

    @Override
    public char symbol() {
        return 'I';
    }
}
