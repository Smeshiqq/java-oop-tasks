package kriegspiel;

/** Артиллерия: сильная дальнобойная атака, но медленная и хрупкая. */
public class Artillery extends Unit {

    public Artillery(String name, Side side) {
        super(name, side, 8, 9, 1, 1, 3);
    }

    @Override
    public String type() {
        return "Артиллерия";
    }

    @Override
    public char symbol() {
        return 'A';
    }
}
