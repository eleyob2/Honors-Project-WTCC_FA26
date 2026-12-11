package mindmetrics;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes versioned CSV storage for daily logs.
 *
 * The file contains measurement records only; profile and identifying fields are not stored.
 * Writes are staged through a sibling temporary file before replacing the target when possible.
 * @author Elnatan Teaghes
 */
public final class LogRepository {
    private static final String HEADER = "MindMetricsCSV1,date,sleepHours,exerciseMinutes,waterMilliliters,studyHours,stressRating,moodRating";
    private final Path file;

    /**
     * Creates a repository for the given CSV path.
     *
     * @param file target CSV file; its parent directories are created when saving
     * @throws NullPointerException if {@code file} is {@code null}
     */
    public LogRepository(Path file) {
        this.file = file;
    }

    /**
     * Loads and validates every non-empty data row in the CSV file.
     *
     * @return records in file order, or an empty list if the file does not exist
     * @throws IOException if the file cannot be read, has an invalid header, or contains malformed data
     */
    public List<DailyLog> load() throws IOException {
        if (!Files.exists(file)) return new ArrayList<>();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0))) {
            throw new IOException("The data file has an unknown or missing format header.");
        }
        List<DailyLog> logs = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] fields = line.split(",", -1);
            if (fields.length != 7) throw new IOException("Invalid data at line " + (i + 1) + ". Expected 7 fields.");
            try {
                logs.add(new DailyLog(java.time.LocalDate.parse(fields[0]), Double.parseDouble(fields[1]),
                        Integer.parseInt(fields[2]), Integer.parseInt(fields[3]), Double.parseDouble(fields[4]),
                        Integer.parseInt(fields[5]), Integer.parseInt(fields[6])));
            } catch (RuntimeException exception) {
                throw new IOException("Invalid data at line " + (i + 1) + ": " + exception.getMessage(), exception);
            }
        }
        return logs;
    }

    /**
     * Replaces the CSV contents with the supplied records.
     *
     * @param logs records to write, in the order they should appear in the file
     * @throws IOException if the target cannot be written or replaced
     * @throws NullPointerException if {@code logs} or one of its elements is {@code null}
     */
    public void save(List<DailyLog> logs) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (DailyLog log : logs) {
            lines.add(String.join(",", log.getDate().toString(), Double.toString(log.getSleepHours()),
                    Integer.toString(log.getExerciseMinutes()), Integer.toString(log.getWaterMilliliters()),
                    Double.toString(log.getStudyHours()), Integer.toString(log.getStressRating()),
                    Integer.toString(log.getMoodRating())));
        }
        Files.write(temporary, lines, StandardCharsets.UTF_8);
        try {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException exception) {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
