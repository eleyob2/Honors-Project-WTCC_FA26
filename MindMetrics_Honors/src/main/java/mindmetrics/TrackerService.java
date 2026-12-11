package mindmetrics;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Coordinates in-memory daily records and persistence, independently of the user interface.
 *
 * Records are indexed by date, so at most one record is retained per date. Successful changes
 * are written through the configured {@link LogRepository}.
 * @author Elnatan Teaghes
 */
public final class TrackerService {
    private final LogRepository repository;
    private final Map<LocalDate, DailyLog> logs = new TreeMap<>();

    /**
     * Loads the repository into a date-indexed tracker.
     *
     * @param repository persistence source and destination
     * @throws IOException if loading fails or the saved data contains duplicate dates
     * @throws NullPointerException if {@code repository} is {@code null}
     */
    public TrackerService(LogRepository repository) throws IOException {
        this.repository = repository;
        for (DailyLog log : repository.load()) {
            if (logs.put(log.getDate(), log) != null) throw new IOException("Duplicate date in saved data: " + log.getDate());
        }
    }

    /** @return a snapshot of all records sorted by date in ascending order */
    public List<DailyLog> getAll() { return new ArrayList<>(logs.values()); }

    /**
     * Adds or replaces the record for the record's date, then persists the complete collection.
     *
     * @param log record to store
     * @throws IOException if the updated collection cannot be persisted
     * @throws NullPointerException if {@code log} is {@code null}
     */
    public void save(DailyLog log) throws IOException {
        logs.put(log.getDate(), log);
        persist();
    }

    /**
     * Moves or replaces a record and persists the change. If persistence fails, the in-memory
     * collection is restored to its state before this call.
     *
     * @param previousDate date under which the existing record is currently stored
     * @param log replacement record, which may use a different date
     * @throws IllegalArgumentException if changing the date would collide with another record
     * @throws IOException if persistence fails; in-memory state is rolled back
     * @throws NullPointerException if either argument is {@code null}
     */
    public void update(LocalDate previousDate, DailyLog log) throws IOException {
        if (!previousDate.equals(log.getDate()) && logs.containsKey(log.getDate())) {
            throw new IllegalArgumentException("There is already an entry for " + log.getDate() + ".");
        }
        DailyLog previous = logs.remove(previousDate);
        logs.put(log.getDate(), log);
        try {
            persist();
        } catch (IOException exception) {
            logs.remove(log.getDate());
            if (previous != null) logs.put(previousDate, previous);
            throw exception;
        }
    }

    /**
     * Removes the record for {@code date}, if present, and persists the remaining records.
     *
     * @param date date to remove
     * @throws IOException if the updated collection cannot be persisted
     * @throws NullPointerException if {@code date} is {@code null}
     */
    public void delete(LocalDate date) throws IOException {
        logs.remove(date);
        persist();
    }

    /**
     * Returns records whose dates fall within the inclusive range.
     *
     * @param start first date to include
     * @param end last date to include
     * @return matching records sorted by date in ascending order; an inverted range returns no records
     * @throws NullPointerException if either bound is {@code null}
     */
    public List<DailyLog> between(LocalDate start, LocalDate end) {
        return logs.values().stream().filter(log -> !log.getDate().isBefore(start) && !log.getDate().isAfter(end))
                .sorted(Comparator.comparing(DailyLog::getDate)).toList();
    }

    private void persist() throws IOException { repository.save(getAll()); }
}
