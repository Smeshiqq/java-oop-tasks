package kriegspiel;

/** Кавалерия: быстрая и сильная в ближнем бою, но слабее в защите. */
public class Cavalry extends Unit {

    public Cavalry(String name, Side side) {
        super(name, side, 10, 7, 2, 4, 1);
    }

    @Override
    public String type() {
        return "Кавалерия";
    }

    @Override
    public char symbol() {
        return 'C';
    }
}
