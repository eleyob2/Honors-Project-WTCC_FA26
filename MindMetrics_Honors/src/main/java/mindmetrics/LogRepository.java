package mindmetrics;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Versioned CSV storage for daily logs. No profile or identifying fields are stored. */
public final class LogRepository {
    private static final String HEADER = "MindMetricsCSV1,date,sleepHours,exerciseMinutes,waterMilliliters,studyHours,stressRating,moodRating";
    private final Path file;

    public LogRepository(Path file) {
        this.file = file;
    }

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
