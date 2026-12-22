package kriegspiel;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;

/** Простые проверки модели боя (без внешних библиотек). */
public class KriegspielTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testUnitHierarchy();
        testMoveAndAttack();
        testTerrainDefense();
        testOrderPolymorphism();
        testCommanders();
        testBattleFinishes();

        System.out.println();
        System.out.println("Пройдено проверок: " + passed + ", провалено: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testUnitHierarchy() {
        System.out.println("Юниты: иерархия и полиморфизм");

        Unit infantry = new Infantry("Пехота-1", Side.RED);
        Unit cavalry = new Cavalry("Кавалерия-1", Side.RED);
        Unit artillery = new Artillery("Артиллерия-1", Side.RED);

        check("пехота: атака 5, защита 3",
                infantry.getAttack() == 5 && infantry.getDefense() == 3);
        check("кавалерия ходит дальше пехоты",
                cavalry.getMoveRange() > infantry.getMoveRange());
        check("артиллерия бьёт на 3 клетки",
                artillery.getAttackRange() == 3);
        check("типы юнитов различаются",
                !infantry.type().equals(cavalry.type())
                        && !cavalry.type().equals(artillery.type()));
    }

    private static void testMoveAndAttack() {
        System.out.println("Поле: ход и атака");

        Battlefield field = new Battlefield(5, 5);
        Unit red = new Infantry("Пехота-1", Side.RED);
        Unit blue = new Infantry("Пехота-2", Side.BLUE);
        field.placeUnit(red, 0, 0);
        field.placeUnit(blue, 2, 0);

        check("ход на соседнюю клетку разрешён",
                field.moveUnit(red, new Position(1, 0)));
        check("юнит оказался в (1; 0)",
                red.getPosition().equals(new Position(1, 0)));
        check("нельзя встать на занятую клетку",
                !field.moveUnit(red, new Position(2, 0)));

        check("атака наносит урон 5 - 3 = 2",
                field.attack(red, blue) == 2);
        check("здоровье цели уменьшилось до 10",
                blue.getHealth() == 10);
    }

    private static void testTerrainDefense() {
        System.out.println("Поле: бонус местности к защите");

        Battlefield field = new Battlefield(5, 5);
        field.setTerrain(2, 0, Terrain.FOREST);

        Unit red = new Artillery("Артиллерия-1", Side.RED);
        Unit blue = new Infantry("Пехота-2", Side.BLUE);
        field.placeUnit(red, 0, 0);
        field.placeUnit(blue, 2, 0);

        // 9 (атака) - (3 защита + 1 лес) = 5
        check("в лесу урон 9 - (3 + 1) = 5",
                field.attack(red, blue) == 5);
        check("здоровье в лесу уменьшилось до 7",
                blue.getHealth() == 7);
    }

    private static void testOrderPolymorphism() {
        System.out.println("Приказы: интерфейс Order");

        Battlefield field = new Battlefield(5, 5);
        Unit red = new Infantry("Пехота-1", Side.RED);
        Unit blue = new Infantry("Пехота-2", Side.BLUE);
        field.placeUnit(red, 0, 0);
        field.placeUnit(blue, 1, 0);

        Order attack = new AttackOrder(blue);
        attack.execute(field, red);
        check("AttackOrder наносит урон", blue.getHealth() == 10);

        Order move = new MoveOrder(new Position(0, 1));
        move.execute(field, red);
        check("MoveOrder перемещает юнит",
                red.getPosition().equals(new Position(0, 1)));
        check("описания приказов не пусты",
                !attack.description().isEmpty() && !move.description().isEmpty());
    }

    private static void testCommanders() {
        System.out.println("Командиры: разные тактики");

        Battlefield field = new Battlefield(5, 5);
        Unit red = new Infantry("Пехота-1", Side.RED);
        Unit blue = new Infantry("Пехота-2", Side.BLUE);
        field.placeUnit(red, 0, 0);
        field.placeUnit(blue, 1, 0);

        Commander aggressive = new AggressiveCommander();
        List<PlannedOrder> aggressivePlans = aggressive.issueOrders(field, Side.RED);
        check("атакующий командир атакует врага рядом",
                aggressivePlans.size() == 1
                        && aggressivePlans.get(0).order() instanceof AttackOrder);

        Battlefield field2 = new Battlefield(5, 5);
        field2.setTerrain(1, 0, Terrain.FOREST);
        Unit red2 = new Infantry("Пехота-1", Side.RED);
        Unit blue2 = new Infantry("Пехота-2", Side.BLUE);
        field2.placeUnit(red2, 0, 0);
        field2.placeUnit(blue2, 3, 0);

        Commander cautious = new CautiousCommander();
        List<PlannedOrder> cautiousPlans = cautious.issueOrders(field2, Side.RED);
        check("осторожный командир идёт в лес",
                cautiousPlans.size() == 1
                        && cautiousPlans.get(0).order() instanceof MoveOrder
                        && ((MoveOrder) cautiousPlans.get(0).order()).target()
                                .equals(new Position(1, 0)));
    }

    private static void testBattleFinishes() {
        System.out.println("Бой: партия доходит до победы");

        Battlefield field = new Battlefield(5, 5);
        field.placeUnit(new Infantry("Пехота-1", Side.RED), 0, 0);
        field.placeUnit(new Infantry("Пехота-2", Side.BLUE), 4, 4);

        PrintStream silent = new PrintStream(OutputStream.nullOutputStream());
        BattleEngine engine = new BattleEngine(
                field, new AggressiveCommander(), new AggressiveCommander(), 50, silent);
        Side winner = engine.run();

        check("у боя есть победитель", winner != null);
        check("у победителя остались юниты",
                !field.unitsOfSide(winner).isEmpty());
        check("у проигравшего юнитов не осталось",
                field.unitsOfSide(winner.opposite()).isEmpty());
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
