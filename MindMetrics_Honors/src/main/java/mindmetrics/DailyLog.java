package mindmetrics;

import java.time.LocalDate;
import java.util.Objects;

/** One user's locally stored, self-reported daily habit record. */
public final class DailyLog {
    private final LocalDate date;
    private final double sleepHours;
    private final int exerciseMinutes;
    private final int waterMilliliters;
    private final double studyHours;
    private final int stressRating;
    private final int moodRating;

    public DailyLog(LocalDate date, double sleepHours, int exerciseMinutes, int waterMilliliters,
                    double studyHours, int stressRating, int moodRating) {
        this.date = Objects.requireNonNull(date, "Date is required.");
        requireRange("Sleep", sleepHours, 0, 24);
        requireRange("Exercise", exerciseMinutes, 0, 1440);
        requireRange("Water", waterMilliliters, 0, 20000);
        requireRange("Study", studyHours, 0, 24);
        requireRange("Stress rating", stressRating, 1, 5);
        requireRange("Mood rating", moodRating, 1, 5);
        this.sleepHours = sleepHours;
        this.exerciseMinutes = exerciseMinutes;
        this.waterMilliliters = waterMilliliters;
        this.studyHours = studyHours;
        this.stressRating = stressRating;
        this.moodRating = moodRating;
    }

    private static void requireRange(String label, double value, double minimum, double maximum) {
        if (!Double.isFinite(value) || value < minimum || value > maximum) {
            throw new IllegalArgumentException(label + " must be between " + minimum + " and " + maximum + ".");
        }
    }

    public LocalDate getDate() { return date; }
    public double getSleepHours() { return sleepHours; }
    public int getExerciseMinutes() { return exerciseMinutes; }
    public int getWaterMilliliters() { return waterMilliliters; }
    public double getStudyHours() { return studyHours; }
    public int getStressRating() { return stressRating; }
    public int getMoodRating() { return moodRating; }
}
