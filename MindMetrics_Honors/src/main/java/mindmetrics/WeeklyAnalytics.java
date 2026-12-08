package mindmetrics;

import java.time.LocalDate;
import java.util.List;
import java.util.function.ToDoubleFunction;

/** Calculates descriptive summaries; it does not make health claims or recommendations. */
public final class WeeklyAnalytics {
    private WeeklyAnalytics() { }

    public static String summarize(List<DailyLog> logs, LocalDate start, LocalDate end) {
        int expected = (int) (end.toEpochDay() - start.toEpochDay() + 1);
        StringBuilder report = new StringBuilder("Period: ").append(start).append(" to ").append(end)
                .append("\nLogged days: ").append(logs.size()).append(" of ").append(expected)
                .append(" (missing days are not treated as zero)\n\n");
        if (logs.isEmpty()) return report.append("No entries in this period.").toString();
        append(report, "Sleep", logs, DailyLog::getSleepHours, "hours");
        append(report, "Exercise", logs, DailyLog::getExerciseMinutes, "minutes");
        append(report, "Water", logs, DailyLog::getWaterMilliliters, "mL");
        append(report, "Study", logs, DailyLog::getStudyHours, "hours");
        append(report, "Stress rating", logs, DailyLog::getStressRating, "/ 5");
        append(report, "Mood rating", logs, DailyLog::getMoodRating, "/ 5");
        report.append("\nThese are descriptive summaries of logged entries, not medical guidance.");
        return report.toString();
    }

    private static void append(StringBuilder report, String label, List<DailyLog> logs,
                               ToDoubleFunction<DailyLog> value, String unit) {
        double average = logs.stream().mapToDouble(value).average().orElse(0);
        report.append(String.format(java.util.Locale.ROOT, "Average %s: %.2f %s%n", label, average, unit));
    }
}
