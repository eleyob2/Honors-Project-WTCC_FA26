package mindmetrics;

import java.time.LocalDate;
import java.util.Objects;

/**
 * One user's locally stored, self-reported daily habit record.
 *
 * Instances are immutable. The model validates each measurement's supported range but does not
 * assign health meaning to the values.
 * @author Elnatan Teaghes
 */
public final class DailyLog {
    private final LocalDate date;
    private final double sleepHours;
    private final int exerciseMinutes;
    private final int waterMilliliters;
    private final double studyHours;
    private final int stressRating;
    private final int moodRating;

    /**
     * Creates a validated record for one calendar day.
     *
     * @param date calendar date represented by this record
     * @param sleepHours reported sleep, from 0 through 24 hours
     * @param exerciseMinutes reported exercise, from 0 through 1,440 minutes
     * @param waterMilliliters reported water, from 0 through 20,000 milliliters
     * @param studyHours reported study time, from 0 through 24 hours
     * @param stressRating self-reported stress rating, from 1 through 5
     * @param moodRating self-reported mood rating, from 1 through 5
     * @throws NullPointerException if {@code date} is {@code null}
     * @throws IllegalArgumentException if a measurement is non-finite or outside its supported range
     */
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

    /** @return the calendar date represented by this record */
    public LocalDate getDate() { return date; }
    /** @return reported sleep duration in hours */
    public double getSleepHours() { return sleepHours; }
    /** @return reported exercise duration in minutes */
    public int getExerciseMinutes() { return exerciseMinutes; }
    /** @return reported water intake in milliliters */
    public int getWaterMilliliters() { return waterMilliliters; }
    /** @return reported study duration in hours */
    public double getStudyHours() { return studyHours; }
    /** @return self-reported stress rating from 1 through 5 */
    public int getStressRating() { return stressRating; }
    /** @return self-reported mood rating from 1 through 5 */
    public int getMoodRating() { return moodRating; }
}
