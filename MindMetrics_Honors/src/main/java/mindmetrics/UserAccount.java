package mindmetrics;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/** A local MindMetrics profile identified by a unique, case-insensitive user ID. */
public final class UserAccount {
    private static final Pattern USER_ID_PATTERN = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9_-]{2,19}");
    private final String userId;
    private final String displayName;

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

    public String getUserId() { return userId; }
    public String getDisplayName() { return displayName; }

    @Override
    public String toString() {
        return displayName + " (@" + userId + ")";
    }
}
