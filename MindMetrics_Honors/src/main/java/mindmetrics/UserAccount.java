package mindmetrics;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * A local MindMetrics profile identified by a unique, case-insensitive user ID.
 *
 * The ID is a profile selector, not a password or secure authentication credential.
 * @author Elnatan Teaghes
 */
public final class UserAccount {
    private static final Pattern USER_ID_PATTERN = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9_-]{2,19}");
    private final String userId;
    private final String displayName;

    /**
     * Creates a profile after normalizing and validating its ID and display name.
     *
     * @param userId unique profile ID; 3-20 letters, digits, hyphens, or underscores
     * @param displayName non-empty display label of at most 40 printable characters
     * @throws NullPointerException if either argument is {@code null}
     * @throws IllegalArgumentException if either argument does not meet its format requirements
     */
    public UserAccount(String userId, String displayName) {
        this.userId = normalizeUserId(userId);
        this.displayName = validateDisplayName(displayName);
    }

    static String normalizeUserId(String userId) {
        Objects.requireNonNull(userId, "User ID is required.");
        String normalized = userId.trim();
        if (!USER_ID_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("User IDs must be 3-20 characters: letters, numbers, hyphens, or underscores.");
        }
        return normalized.toLowerCase(Locale.ROOT);
    }

    private static String validateDisplayName(String displayName) {
        Objects.requireNonNull(displayName, "Display name is required.");
        String normalized = displayName.trim();
        if (normalized.isEmpty() || normalized.length() > 40
                || normalized.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Display names must contain 1-40 printable characters.");
        }
        return normalized;
    }

    /** @return the normalized, lowercase profile ID */
    public String getUserId() { return userId; }
    /** @return the trimmed display name */
    public String getDisplayName() { return displayName; }

    /**
     * Returns a human-readable account label suitable for displaying in the account list.
     *
     * @return the display name followed by the profile ID in {@code (@id)} form
     */
    @Override
    public String toString() {
        return displayName + " (@" + userId + ")";
    }
}
