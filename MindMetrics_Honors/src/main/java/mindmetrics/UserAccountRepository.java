package mindmetrics;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;

/** Stores local account profiles and provides an isolated daily-log file for each account. */
public final class UserAccountRepository {
    private static final String PROFILE_HEADER = "MindMetricsAccount1";
    private static final String PROFILE_FILENAME = "account.txt";
    private static final String LOG_FILENAME = "mindmetrics.csv";
    private final Path usersDirectory;

    public UserAccountRepository(Path usersDirectory) {
        this.usersDirectory = usersDirectory;
    }

    public List<UserAccount> listAccounts() throws IOException {
        if (!Files.exists(usersDirectory)) return List.of();
        if (!Files.isDirectory(usersDirectory)) {
            throw new IOException("The accounts path is not a directory: " + usersDirectory);
        }
        List<UserAccount> accounts = new ArrayList<>();
        try (var directories = Files.list(usersDirectory)) {
            for (Path directory : directories.filter(Files::isDirectory).toList()) {
                UserAccount account = readAccount(directory);
                if (!directory.getFileName().toString().equals(account.getUserId())) {
                    throw new IOException("Account folder does not match its saved user ID: " + directory);
                }
                accounts.add(account);
            }
        }
        accounts.sort(Comparator.comparing(UserAccount::getUserId));
        return accounts;
    }

    public UserAccount login(String userId) throws IOException {
        String normalizedId = UserAccount.normalizeUserId(userId);
        Path directory = usersDirectory.resolve(normalizedId);
        Path profile = directory.resolve(PROFILE_FILENAME);
        if (!Files.isRegularFile(profile)) {
            throw new IOException("No account exists for ID \"" + normalizedId + "\". Create an account first.");
        }
        return readAccount(directory);
    }

    public UserAccount createAccount(String userId, String displayName) throws IOException {
        UserAccount account = new UserAccount(userId, displayName);
        Files.createDirectories(usersDirectory);
        Path directory = usersDirectory.resolve(account.getUserId());
        try {
            Files.createDirectory(directory);
        } catch (FileAlreadyExistsException exception) {
            throw new IllegalArgumentException("The user ID \"" + account.getUserId() + "\" is already in use.");
        }

        try {
            writeAccount(directory, account);
            return account;
        } catch (IOException exception) {
            removeIncompleteAccount(directory, exception);
            throw exception;
        }
    }

    public Path getDailyLogFile(UserAccount account) {
        return usersDirectory.resolve(account.getUserId()).resolve(LOG_FILENAME);
    }

    /**
     * Imports the old shared CSV into a one-time "legacy" profile without removing the source file.
     */
    public void importLegacyData(Path legacyFile) throws IOException {
        if (!Files.isRegularFile(legacyFile) || !listAccounts().isEmpty()) return;
        List<DailyLog> oldLogs = new LogRepository(legacyFile).load();
        UserAccount legacyAccount = createAccount("legacy", "Imported data");
        try {
            new LogRepository(getDailyLogFile(legacyAccount)).save(oldLogs);
        } catch (IOException exception) {
            removeIncompleteAccount(usersDirectory.resolve(legacyAccount.getUserId()), exception);
            throw exception;
        }
    }

    private static void writeAccount(Path directory, UserAccount account) throws IOException {
        String encodedDisplayName = Base64.getEncoder().encodeToString(
                account.getDisplayName().getBytes(StandardCharsets.UTF_8));
        Files.write(directory.resolve(PROFILE_FILENAME),
                List.of(PROFILE_HEADER, account.getUserId(), encodedDisplayName),
                StandardCharsets.UTF_8);
    }

    private static UserAccount readAccount(Path directory) throws IOException {
        Path profile = directory.resolve(PROFILE_FILENAME);
        if (!Files.isRegularFile(profile)) {
            throw new IOException("Account profile is missing: " + profile);
        }
        List<String> lines = Files.readAllLines(profile, StandardCharsets.UTF_8);
        if (lines.size() != 3 || !PROFILE_HEADER.equals(lines.get(0))) {
            throw new IOException("Account profile has an unknown or invalid format: " + profile);
        }
        try {
            String displayName = new String(Base64.getDecoder().decode(lines.get(2)), StandardCharsets.UTF_8);
            UserAccount account = new UserAccount(lines.get(1), displayName);
            if (!directory.getFileName().toString().equals(account.getUserId())) {
                throw new IOException("Account folder does not match its saved user ID: " + directory);
            }
            return account;
        } catch (IllegalArgumentException exception) {
            throw new IOException("Invalid account profile: " + profile, exception);
        }
    }

    private static void removeIncompleteAccount(Path directory, IOException cause) {
        for (String filename : List.of(LOG_FILENAME, LOG_FILENAME + ".tmp", PROFILE_FILENAME)) {
            try {
                Files.deleteIfExists(directory.resolve(filename));
            } catch (IOException cleanupException) {
                cause.addSuppressed(cleanupException);
            }
        }
        try {
            Files.deleteIfExists(directory);
        } catch (IOException cleanupException) {
            cause.addSuppressed(cleanupException);
        }
    }
}
