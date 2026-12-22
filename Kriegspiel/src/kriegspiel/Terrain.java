package kriegspiel;

/** Тип местности и её бонус к защите юнита. */
public enum Terrain {
    PLAIN("равнина", '.', 0),
    FOREST("лес", 'F', 1),
    HILL("холм", 'H', 2);

    private final String title;
    private final char symbol;
    private final int defenseBonus;

    Terrain(String title, char symbol, int defenseBonus) {
        this.title = title;
        this.symbol = symbol;
        this.defenseBonus = defenseBonus;
    }

    public String title() {
        return title;
    }

    public char symbol() {
        return symbol;
    }

    public int defenseBonus() {
        return defenseBonus;
    }
}
