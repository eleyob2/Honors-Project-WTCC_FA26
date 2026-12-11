package mindmetrics;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * Compares simulated missing-record patterns against a supplied collection of daily logs.
 *
 * The unmasked records form the comparison baseline. This controlled exercise cannot determine
 * the values of unrecorded days or establish how the results generalize to other data.
 * @author Elnatan Teaghes
 */
public final class MissingDataStudy {
    private MissingDataStudy() { }

    private record Metric(String name, String unit, ToDoubleFunction<DailyLog> value) { }

    /**
     * Produces a report for scattered, weekend, and latest-seven-record masking patterns.
     * At least eight records are required; otherwise the report explains the shortfall. For each
     * metric, the report compares the source average, an observed-only average, and an average that
     * treats masked records as zero, along with coverage and absolute error from the source average.
     *
     * @param sourceRecords records used as the full-data baseline
     * @return formatted study report, including a minimum-data message when fewer than eight records exist
     * @throws NullPointerException if the list or one of its records is {@code null}
     */
    public static String run(List<DailyLog> sourceRecords) {
        List<DailyLog> full = sourceRecords.stream()
                .sorted(Comparator.comparing(DailyLog::getDate)).toList();
        if (full.size() < 8) {
            return "MISSING-DATA STUDY\n\nAt least 8 saved daily records are needed to compare the selected missing-data patterns.\n"
                    + "Current record count: " + full.size();
        }
        List<Metric> metrics = List.of(
                new Metric("Sleep", "hours", DailyLog::getSleepHours),
                new Metric("Exercise", "minutes", DailyLog::getExerciseMinutes),
                new Metric("Water", "mL", DailyLog::getWaterMilliliters),
                new Metric("Study", "hours", DailyLog::getStudyHours),
                new Metric("Stress", "/5", DailyLog::getStressRating),
                new Metric("Mood", "/5", DailyLog::getMoodRating));
        StringBuilder out = new StringBuilder("MISSING-DATA STUDY: CURRENT CSV\n")
                .append(full.size()).append(" saved records, from ").append(full.get(0).getDate())
                .append(" through ").append(full.get(full.size() - 1).getDate()).append(".\n")
                .append("The current CSV averages are the comparison baseline. Rows are then masked to simulate missing logs.\n")
                .append("Coverage-aware means the observed average is shown with its coverage; no missing values are guessed.\n\n")
                .append(String.format("%-9s %-16s %8s %18s %18s %12s%n", "Metric", "Masked pattern", "Coverage",
                        "Observed (|error|)", "Zero-fill (|error|)", "Baseline"));
        for (Metric metric : metrics) {
            double reference = average(full, metric.value());
            for (String scenario : List.of("Scattered", "Weekends", "Last 7")) {
                List<DailyLog> observed = new ArrayList<>();
                for (int index = 0; index < full.size(); index++) {
                    if (!isMasked(full.get(index), index, full.size(), scenario)) observed.add(full.get(index));
                }
                double coverage = 100.0 * observed.size() / full.size();
                double observedMean = average(observed, metric.value());
                double zeroFilled = observedMean * observed.size() / full.size();
                out.append(String.format(java.util.Locale.ROOT, "%-9s %-16s %7.1f%% %8.2f (%5.2f) %8.2f (%5.2f) %8.2f %s%n",
                        metric.name(), scenario, coverage, observedMean, Math.abs(observedMean - reference),
                        zeroFilled, Math.abs(zeroFilled - reference), reference, metric.unit()));
            }
        }
        out.append("\nErrors are absolute differences from the current CSV baseline, in each metric's units. ")
                .append("A smaller error here does not prove the same method will work better on other data.\n")
                .append("Limit: masking records from this file creates a controlled comparison, but the file itself may not represent unknown days or other people.");
        return out.toString();
    }

    private static boolean isMasked(DailyLog log, int sortedIndex, int count, String scenario) {
        LocalDate date = log.getDate();
        return switch (scenario) {
            case "Scattered" -> sortedIndex % 4 == 1;
            case "Weekends" -> date.getDayOfWeek().getValue() >= 6;
            case "Last 7" -> sortedIndex >= count - 7;
            default -> false;
        };
    }

    private static double average(List<DailyLog> logs, ToDoubleFunction<DailyLog> value) {
        return logs.stream().mapToDouble(value).average().orElse(0);
    }
}
