package kriegspiel;

/** Приказ переместиться в указанную клетку. */
public class MoveOrder implements Order {

    private final Position target;

    public MoveOrder(Position target) {
        this.target = target;
    }

    @Override
    public void execute(Battlefield field, Unit unit) {
        field.moveUnit(unit, target);
    }

    @Override
    public String description() {
        return "переместиться в " + target;
    }

    public Position target() {
        return target;
    }
}
