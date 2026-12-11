package mindmetrics;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Swing user interface for the MindMetrics educational habit tracker.
 *
 * The application reads and writes profiles and daily records under the local {@code data}
 * directory. It is intended for reflection and education, not medical guidance.
 * @author Elnatan Teaghes, and AI for Java Swing code generation
 */
public final class MindMetricsApp {
    private final JFrame frame = new JFrame("MindMetrics | Daily habit tracker");
    private final CardLayout screenLayout = new CardLayout();
    private final JPanel screens = new JPanel(screenLayout);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Date", "Sleep (h)", "Exercise (min)", "Water (mL)", "Study (h)", "Stress / 5", "Mood / 5"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final UserAccountRepository accountRepository;
    private final DefaultListModel<UserAccount> accountListModel = new DefaultListModel<>();
    private final JList<UserAccount> accountList = new JList<>(accountListModel);
    private final JTextField loginIdField = new JTextField(18);
    private final JLabel currentUserLabel = new JLabel();
    private TrackerService tracker;
    private UserAccount activeAccount;

    private MindMetricsApp() throws IOException {
        accountRepository = new UserAccountRepository(Path.of("data", "users"));
        accountRepository.importLegacyData(Path.of("data", "mindmetrics.csv"));
        buildWindow();
        showLoginScreen();
    }

