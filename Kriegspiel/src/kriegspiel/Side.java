package kriegspiel;

/** Сторона конфликта. */
public enum Side {
    RED("Красные"),
    BLUE("Синие");

    private final String title;

    Side(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }

    public Side opposite() {
        return this == RED ? BLUE : RED;
    }
}
