package gc;

/** Отчёт о результате одной сборки мусора. */
public record CollectionReport(
        String strategy,
        int freedObjects,
        int freedBytes,
        int liveObjects,
        int liveBytes) {
}