    /**
     * Schedules application startup on Swing's event-dispatch thread.
     *
     * @param args command-line arguments; currently unused
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new MindMetricsApp();
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(null, "Could not load the data file:\n" + exception.getMessage(),
                        "MindMetrics could not start", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void buildWindow() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1020, 620);
        frame.setMinimumSize(new Dimension(840, 500));
        frame.setLocationRelativeTo(null);

        screens.add(buildLoginScreen(), "login");
        screens.add(buildDashboard(), "dashboard");
        frame.setContentPane(screens);
        frame.setVisible(true);
    }

    private JPanel buildLoginScreen() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        JLabel heading = new JLabel("MindMetrics  |  Sign in or create a local account");
        heading.setFont(heading.getFont().deriveFont(21f));
        root.add(heading, BorderLayout.NORTH);

        accountList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        accountList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && accountList.getSelectedValue() != null) {
                loginIdField.setText(accountList.getSelectedValue().getUserId());
            }
        });

        JPanel accountsPanel = new JPanel(new BorderLayout(8, 8));
        accountsPanel.add(new JLabel("Existing accounts on this computer"), BorderLayout.NORTH);
        accountsPanel.add(new JScrollPane(accountList), BorderLayout.CENTER);

        JPanel signInPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        signInPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        signInPanel.add(new JLabel("Enter your unique user ID to access your saved records."));
        signInPanel.add(loginIdField);
        JButton login = new JButton("Log in");
        JButton create = new JButton("Create account");
        login.addActionListener(event -> loginAccount());
        create.addActionListener(event -> createAccount());
        signInPanel.add(login);
        signInPanel.add(create);
        signInPanel.add(new JLabel("Profiles are stored locally and are not password-protected."));

        JPanel center = new JPanel(new GridLayout(1, 2, 20, 0));
        center.add(accountsPanel);
        center.add(signInPanel);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildDashboard() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        JLabel heading = new JLabel("MindMetrics  |  Record habits, review patterns");
        heading.setFont(heading.getFont().deriveFont(21f));
        currentUserLabel.setHorizontalAlignment(JLabel.RIGHT);
        JButton logout = new JButton("Log out");
        logout.addActionListener(event -> logout());
        JPanel accountActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accountActions.add(currentUserLabel);
        accountActions.add(logout);
        header.add(heading, BorderLayout.WEST);
        header.add(accountActions, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton add = new JButton("Add day");
        JButton edit = new JButton("Edit selected");
        JButton delete = new JButton("Delete selected");
        JButton weekly = new JButton("7-day summary");
        JButton study = new JButton("Missing-data study");
        add.addActionListener(event -> editLog(null));
        edit.addActionListener(event -> editSelected());
        delete.addActionListener(event -> deleteSelected());
        weekly.addActionListener(event -> showWeekly());
        study.addActionListener(event -> showStudy());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(add); actions.add(edit); actions.add(delete); actions.add(weekly); actions.add(study);
        root.add(actions, BorderLayout.SOUTH);

        return root;
    }

    private void refreshAccounts() {
        accountListModel.clear();
        try {
            for (UserAccount account : accountRepository.listAccounts()) accountListModel.addElement(account);
        } catch (IOException exception) {
            showError("Could not load local accounts: " + exception.getMessage());
        }
    }

    private void showLoginScreen() {
        tracker = null;
        activeAccount = null;
        tableModel.setRowCount(0);
        loginIdField.setText("");
        refreshAccounts();
        screenLayout.show(screens, "login");
    }

    private void loginAccount() {
        String userId = loginIdField.getText().trim();
        if (userId.isEmpty() && accountList.getSelectedValue() != null) {
            userId = accountList.getSelectedValue().getUserId();
        }
        try {
            openAccount(accountRepository.login(userId));
        } catch (IOException | IllegalArgumentException exception) {
            showError("Could not log in: " + exception.getMessage());
        }
    }

    private void createAccount() {
        JTextField userId = new JTextField(18);
        JTextField displayName = new JTextField(18);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        addRow(form, "Unique user ID", userId);
        addRow(form, "Display name", displayName);
        int answer = JOptionPane.showConfirmDialog(frame, form, "Create local account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;
        try {
            UserAccount account = accountRepository.createAccount(userId.getText(), displayName.getText());
            openAccount(account);
        } catch (IOException | IllegalArgumentException exception) {
            showError("Could not create account: " + exception.getMessage());
        }
    }

    private void openAccount(UserAccount account) throws IOException {
        TrackerService loadedTracker = new TrackerService(
                new LogRepository(accountRepository.getDailyLogFile(account)));
        activeAccount = account;
        tracker = loadedTracker;
        currentUserLabel.setText(activeAccount.getDisplayName() + " (@" + activeAccount.getUserId() + ")");
        refresh();
        screenLayout.show(screens, "dashboard");
    }

    private void logout() {
        showLoginScreen();
    }

    private void refresh() {
        tableModel.setRowCount(0);
        if (tracker == null) return;
        for (DailyLog log : tracker.getAll()) {
            tableModel.addRow(new Object[] {log.getDate(), log.getSleepHours(), log.getExerciseMinutes(),
                    log.getWaterMilliliters(), log.getStudyHours(), log.getStressRating(), log.getMoodRating()});
        }
    }

    private void editSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { showError("Select a day first."); return; }
        int row = table.convertRowIndexToModel(viewRow);
        LocalDate date = LocalDate.parse(tableModel.getValueAt(row, 0).toString());
        tracker.getAll().stream().filter(log -> log.getDate().equals(date)).findFirst().ifPresent(this::editLog);
    }

    private void editLog(DailyLog existing) {
        JTextField date = field(existing == null ? LocalDate.now().toString() : existing.getDate().toString());
        JTextField sleep = field(existing == null ? "" : Double.toString(existing.getSleepHours()));
        JTextField exercise = field(existing == null ? "" : Integer.toString(existing.getExerciseMinutes()));
        JTextField water = field(existing == null ? "" : Integer.toString(existing.getWaterMilliliters()));
        JTextField study = field(existing == null ? "" : Double.toString(existing.getStudyHours()));
        JTextField stress = field(existing == null ? "" : Integer.toString(existing.getStressRating()));
        JTextField mood = field(existing == null ? "" : Integer.toString(existing.getMoodRating()));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        addRow(form, "Date (YYYY-MM-DD)", date);
        addRow(form, "Sleep (hours, 0-24)", sleep);
        addRow(form, "Exercise (minutes, 0-1440)", exercise);
        addRow(form, "Water (mL, 0-20000)", water);
        addRow(form, "Study (hours, 0-24)", study);
        addRow(form, "Stress rating (1-5)", stress);
        addRow(form, "Mood rating (1-5)", mood);
        int answer = JOptionPane.showConfirmDialog(frame, form, existing == null ? "Add daily log" : "Edit daily log",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;
        try {
            DailyLog log = new DailyLog(LocalDate.parse(date.getText().trim()),
                    Double.parseDouble(sleep.getText().trim()), Integer.parseInt(exercise.getText().trim()),
                    Integer.parseInt(water.getText().trim()), Double.parseDouble(study.getText().trim()),
                    Integer.parseInt(stress.getText().trim()), Integer.parseInt(mood.getText().trim()));
            if (existing == null) tracker.save(log);
            else tracker.update(existing.getDate(), log);
            refresh();
        } catch (RuntimeException | IOException exception) {
            showError("Please check the date and values. " + exception.getMessage());
        }
    }

    private void deleteSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { showError("Select a day first."); return; }
        int row = table.convertRowIndexToModel(viewRow);
        LocalDate date = LocalDate.parse(tableModel.getValueAt(row, 0).toString());
        int choice = JOptionPane.showConfirmDialog(frame, "Delete the entry for " + date + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try { tracker.delete(date); refresh(); }
        catch (IOException exception) { showError("Could not save the change: " + exception.getMessage()); }
    }

    private void showWeekly() {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(6);
        String report = WeeklyAnalytics.summarize(tracker.between(start, end), start, end);
        JOptionPane.showMessageDialog(frame, new JScrollPane(textArea(report)), "7-day summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showStudy() {
        JOptionPane.showMessageDialog(frame, new JScrollPane(textArea(MissingDataStudy.run(tracker.getAll()))),
                "Missing-data study using current CSV", JOptionPane.INFORMATION_MESSAGE);
    }

    private static javax.swing.JTextArea textArea(String value) {
        javax.swing.JTextArea area = new javax.swing.JTextArea(value, 20, 76);
        area.setEditable(false);
        area.setCaretPosition(0);
        return area;
    }

    private static JTextField field(String value) { return new JTextField(value, 18); }
    private static void addRow(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label)); panel.add(field);
    }
    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "MindMetrics", JOptionPane.WARNING_MESSAGE);
    }
}
