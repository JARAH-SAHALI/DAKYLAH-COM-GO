import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class AdminDashboard extends JFrame {

    //COLORS

    private final Color SAGE = new Color(215, 226, 195);
    private final Color DARK_SAGE = new Color(215, 226, 195);
    private final Color PINK = new Color(239, 174, 187);
    private final Color CREAM = new Color(250, 246, 240);
    private final Color LIGHT_GREEN = new Color(231, 240, 223);
    private final Color LIGHT_YELLOW = new Color(251, 231, 206);
    private final Color LIGHT_RED = new Color(245, 221, 226);
    private final Color TEXT = new Color(45, 45, 45);

    // ================= BACKEND =================

    private static final String API_URL = "http://localhost:8080";

    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();

    private final List<ComputerInfo> computers = new ArrayList<>();
    private final List<StudentInfo> students = new ArrayList<>();

    private boolean refreshInProgress = false;
    private Timer refreshTimer;

    // TIME-OUT POPUP NOTIFICATIONS

    private final Set<String> notifiedStudents = new HashSet<>();

    //LAYOUT

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel sidebar;

    private JButton dashboardButton;
    private JButton computersButton;
    private JButton recordsButton;
    private JButton notificationsButton;

    //DASHBOARD

    private JLabel totalLabel;
    private JLabel availableLabel;
    private JLabel occupiedLabel;
    private JLabel defectiveLabel;

    private JLabel legendAvailableLabel;
    private JLabel legendOccupiedLabel;
    private JLabel legendDefectiveLabel;

    private JLabel connectionLabel;

    private DonutChart donutChart;

    private JPanel notificationPreviewList;
    private JPanel notificationFullList;

    //TABLES

    private JTable computerTable;
    private DefaultTableModel computerModel;

    private JTable recentUsageTable;
    private DefaultTableModel recentUsageModel;

    private JTable recordsTable;
    private DefaultTableModel recordsModel;

    //DATA CLASSES

    private static class ComputerInfo {
        String computerId;
        String status;
        String createdAt;
        String updatedAt;

        ComputerInfo(String id, String status,
                     String createdAt, String updatedAt) {
            this.computerId = id;
            this.status = status;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }
    }

    private static class StudentInfo {
        String id;
        String computerId;
        String studentName;
        String studentNumber;
        String timeIn;
        String expectedTimeOut;
        String actualTimeOut;
        String status;

        StudentInfo(String id, String computerId,
                    String studentName, String studentNumber,
                    String timeIn, String expectedTimeOut,
                    String actualTimeOut, String status) {

            this.id = id;
            this.computerId = computerId;
            this.studentName = studentName;
            this.studentNumber = studentNumber;
            this.timeIn = timeIn;
            this.expectedTimeOut = expectedTimeOut;
            this.actualTimeOut = actualTimeOut;
            this.status = status;
        }
    }

    private static class ApiData {
        List<ComputerInfo> computers;
        List<StudentInfo> students;

        ApiData(List<ComputerInfo> computers,
                List<StudentInfo> students) {
            this.computers = computers;
            this.students = students;
        }
    }

    //CONSTRUCTOR

    public AdminDashboard() {

        setTitle("Com & Go - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 650));

        getContentPane().setBackground(CREAM);

        applyThemeDefaults();
        createLayout();

        refreshFromBackend();

        refreshTimer = new Timer(5000, e -> refreshFromBackend());
        refreshTimer.start();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    //POPUP THEME

    private void applyThemeDefaults() {

        UIManager.put("OptionPane.background", CREAM);
        UIManager.put("Panel.background", CREAM);
        UIManager.put("OptionPane.messageForeground", TEXT);

        UIManager.put("Button.background", PINK);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.focus", SAGE);

        UIManager.put("ComboBox.background", CREAM);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", PINK);
        UIManager.put("ComboBox.selectionForeground", TEXT);
    }

    private void styleComboBox(JComboBox<?> comboBox) {

        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        comboBox.setBackground(CREAM);
        comboBox.setForeground(TEXT);
        comboBox.setFocusable(false);

        comboBox.setBorder(new CompoundBorder(
            new LineBorder(PINK, 1, true),
            new EmptyBorder(5, 8, 5, 8)
        ));

        comboBox.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {

                JLabel label = (JLabel)
                    super.getListCellRendererComponent(
                        list, value, index,
                        isSelected, cellHasFocus
                    );

                label.setFont(
                    new Font("SansSerif", Font.PLAIN, 14)
                );

                label.setForeground(TEXT);
                label.setBackground(isSelected ? PINK : CREAM);
                label.setBorder(new EmptyBorder(6, 8, 6, 8));

                return label;
            }
        });
    }

    //BACKEND REQUESTS

    private String sendGetRequest(String endpoint) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_URL + endpoint))
            .timeout(Duration.ofSeconds(10))
            .GET()
            .build();

        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                "Server returned HTTP " + response.statusCode()
                + " for " + endpoint
            );
        }

        return response.body();
    }

    private void sendPutRequest(String endpoint, String json)
            throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_URL + endpoint))
            .timeout(Duration.ofSeconds(10))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new RuntimeException(
                "HTTP " + response.statusCode()
                + ": " + response.body()
            );
        }
    }

    private void sendPostRequest(String endpoint) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_URL + endpoint))
            .timeout(Duration.ofSeconds(10))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();

        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new RuntimeException(
                "HTTP " + response.statusCode()
                + ": " + response.body()
            );
        }
    }

    private void refreshFromBackend() {

        if (refreshInProgress) return;

        refreshInProgress = true;

        new SwingWorker<ApiData, Void>() {

            @Override
            protected ApiData doInBackground() throws Exception {

                String computerJson = sendGetRequest("/computers");
                String studentJson = sendGetRequest("/students");

                return new ApiData(
                    parseComputers(computerJson),
                    parseStudents(studentJson)
                );
            }

            @Override
            protected void done() {

                refreshInProgress = false;

                try {

                    ApiData data = get();

                    computers.clear();
                    computers.addAll(data.computers);

                    students.clear();
                    students.addAll(data.students);

                    updateAllPanels();

                    connectionLabel.setText(
                        "● Connected to database"
                    );

                    connectionLabel.setForeground(
                        new Color(65, 125, 75)
                    );

                } catch (Exception ex) {

                    connectionLabel.setText(
                        "● Database connection error"
                    );

                    connectionLabel.setForeground(
                        new Color(180, 65, 65)
                    );

                    System.err.println(
                        "Backend refresh failed: "
                        + ex.getMessage()
                    );
                }
            }

        }.execute();
    }

    //COMPUTER ACTIONS

    private void changeComputerStatus(
            String computerId, String newStatus) {

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {

                String json =
                    "{\"status\":\"" + newStatus + "\"}";

                sendPutRequest(
                    "/computers/" + computerId + "/status",
                    json
                );

                return null;
            }

            @Override
            protected void done() {

                try {

                    get();

                    JOptionPane.showMessageDialog(
                        AdminDashboard.this,
                        computerId + " is now " + newStatus + ".",
                        "Status Updated",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    refreshFromBackend();

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                        AdminDashboard.this,
                        "Unable to update computer status.\n\n"
                        + ex.getMessage(),
                        "Update Failed",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    private void checkoutComputer(String computerId) {

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {

                sendPostRequest(
                    "/computers/" + computerId + "/checkout"
                );

                return null;
            }

            @Override
            protected void done() {

                try {

                    get();

                    JOptionPane.showMessageDialog(
                        AdminDashboard.this,
                        "Student checked out successfully.\n"
                        + computerId + " is now Available.",
                        "Checkout Successful",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    refreshFromBackend();

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                        AdminDashboard.this,
                        "Checkout failed.\n\n"
                        + ex.getMessage(),
                        "Checkout Failed",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    private void manageSelectedComputer() {

        int selectedRow = computerTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a computer from the table first.",
                "No Computer Selected",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int modelRow = computerTable.convertRowIndexToModel(
            selectedRow
        );

        String computerId = String.valueOf(
            computerModel.getValueAt(modelRow, 0)
        );

        String status = String.valueOf(
            computerModel.getValueAt(modelRow, 5)
        );

        StudentInfo student = findActiveStudent(computerId);

        if (status.equalsIgnoreCase("Occupied")) {

            String studentName = student == null
                ? "Unknown student"
                : student.studentName;

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Computer: " + computerId
                + "\nStudent: " + studentName
                + "\n\nDo you want to check out this student?",
                "Checkout Student",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                checkoutComputer(computerId);
            }

            return;
        }

        JComboBox<String> comboBox = new JComboBox<>(
            new String[]{"Available", "Defective"}
        );

        comboBox.setSelectedItem(status);
        styleComboBox(comboBox);

        JPanel popupPanel = new JPanel(new BorderLayout(8, 8));
        popupPanel.setBackground(CREAM);
        popupPanel.setBorder(new EmptyBorder(8, 5, 8, 5));

        JLabel message = new JLabel(
            "Select the new status for " + computerId + ":"
        );

        message.setForeground(TEXT);
        message.setFont(new Font("SansSerif", Font.PLAIN, 13));

        popupPanel.add(message, BorderLayout.NORTH);
        popupPanel.add(comboBox, BorderLayout.CENTER);

        int choice = JOptionPane.showConfirmDialog(
            this,
            popupPanel,
            "Change Computer Status",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String selectedStatus =
            String.valueOf(comboBox.getSelectedItem());

        if (selectedStatus.equalsIgnoreCase(status)) {
            return;
        }

        changeComputerStatus(computerId, selectedStatus);
    }

    //JSON PARSING

    private List<ComputerInfo> parseComputers(String json) {

        List<ComputerInfo> result = new ArrayList<>();

        Matcher matcher = Pattern.compile("\\{[^{}]*\\}")
            .matcher(json);

        while (matcher.find()) {

            String object = matcher.group();

            String id = getJsonValue(object, "computerId");
            String status = getJsonValue(object, "status");
            String created = getJsonValue(object, "createdAt");
            String updated = getJsonValue(object, "updatedAt");

            if (!id.isEmpty()) {

                result.add(new ComputerInfo(
                    id, status, created, updated
                ));
            }
        }

        return result;
    }

    private List<StudentInfo> parseStudents(String json) {

        List<StudentInfo> result = new ArrayList<>();

        Matcher matcher = Pattern.compile("\\{[^{}]*\\}")
            .matcher(json);

        while (matcher.find()) {

            String object = matcher.group();

            String id = getJsonValue(object, "id");
            String computerId = getJsonValue(object, "computerId");
            String name = getJsonValue(object, "studentName");
            String number = getJsonValue(object, "studentNumber");
            String timeIn = getJsonValue(object, "timeIn");
            String expected = getJsonValue(object, "expectedTimeOut");
            String actual = getJsonValue(object, "actualTimeOut");
            String status = getJsonValue(object, "status");

            if (!computerId.isEmpty()) {

                result.add(new StudentInfo(
                    id,
                    computerId,
                    name,
                    number,
                    formatDate(timeIn),
                    formatDate(expected),
                    formatDate(actual),
                    status
                ));
            }
        }

        return result;
    }

    private String getJsonValue(String json, String key) {

        String expression =
            "\"" + Pattern.quote(key)
            + "\"\\s*:\\s*(null|\"((?:\\\\.|[^\"\\\\])*)\")";

        Matcher matcher = Pattern.compile(expression).matcher(json);

        if (matcher.find()) {

            if ("null".equals(matcher.group(1))) {
                return "";
            }

            return unescapeJson(matcher.group(2));
        }

        return "";
    }

    private String unescapeJson(String value) {

        return value
            .replace("\\\"", "\"")
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
            .replace("\\\\", "\\");
    }

    private String formatDate(String value) {

        if (value == null || value.isEmpty()) {
            return "-";
        }

        return value.replace("T", " ");
    }

    //FIND STUDENT

    private StudentInfo findActiveStudent(String computerId) {

        for (StudentInfo student : students) {

            if (student.computerId.equals(computerId)
                    && student.status.equalsIgnoreCase("Active")) {

                return student;
            }
        }

        return null;
    }

    // CHECK STUDENT TIME-OUT

    private boolean isTimeOutReached(StudentInfo student) {

        if (student == null
                || !student.status.equalsIgnoreCase("Active")
                || student.expectedTimeOut == null
                || student.expectedTimeOut.equals("-")
                || student.expectedTimeOut.isEmpty()) {

            return false;
        }

        try {

            String timeValue =
                student.expectedTimeOut.replace(" ", "T");

            try {

                OffsetDateTime expectedTime =
                    OffsetDateTime.parse(timeValue);

                return !OffsetDateTime.now().isBefore(expectedTime);

            } catch (DateTimeParseException ex) {

                LocalDateTime expectedTime =
                    LocalDateTime.parse(timeValue);

                return !LocalDateTime.now().isBefore(expectedTime);
            }

        } catch (DateTimeParseException ex) {

            System.err.println(
                "Unable to read expected time-out: "
                + student.expectedTimeOut
            );

            return false;
        }
    }

    // PLAY TIME-OUT ALERT SOUND

    private void playTimeOutSound() {
        Toolkit.getDefaultToolkit().beep();
    }

    // CHECK AND SHOW TIME-OUT POPUPS

    private void checkTimeOutPopups() {

        for (StudentInfo student : students) {

            if (!isTimeOutReached(student)) {
                continue;
            }

            String notificationId;

            if (student.id != null && !student.id.isEmpty()) {
                notificationId = student.id;
            } else {
                notificationId = student.computerId + "|"
                    + student.studentNumber + "|"
                    + student.timeIn;
            }

            if (notifiedStudents.contains(notificationId)) {
                continue;
            }

            notifiedStudents.add(notificationId);

            SwingUtilities.invokeLater(() -> {

                playTimeOutSound();

                JPanel alertPanel = new JPanel();

                alertPanel.setLayout(
                    new BoxLayout(alertPanel, BoxLayout.Y_AXIS)
                );

                alertPanel.setBackground(CREAM);
                alertPanel.setBorder(
                    new EmptyBorder(15, 20, 15, 20)
                );

                JLabel title = new JLabel("TIME-OUT REACHED!");

                title.setFont(
                    new Font("SansSerif", Font.BOLD, 18)
                );

                title.setForeground(new Color(180, 65, 65));
                title.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel computerLabel = new JLabel(
                    "Computer: " + student.computerId
                );

                computerLabel.setFont(
                    new Font("SansSerif", Font.BOLD, 14)
                );

                computerLabel.setForeground(TEXT);
                computerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel nameLabel = new JLabel(
                    "Student: " + student.studentName
                );

                nameLabel.setFont(
                    new Font("SansSerif", Font.PLAIN, 13)
                );

                nameLabel.setForeground(TEXT);
                nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel numberLabel = new JLabel(
                    "Student Number: " + student.studentNumber
                );

                numberLabel.setFont(
                    new Font("SansSerif", Font.PLAIN, 13)
                );

                numberLabel.setForeground(TEXT);
                numberLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel timeLabel = new JLabel(
                    "Expected Time Out: " + student.expectedTimeOut
                );

                timeLabel.setFont(
                    new Font("SansSerif", Font.PLAIN, 13)
                );

                timeLabel.setForeground(TEXT);
                timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel reminder = new JLabel(
                    "The student's expected computer usage time has ended."
                );

                reminder.setFont(
                    new Font("SansSerif", Font.PLAIN, 12)
                );

                reminder.setForeground(TEXT);
                reminder.setAlignmentX(Component.LEFT_ALIGNMENT);

                alertPanel.add(title);
                alertPanel.add(Box.createVerticalStrut(12));
                alertPanel.add(computerLabel);
                alertPanel.add(Box.createVerticalStrut(5));
                alertPanel.add(nameLabel);
                alertPanel.add(Box.createVerticalStrut(5));
                alertPanel.add(numberLabel);
                alertPanel.add(Box.createVerticalStrut(5));
                alertPanel.add(timeLabel);
                alertPanel.add(Box.createVerticalStrut(12));
                alertPanel.add(reminder);

                int choice = JOptionPane.showOptionDialog(
                    this,
                    alertPanel,
                    "Com & Go - Time-Out Alert",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                    null,
                    new Object[]{"View Computer", "Close"},
                    "View Computer"
                );

                if (choice == 0) {
                    openComputer(student.computerId);
                }
            });
        }
    }

    //LAYOUT

    private void createLayout() {

        setLayout(new BorderLayout());

        sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();

        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(CREAM);

        mainPanel.add(createDashboardPanel(), "Dashboard");
        mainPanel.add(createComputerManagementPanel(), "Computers");
        mainPanel.add(createRecordsPanel(), "Records");
        mainPanel.add(createNotificationsPanel(), "Notifications");

        add(mainPanel, BorderLayout.CENTER);

        setActiveButton(dashboardButton);
        cardLayout.show(mainPanel, "Dashboard");
    }

    //SIDEBAR

    private JPanel createSidebar() {

        JPanel panel = new JPanel();

        panel.setPreferredSize(new Dimension(250, 0));
        panel.setBackground(DARK_SAGE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageIcon icon = new ImageIcon("icons/logo.png");

        if (icon.getIconWidth() > 0) {

            Image scaled = icon.getImage().getScaledInstance(
                100, 100, Image.SCALE_SMOOTH
            );

            logo.setIcon(new ImageIcon(scaled));

        } else {

            logo.setText("Com & Go");
            logo.setForeground(TEXT);
        }

        panel.add(logo);
        panel.add(Box.createVerticalStrut(10));

        JLabel systemName = new JLabel("Com & Go");

        systemName.setForeground(TEXT);
        systemName.setFont(new Font("SansSerif", Font.BOLD, 24));
        systemName.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(systemName);

        JLabel subtitle = new JLabel("Admin Panel");

        subtitle.setForeground(TEXT);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(40));

        dashboardButton = createSidebarButton("Dashboard");
        computersButton = createSidebarButton("Computers");
        recordsButton = createSidebarButton("Student Records");
        notificationsButton = createSidebarButton("Notifications");

        panel.add(dashboardButton);
        panel.add(Box.createVerticalStrut(12));

        panel.add(computersButton);
        panel.add(Box.createVerticalStrut(12));

        panel.add(recordsButton);
        panel.add(Box.createVerticalStrut(12));

        panel.add(notificationsButton);

        panel.add(Box.createVerticalGlue());
        panel.add(Box.createVerticalStrut(20));

        JButton logoutButton = createSidebarButton("Logout");

        panel.add(logoutButton);

        dashboardButton.addActionListener(e ->
            showPage("Dashboard", dashboardButton));

        computersButton.addActionListener(e ->
            showPage("Computers", computersButton));

        recordsButton.addActionListener(e ->
            showPage("Records", recordsButton));

        notificationsButton.addActionListener(e ->
            showPage("Notifications", notificationsButton));

        logoutButton.addActionListener(e -> logout());

        return panel;
    }

    private void showPage(String page, JButton button) {

        cardLayout.show(mainPanel, page);
        setActiveButton(button);
    }

    private JButton createSidebarButton(String text) {

        JButton button = new JButton(text);

        button.setMaximumSize(new Dimension(220, 48));
        button.setPreferredSize(new Dimension(220, 48));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(DARK_SAGE);
        button.setForeground(TEXT);

        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);

        return button;
    }

    private void setActiveButton(JButton activeButton) {

        JButton[] buttons = {
            dashboardButton,
            computersButton,
            recordsButton,
            notificationsButton
        };

        for (JButton button : buttons) {

            button.setBackground(DARK_SAGE);
            button.setForeground(TEXT);
        }

        activeButton.setBackground(PINK);
        activeButton.setForeground(TEXT);
    }

    //DASHBOARD

    private JPanel createDashboardPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(CREAM);
        panel.setBorder(new EmptyBorder(12, 22, 12, 22));

        JPanel topPanel = new JPanel();

        topPanel.setBackground(CREAM);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Dashboard");

        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "Computer Laboratory Overview"
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(TEXT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        connectionLabel = new JLabel("● Connecting to database...");

        connectionLabel.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        connectionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(title);
        topPanel.add(Box.createVerticalStrut(5));
        topPanel.add(subtitle);
        topPanel.add(Box.createVerticalStrut(5));
        topPanel.add(connectionLabel);
        topPanel.add(Box.createVerticalStrut(6));

        panel.add(topPanel, BorderLayout.NORTH);

        JPanel content = new JPanel();

        content.setBackground(CREAM);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel cards = new JPanel(
            new GridLayout(1, 4, 10, 10)
        );

        cards.setBackground(CREAM);

        totalLabel = new JLabel("0");
        availableLabel = new JLabel("0");
        occupiedLabel = new JLabel("0");
        defectiveLabel = new JLabel("0");

        cards.add(createSummaryCard(
            "Total Computers", totalLabel, LIGHT_GREEN));

        cards.add(createSummaryCard(
            "Available", availableLabel, LIGHT_GREEN));

        cards.add(createSummaryCard(
            "Occupied", occupiedLabel, LIGHT_YELLOW));

        cards.add(createSummaryCard(
            "Defective", defectiveLabel, LIGHT_RED));

        content.add(cards);
        content.add(Box.createVerticalStrut(10));

        JPanel lowerPanel = new JPanel(
            new GridLayout(1, 2, 10, 10)
        );

        lowerPanel.setBackground(CREAM);

        lowerPanel.add(createStatusChartPanel());

        JPanel previewPanel = new JPanel(new BorderLayout());

        previewPanel.setBackground(Color.WHITE);

        previewPanel.setBorder(
            new CompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(8, 10, 8, 10)
            )
        );

        JLabel notificationTitle = new JLabel("Recent Notifications");

        notificationTitle.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        notificationTitle.setForeground(TEXT);

        previewPanel.add(notificationTitle, BorderLayout.NORTH);

        notificationPreviewList = new JPanel();

        notificationPreviewList.setLayout(
            new BoxLayout(notificationPreviewList, BoxLayout.Y_AXIS)
        );

        notificationPreviewList.setBackground(Color.WHITE);

        previewPanel.add(notificationPreviewList, BorderLayout.CENTER);

        lowerPanel.add(previewPanel);

        lowerPanel.setPreferredSize(new Dimension(900, 185));
        lowerPanel.setMinimumSize(new Dimension(600, 165));
        lowerPanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 185)
        );

        content.add(lowerPanel);
        content.add(Box.createVerticalStrut(10));

        content.add(createRecentUsagePanel());

        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSummaryCard(
        String title, JLabel valueLabel, Color color) {

        JPanel card = new JPanel();

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);

        card.setBorder(
            new CompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(12, 15, 12, 15)
            )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLabel.setForeground(TEXT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLabel.setForeground(TEXT);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(valueLabel);

        return card;
    }

    //DONUT CHART

    private JPanel createStatusChartPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            new CompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(8, 10, 8, 10)
            )
        );

        JLabel title = new JLabel("Computer Status Overview");

        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(TEXT);

        panel.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(5, 5));

        content.setBackground(Color.WHITE);

        donutChart = new DonutChart();

        content.add(donutChart, BorderLayout.CENTER);

        JPanel legend = new JPanel();

        legend.setLayout(new BoxLayout(legend, BoxLayout.Y_AXIS));
        legend.setBackground(Color.WHITE);
        legend.setBorder(new EmptyBorder(5, 2, 5, 2));

        legendAvailableLabel = new JLabel("0");
        legendOccupiedLabel = new JLabel("0");
        legendDefectiveLabel = new JLabel("0");

        legend.add(createLegendItem(
            LIGHT_GREEN, "Available", legendAvailableLabel));

        legend.add(Box.createVerticalStrut(3));

        legend.add(createLegendItem(
            LIGHT_YELLOW, "Occupied", legendOccupiedLabel));

        legend.add(Box.createVerticalStrut(3));

        legend.add(createLegendItem(
            LIGHT_RED, "Defective", legendDefectiveLabel));

        content.add(legend, BorderLayout.EAST);

        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createLegendItem(
        Color color, String text, JLabel valueLabel) {

        JPanel item = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        item.setBackground(Color.WHITE);

        JLabel colorBox = new JLabel(" ");

        colorBox.setOpaque(true);
        colorBox.setBackground(color);
        colorBox.setPreferredSize(new Dimension(14, 14));

        JLabel textLabel = new JLabel(text);

        textLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        textLabel.setForeground(TEXT);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        valueLabel.setForeground(TEXT);

        item.add(colorBox);
        item.add(textLabel);
        item.add(valueLabel);

        return item;
    }

    private class DonutChart extends JPanel {

        DonutChart() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(190, 190));
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int available = countStatus("Available");
            int occupied = countStatus("Occupied");
            int defective = countStatus("Defective");

            int total = computers.size();

            int size = Math.min(getWidth(), getHeight()) - 30;
            size = Math.max(size, 80);

            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            if (total > 0) {

                int availableAngle = (int) Math.round(
                    360.0 * available / total
                );

                int occupiedAngle = (int) Math.round(
                    360.0 * occupied / total
                );

                int defectiveAngle =
                    360 - availableAngle - occupiedAngle;

                int startAngle = 90;

                g2.setColor(LIGHT_GREEN);
                g2.fillArc(x, y, size, size,
                    startAngle, availableAngle);

                startAngle += availableAngle;

                g2.setColor(LIGHT_YELLOW);
                g2.fillArc(x, y, size, size,
                    startAngle, occupiedAngle);

                startAngle += occupiedAngle;

                g2.setColor(LIGHT_RED);
                g2.fillArc(x, y, size, size,
                    startAngle, defectiveAngle);
            }

            int holeSize = size / 2;

            int holeX = x + (size - holeSize) / 2;
            int holeY = y + (size - holeSize) / 2;

            g2.setColor(Color.WHITE);
            g2.fillOval(holeX, holeY, holeSize, holeSize);

            g2.setColor(TEXT);
            g2.setFont(new Font("SansSerif", Font.BOLD, 20));

            String totalText = String.valueOf(total);
            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(
                totalText,
                getWidth() / 2 - fm.stringWidth(totalText) / 2,
                getHeight() / 2 + 5
            );

            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));

            String label = "Total";
            fm = g2.getFontMetrics();

            g2.drawString(
                label,
                getWidth() / 2 - fm.stringWidth(label) / 2,
                getHeight() / 2 + 22
            );

            g2.dispose();
        }
    }

    //COMPUTER MANAGEMENT

    private JPanel createComputerManagementPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(CREAM);
        panel.setBorder(new EmptyBorder(30, 35, 30, 35));

        JLabel title = new JLabel("Computer Management");

        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "View and manage computer statuses from the database"
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(TEXT);

        JPanel header = new JPanel();

        header.setBackground(CREAM);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(25));

        panel.add(header, BorderLayout.NORTH);

        String[] columns = {
            "Computer ID",
            "Assigned Student",
            "Student Number",
            "Time In",
            "Expected Time Out",
            "Status"
        };

        computerModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        computerTable = new JTable(computerModel);

        computerTable.setRowSelectionAllowed(true);
        computerTable.setColumnSelectionAllowed(false);
        computerTable.setCellSelectionEnabled(false);
        computerTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
        computerTable.setFocusable(true);

        styleTable(computerTable);

        computerTable.setAutoCreateRowSorter(true);
        computerTable.setRowHeight(40);

        JScrollPane scrollPane = new JScrollPane(computerTable);

        styleScrollPane(scrollPane);

        panel.add(scrollPane, BorderLayout.CENTER);

        JButton manageButton = new JButton(
            "Manage Selected Computer"
        );

        manageButton.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        manageButton.setBackground(PINK);
        manageButton.setForeground(TEXT);
        manageButton.setFocusPainted(false);
        manageButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        manageButton.setBorder(
            new EmptyBorder(12, 20, 12, 20)
        );

        manageButton.addActionListener(
            e -> manageSelectedComputer()
        );

        JPanel bottomPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        bottomPanel.setBackground(CREAM);

        JLabel note = new JLabel(
            "Select a computer from the table before managing it."
        );

        note.setForeground(TEXT);
        note.setFont(
            new Font("SansSerif", Font.ITALIC, 12)
        );

        bottomPanel.add(note, BorderLayout.CENTER);
        bottomPanel.add(manageButton, BorderLayout.EAST);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    //CURRENT STUDENT USAGE

    private JPanel createRecentUsagePanel() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            new CompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(12, 15, 12, 15)
            )
        );

        JLabel title = new JLabel("Current Student Usage");

        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT);

        panel.add(title, BorderLayout.NORTH);

        String[] columns = {
            "Computer ID",
            "Student Name",
            "Student Number",
            "Time In",
            "Expected Time Out"
        };

        recentUsageModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recentUsageTable = new JTable(recentUsageModel);

        styleTable(recentUsageTable);
        recentUsageTable.setAutoCreateRowSorter(true);
        recentUsageTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(recentUsageTable);

        styleScrollPane(scrollPane);

        panel.add(scrollPane, BorderLayout.CENTER);

        panel.setPreferredSize(new Dimension(900, 300));
        panel.setMinimumSize(new Dimension(600, 250));
        panel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 310)
        );

        return panel;
    }

    //STUDENT RECORDS

    private JPanel createRecordsPanel() {

        JPanel panel = new JPanel(
            new BorderLayout(12, 12)
        );

        panel.setBackground(CREAM);
        panel.setBorder(new EmptyBorder(30, 35, 30, 35));

        JLabel title = new JLabel("Student Records");

        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel(
            "Student usage records retrieved from the database"
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(TEXT);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel header = new JPanel();

        header.setBackground(CREAM);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        panel.add(header, BorderLayout.NORTH);

        String[] columns = {
            "Computer ID",
            "Student Number",
            "Student Name",
            "Time In",
            "Expected Time Out",
            "Actual Time Out",
            "Status"
        };

        recordsModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recordsTable = new JTable(recordsModel);

        styleTable(recordsTable);
        recordsTable.setAutoCreateRowSorter(true);
        recordsTable.setRowHeight(40);

        JScrollPane scrollPane = new JScrollPane(recordsTable);

        styleScrollPane(scrollPane);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    //NOTIFICATIONS

    private JPanel createNotificationsPanel() {

        JPanel panel = new JPanel(
            new BorderLayout(10, 10)
        );

        panel.setBackground(CREAM);
        panel.setBorder(new EmptyBorder(30, 35, 30, 35));

        JLabel title = new JLabel("Notifications");

        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel message = new JLabel(
            "Computer status updates and student time-out alerts"
        );

        message.setFont(new Font("SansSerif", Font.PLAIN, 15));
        message.setForeground(TEXT);
        message.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel header = new JPanel(new BorderLayout(5, 5));

        header.setBackground(CREAM);
        header.add(title, BorderLayout.NORTH);
        header.add(message, BorderLayout.SOUTH);

        panel.add(header, BorderLayout.NORTH);

        notificationFullList = new JPanel();

        notificationFullList.setBackground(Color.WHITE);
        notificationFullList.setLayout(
            new BoxLayout(notificationFullList, BoxLayout.Y_AXIS)
        );

        notificationFullList.setBorder(
            new EmptyBorder(20, 20, 20, 20)
        );

        JScrollPane scrollPane = new JScrollPane(
            notificationFullList
        );

        styleScrollPane(scrollPane);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    //UPDATE ALL PANELS

    private void updateAllPanels() {

        updateComputerTable();
        updateRecordsTable();
        updateRecentUsageTable();
        updateSummary();
        updateNotifications();

        checkTimeOutPopups();

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void updateComputerTable() {

        if (computerModel == null) return;

        computerModel.setRowCount(0);

        for (ComputerInfo computer : computers) {

            StudentInfo student =
                findActiveStudent(computer.computerId);

            String name = student == null
                ? "-"
                : student.studentName;

            String number = student == null
                ? "-"
                : student.studentNumber;

            String timeIn = student == null
                ? "-"
                : student.timeIn;

            String timeOut = student == null
                ? "-"
                : student.expectedTimeOut;

            computerModel.addRow(new Object[]{
                computer.computerId,
                name,
                number,
                timeIn,
                timeOut,
                computer.status
            });
        }
    }

    private void updateRecordsTable() {

        if (recordsModel == null) return;

        recordsModel.setRowCount(0);

        for (StudentInfo student : students) {

            recordsModel.addRow(new Object[]{
                student.computerId,
                student.studentNumber,
                student.studentName,
                student.timeIn,
                student.expectedTimeOut,
                student.actualTimeOut,
                student.status
            });
        }
    }

    private void updateRecentUsageTable() {

        if (recentUsageModel == null) return;

        recentUsageModel.setRowCount(0);

        for (StudentInfo student : students) {

            if (student.status.equalsIgnoreCase("Active")) {

                recentUsageModel.addRow(new Object[]{
                    student.computerId,
                    student.studentName,
                    student.studentNumber,
                    student.timeIn,
                    student.expectedTimeOut
                });
            }
        }
    }

    private void updateSummary() {

        int available = countStatus("Available");
        int occupied = countStatus("Occupied");
        int defective = countStatus("Defective");

        totalLabel.setText(String.valueOf(computers.size()));
        availableLabel.setText(String.valueOf(available));
        occupiedLabel.setText(String.valueOf(occupied));
        defectiveLabel.setText(String.valueOf(defective));

        legendAvailableLabel.setText(String.valueOf(available));
        legendOccupiedLabel.setText(String.valueOf(occupied));
        legendDefectiveLabel.setText(String.valueOf(defective));

        donutChart.repaint();
    }

    private void updateNotifications() {

        updateNotificationList(notificationPreviewList, true);
        updateNotificationList(notificationFullList, false);
    }

    private void updateNotificationList(
        JPanel list, boolean preview) {

        if (list == null) return;

        list.removeAll();

        int count = 0;

        // TIME-OUT NOTIFICATIONS

        for (StudentInfo student : students) {

            if (!isTimeOutReached(student)) {
                continue;
            }

            if (preview && count >= 4) break;

            JButton notification = createNotificationCard(
                student.computerId,
                "TIME-OUT REACHED",
                "Expected time-out reached — " + student.studentName,
                LIGHT_RED
            );

            notification.setAlignmentX(Component.LEFT_ALIGNMENT);

            list.add(notification);
            list.add(Box.createVerticalStrut(5));

            count++;
        }

        // COMPUTER STATUS NOTIFICATIONS

        for (ComputerInfo computer : computers) {

            boolean occupied =
                computer.status.equalsIgnoreCase("Occupied");

            boolean defective =
                computer.status.equalsIgnoreCase("Defective");

            if (!occupied && !defective) continue;

            StudentInfo student =
                findActiveStudent(computer.computerId);

            if (occupied && isTimeOutReached(student)) {
                continue;
            }

            if (preview && count >= 4) break;

            String detail;
            Color accent;

            if (defective) {

                detail = "Needs attention";
                accent = LIGHT_RED;

            } else {

                detail = student == null
                    ? "Currently in use"
                    : "In use — " + student.studentName;

                accent = LIGHT_YELLOW;
            }

            JButton notification = createNotificationCard(
                computer.computerId,
                computer.status,
                detail,
                accent
            );

            notification.setAlignmentX(Component.LEFT_ALIGNMENT);

            list.add(notification);
            list.add(Box.createVerticalStrut(5));

            count++;
        }

        if (count == 0) {

            JLabel empty = new JLabel(
                "No current notifications."
            );

            empty.setFont(new Font("SansSerif", Font.PLAIN, 13));
            empty.setForeground(TEXT);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);

            list.add(empty);
        }

        list.revalidate();
        list.repaint();
    }

    private JButton createNotificationCard(
        String computerId, String status,
        String detail, Color accent) {

        JButton card = new JButton();

        card.setLayout(new BorderLayout(10, 5));
        card.setBackground(new Color(250, 248, 245));
        card.setForeground(TEXT);

        card.setBorder(
            new CompoundBorder(
                new LineBorder(accent, 1, true),
                new EmptyBorder(7, 10, 7, 10)
            )
        );

        card.setFocusPainted(false);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel textPanel = new JPanel();

        textPanel.setOpaque(false);
        textPanel.setLayout(
            new BoxLayout(textPanel, BoxLayout.Y_AXIS)
        );

        JLabel pcLabel = new JLabel(computerId);

        pcLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        pcLabel.setForeground(TEXT);

        JLabel detailLabel = new JLabel(detail);

        detailLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        detailLabel.setForeground(TEXT);

        textPanel.add(pcLabel);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(detailLabel);

        JLabel badge = new JLabel(status.toUpperCase());

        badge.setOpaque(true);
        badge.setBackground(accent);
        badge.setForeground(TEXT);

        badge.setFont(new Font("SansSerif", Font.BOLD, 10));
        badge.setBorder(new EmptyBorder(5, 8, 5, 8));

        card.add(textPanel, BorderLayout.CENTER);
        card.add(badge, BorderLayout.EAST);

        card.setPreferredSize(new Dimension(0, 48));
        card.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 48)
        );

        card.addActionListener(e -> openComputer(computerId));

        return card;
    }

    private void openComputer(String computerId) {

        showPage("Computers", computersButton);

        for (int i = 0; i < computerModel.getRowCount(); i++) {

            String id = String.valueOf(
                computerModel.getValueAt(i, 0)
            );

            if (id.equals(computerId)) {

                int viewRow =
                    computerTable.convertRowIndexToView(i);

                if (viewRow >= 0) {

                    computerTable.setRowSelectionInterval(
                        viewRow, viewRow
                    );

                    computerTable.scrollRectToVisible(
                        computerTable.getCellRect(viewRow, 0, true)
                    );
                }

                break;
            }
        }
    }

    //COUNT STATUS

    private int countStatus(String status) {

        int count = 0;

        for (ComputerInfo computer : computers) {

            if (computer.status.equalsIgnoreCase(status)) {
                count++;
            }
        }

        return count;
    }

    //TABLE STYLE

    private void styleTable(JTable table) {

        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);

        table.setGridColor(new Color(230, 230, 230));
        table.setRowHeight(35);

        table.setSelectionBackground(PINK);
        table.setSelectionForeground(TEXT);

        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);
        table.setCellSelectionEnabled(false);
        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.setFocusable(true);

        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        JTableHeader header = table.getTableHeader();

        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setBackground(SAGE);
        header.setForeground(TEXT);

        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);
    }

    //SCROLLBARS

    private void styleScrollPane(JScrollPane scrollPane) {

        scrollPane.setBorder(
            new LineBorder(new Color(225, 226, 216), 1, true)
        );

        scrollPane.getViewport().setBackground(Color.WHITE);

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);

        styleScrollBar(scrollPane.getVerticalScrollBar());
        styleScrollBar(scrollPane.getHorizontalScrollBar());
    }

    private void styleScrollBar(JScrollBar scrollBar) {

        scrollBar.setPreferredSize(new Dimension(11, 11));
        scrollBar.setBackground(CREAM);
        scrollBar.setForeground(PINK);
        scrollBar.setBorder(null);

        scrollBar.setUI(new BasicScrollBarUI() {

            private final Color thumbHoverColor =
                new Color(190, 210, 170);

            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = PINK;
                this.trackColor = CREAM;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {

                JButton button = new JButton();

                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));

                button.setFocusable(false);
                button.setBorder(null);

                return button;
            }

            @Override
            protected void paintTrack(
                Graphics graphics,
                JComponent component,
                Rectangle bounds) {

                Graphics2D g2 = (Graphics2D) graphics.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(trackColor);

                g2.fillRoundRect(
                    bounds.x + 2,
                    bounds.y + 2,
                    Math.max(0, bounds.width - 4),
                    Math.max(0, bounds.height - 4),
                    8, 8
                );

                g2.dispose();
            }

            @Override
            protected void paintThumb(
                Graphics graphics,
                JComponent component,
                Rectangle bounds) {

                if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) graphics.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(
                    isThumbRollover()
                        ? thumbHoverColor
                        : thumbColor
                );

                g2.fillRoundRect(
                    bounds.x + 2,
                    bounds.y + 2,
                    Math.max(0, bounds.width - 4),
                    Math.max(0, bounds.height - 4),
                    8, 8
                );

                g2.dispose();
            }
        });
    }

    //LOGOUT

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            if (refreshTimer != null) {
                refreshTimer.stop();
            }

            dispose();
            new AdminLogin().setVisible(true);
        }
    }

    //MAIN

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
            () -> new AdminDashboard()
        );
    }
}