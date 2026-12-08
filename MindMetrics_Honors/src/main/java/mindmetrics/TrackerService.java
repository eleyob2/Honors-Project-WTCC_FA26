package mindmetrics;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Coordinates daily logs and keeps persistence separate from the interface. */
public final class TrackerService {
    private final LogRepository repository;
    private final Map<LocalDate, DailyLog> logs = new TreeMap<>();

    public TrackerService(LogRepository repository) throws IOException {
        this.repository = repository;
        for (DailyLog log : repository.load()) {
            if (logs.put(log.getDate(), log) != null) throw new IOException("Duplicate date in saved data: " + log.getDate());
        }
    }

    public List<DailyLog> getAll() { return new ArrayList<>(logs.values()); }

    public void save(DailyLog log) throws IOException {
        logs.put(log.getDate(), log);
        persist();
    }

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

    public void delete(LocalDate date) throws IOException {
        logs.remove(date);
        persist();
    }

    public List<DailyLog> between(LocalDate start, LocalDate end) {
        return logs.values().stream().filter(log -> !log.getDate().isBefore(start) && !log.getDate().isAfter(end))
                .sorted(Comparator.comparing(DailyLog::getDate)).toList();
    }

    private void persist() throws IOException { repository.save(getAll()); }
}
