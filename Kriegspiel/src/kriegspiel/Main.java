package kriegspiel;

/** Демонстрация боя: Красные наступают, Синие обороняются. */
public class Main {

    public static void main(String[] args) {
        Battlefield field = createField();
        placeArmies(field);

        System.out.println("Легенда: I/i - пехота, C/c - кавалерия, A/a - артиллерия;");
        System.out.println("заглавные - Красные, строчные - Синие; . - равнина, F - лес, H - холм.");
        System.out.println();

        BattleEngine engine = new BattleEngine(
                field,
                new AggressiveCommander(),
                new CautiousCommander(),
                30);
        engine.run();
    }

    private static Battlefield createField() {
        Battlefield field = new Battlefield(8, 6);

        field.setTerrain(1, 2, Terrain.FOREST);
        field.setTerrain(2, 1, Terrain.FOREST);
        field.setTerrain(3, 1, Terrain.HILL);
        field.setTerrain(4, 2, Terrain.HILL);
        field.setTerrain(3, 3, Terrain.FOREST);
        field.setTerrain(4, 3, Terrain.FOREST);
        field.setTerrain(2, 4, Terrain.HILL);
        field.setTerrain(5, 4, Terrain.FOREST);

        return field;
    }

    private static void placeArmies(Battlefield field) {
        field.placeUnit(new Infantry("Пехота-1", Side.RED), 1, 0);
        field.placeUnit(new Cavalry("Кавалерия-1", Side.RED), 0, 2);
        field.placeUnit(new Artillery("Артиллерия-1", Side.RED), 1, 4);

        field.placeUnit(new Infantry("Пехота-2", Side.BLUE), 6, 5);
        field.placeUnit(new Cavalry("Кавалерия-2", Side.BLUE), 7, 3);
        field.placeUnit(new Artillery("Артиллерия-2", Side.BLUE), 6, 1);
    }
}
