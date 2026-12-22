package kriegspiel;

/** Приказ атаковать указанного противника. */
public class AttackOrder implements Order {

    private final Unit target;

    public AttackOrder(Unit target) {
        this.target = target;
    }

    @Override
    public void execute(Battlefield field, Unit unit) {
        field.attack(unit, target);
    }

    @Override
    public String description() {
        return "атаковать " + target.getName();
    }

    public Unit target() {
        return target;
    }
}
