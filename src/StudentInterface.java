
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class StudentInterface extends JFrame {

    // BACKEND
    private static final String API_URL = "http://localhost:8080";

    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();

    // AUTOMATIC REFRESH
    private Timer refreshTimer;
    private boolean refreshInProgress = false;

    private static final int REFRESH_INTERVAL = 5000;

    // COLORS
    private final Color PINK = new Color(250, 225, 230);
    private final Color CREAM = new Color(255, 250, 245);
    private final Color DARK = new Color(65, 75, 65);
    private final Color GREEN = new Color(80, 150, 100);
    private final Color RED = new Color(220, 80, 80);
    private final Color ORANGE = new Color(230, 150, 50);
    private final Color SIDEBAR = new Color(235, 240, 225);

    private static final int TOTAL_COMPUTERS = 20;

    private final JLabel[] statusLabels = new JLabel[TOTAL_COMPUTERS];
    private final JLabel[] availabilityLabels = new JLabel[TOTAL_COMPUTERS];
    private final JButton[] selectButtons = new JButton[TOTAL_COMPUTERS];
    private final JPanel[] computerCards = new JPanel[TOTAL_COMPUTERS];

    private JLabel availableCount;
    private JLabel occupiedCount;
    private JLabel defectiveCount;

    private final CardLayout pageLayout = new CardLayout();
    private JPanel pagePanel;
    private JButton studentButton;
    private JButton aboutButton;

    // Stores the latest status and expected time-out for each PC.
    private static class ComputerSnapshot {
        String status;
        String expectedTimeOut;

        ComputerSnapshot(String status, String expectedTimeOut) {
            this.status = status;
            this.expectedTimeOut = expectedTimeOut;
        }
    }

    public StudentInterface() {

        setTitle("Com & Go - Student Interface");
        setSize(1150, 750);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CREAM);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(165, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(30, 12, 20, 12));

        JLabel logoIcon = new JLabel(loadIcon("logo.png", 115, 115));
        logoIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel logoName = new JLabel("Com & Go");
        logoName.setFont(new Font("Arial", Font.BOLD, 22));
        logoName.setForeground(DARK);
        logoName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Click. Check. Go!");
        tagline.setFont(new Font("Arial", Font.PLAIN, 11));
        tagline.setForeground(DARK);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logoIcon);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(logoName);
        sidebar.add(tagline);
        sidebar.add(Box.createVerticalStrut(55));

        studentButton = createNavigationButton("Student", "student.png");
        aboutButton = createNavigationButton("About", "info.png");

        studentButton.addActionListener(e -> showPage("STUDENT"));
        aboutButton.addActionListener(e -> showPage("ABOUT"));

        sidebar.add(studentButton);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(aboutButton);
        sidebar.add(Box.createVerticalGlue());

        pagePanel = new JPanel(pageLayout);
        pagePanel.setBackground(CREAM);

        pagePanel.add(createStudentPage(), "STUDENT");
        pagePanel.add(createAboutPage(), "ABOUT");

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(pagePanel, BorderLayout.CENTER);

        add(mainPanel);

        showPage("STUDENT");
        updateSummary();

        // LOAD INITIAL DATA
        loadComputersFromBackend();

        // START AUTOMATIC REFRESH EVERY 5 SECONDS
        startAutoRefresh();

        setVisible(true);
    }

    // ==========================================
    // AUTOMATIC REFRESH
    // ==========================================

    private void startAutoRefresh() {

        if (refreshTimer != null && refreshTimer.isRunning()) {
            refreshTimer.stop();
        }

        refreshTimer = new Timer(REFRESH_INTERVAL, e -> refreshFromBackend());

        refreshTimer.setInitialDelay(REFRESH_INTERVAL);
        refreshTimer.start();

        System.out.println("Automatic refresh started: every 5 seconds.");
    }

    private void refreshFromBackend() {

        // Prevent another refresh while the previous one is still running.
        if (refreshInProgress) {
            return;
        }

        refreshInProgress = true;

        SwingWorker<java.util.Map<String, ComputerSnapshot>, Void> worker =
            new SwingWorker<>() {

            @Override
            protected java.util.Map<String, ComputerSnapshot> doInBackground()
                throws Exception {

                java.util.Map<String, ComputerSnapshot> computerData =
                    new java.util.HashMap<>();

                // GET ALL COMPUTER STATUSES
                HttpRequest computerRequest = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/computers"))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

                HttpResponse<String> computerResponse = httpClient.send(
                    computerRequest,
                    HttpResponse.BodyHandlers.ofString()
                );

                if (computerResponse.statusCode() != 200) {
                    throw new IOException(
                        "Computer API returned status "
                        + computerResponse.statusCode()
                    );
                }

                String computerJson = computerResponse.body();

                Pattern computerPattern = Pattern.compile(
                    "\\{[^{}]*\\}"
                );

                Matcher computerMatcher =
                    computerPattern.matcher(computerJson);

                while (computerMatcher.find()) {

                    String object = computerMatcher.group();

                    String computerId = getJsonValue(object, "computerId");
                    String status = getJsonValue(object, "status");

                    if (computerId != null && status != null) {

                        computerData.put(
                            computerId,
                            new ComputerSnapshot(status, null)
                        );
                    }
                }

                // GET ACTIVE STUDENT RECORDS AND EXPECTED TIME-OUTS
                // If this endpoint fails, computer statuses can still refresh.
                try {

                    HttpRequest studentRequest = HttpRequest.newBuilder()
                        .uri(URI.create(API_URL + "/students"))
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .build();

                    HttpResponse<String> studentResponse = httpClient.send(
                        studentRequest,
                        HttpResponse.BodyHandlers.ofString()
                    );

                    if (studentResponse.statusCode() == 200) {

                        String studentJson = studentResponse.body();

                        Matcher studentMatcher =
                            computerPattern.matcher(studentJson);

                        while (studentMatcher.find()) {

                            String object = studentMatcher.group();

                            String computerId =
                                getJsonValue(object, "computerId");

                            String expectedTimeOut =
                                getJsonValue(object, "expectedTimeOut");

                            String status =
                                getJsonValue(object, "status");

                            if (computerId == null
                                || expectedTimeOut == null
                                || !"Active".equalsIgnoreCase(status)) {
                                continue;
                            }

                            ComputerSnapshot snapshot =
                                computerData.get(computerId);

                            if (snapshot != null
                                && "Occupied".equalsIgnoreCase(snapshot.status)) {

                                snapshot.expectedTimeOut =
                                    formatExpectedTime(expectedTimeOut);
                            }
                        }
                    }

                } catch (Exception studentError) {

                    System.out.println(
                        "Unable to refresh student records: "
                        + studentError.getMessage()
                    );
                }

                return computerData;
            }

            @Override
            protected void done() {

                try {

                    java.util.Map<String, ComputerSnapshot> data = get();

                    for (int i = 0; i < TOTAL_COMPUTERS; i++) {

                        String computerId =
                            "PC-" + String.format("%02d", i + 1);

                        ComputerSnapshot snapshot = data.get(computerId);

                        if (snapshot != null) {

                            applyComputerStatus(
                                i,
                                snapshot.status,
                                snapshot.expectedTimeOut
                            );
                        }
                    }

                    updateSummary();

                    System.out.println(
                        "Student Interface refreshed successfully."
                    );

                } catch (Exception e) {

                    System.out.println(
                        "Automatic refresh failed: " + e.getMessage()
                    );

                } finally {

                    refreshInProgress = false;
                }
            }
        };

        worker.execute();
    }

    // INITIAL LOAD
    private void loadComputersFromBackend() {

        refreshFromBackend();
    }

    // GET A VALUE FROM A JSON OBJECT
    private String getJsonValue(String json, String key) {

        Pattern pattern = Pattern.compile(
            "\"" + Pattern.quote(key)
            + "\"\\s*:\\s*(?:\"((?:\\\\.|[^\"])*)\"|(null))"
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {

            if (matcher.group(2) != null) {
                return null;
            }

            return unescapeJson(matcher.group(1));
        }

        return null;
    }

    private String unescapeJson(String value) {

        if (value == null) {
            return null;
        }

        return value
            .replace("\\\"", "\"")
            .replace("\\\\", "\\")
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t");
    }

    // FORMAT EXPECTED TIME-OUT FROM DATABASE
    private String formatExpectedTime(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {

            OffsetDateTime dateTime = OffsetDateTime.parse(value);

            return dateTime.format(
                DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
            );

        } catch (Exception ignored) {
        }

        try {

            LocalDateTime dateTime = LocalDateTime.parse(value);

            return dateTime.format(
                DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
            );

        } catch (Exception ignored) {
        }

        return value;
    }

    // ==========================================
    // BACKEND BOOKING
    // ==========================================

    private boolean sendBookingToBackend(
        String computerId,
        String studentName,
        String studentNumber,
        String timeIn,
        String expectedTimeOut
    ) {

        try {

            ZoneId zone = ZoneId.of("Asia/Manila");
            LocalDate today = LocalDate.now(zone);

            DateTimeFormatter timeFormatter =
                DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

            LocalTime startTime = LocalTime.parse(
                timeIn,
                timeFormatter
            );

            LocalTime endTime = LocalTime.parse(
                expectedTimeOut,
                timeFormatter
            );

            OffsetDateTime startDateTime = OffsetDateTime.of(
                today,
                startTime,
                ZoneOffset.ofHours(8)
            );

            LocalDate endDate = today;

            if (!endTime.isAfter(startTime)) {
                endDate = today.plusDays(1);
            }

            OffsetDateTime endDateTime = OffsetDateTime.of(
                endDate,
                endTime,
                ZoneOffset.ofHours(8)
            );

            String json = "{"
                + "\"studentName\":\"" + escapeJson(studentName) + "\","
                + "\"studentNumber\":\"" + escapeJson(studentNumber) + "\","
                + "\"timeIn\":\"" + startDateTime + "\","
                + "\"expectedTimeOut\":\"" + endDateTime + "\""
                + "}";

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                    API_URL + "/computers/" + computerId + "/book"
                ))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

            HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() >= 200
                && response.statusCode() < 300) {

                System.out.println(response.body());
                return true;
            }

            showStyledMessage(
                "Booking was not completed.\n\n"
                + "Server response: " + response.body(),
                "Booking Failed",
                "⚠",
                ORANGE
            );

            return false;

        } catch (Exception e) {

            showStyledMessage(
                "Unable to contact the backend.\n\n"
                + "Please check your connection and try again.\n\n"
                + e.getMessage(),
                "Connection Error",
                "⚠",
                ORANGE
            );

            return false;
        }
    }

    private String escapeJson(String value) {

        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }

    // UPDATE A COMPUTER CARD USING DATABASE STATUS
    private void applyComputerStatus(
        int index,
        String status,
        String expectedTimeOut
    ) {

        statusLabels[index].setText(status);

        if ("Available".equalsIgnoreCase(status)) {

            statusLabels[index].setForeground(GREEN);
            availabilityLabels[index].setText("Available Now");
            selectButtons[index].setEnabled(true);
            selectButtons[index].setText("Select");
            computerCards[index].setBackground(Color.WHITE);

        } else if ("Occupied".equalsIgnoreCase(status)) {

            statusLabels[index].setForeground(RED);

            availabilityLabels[index].setText(
                expectedTimeOut == null
                    ? "Currently in use"
                    : "Until: " + expectedTimeOut
            );

            selectButtons[index].setEnabled(false);
            selectButtons[index].setText("Occupied");
            computerCards[index].setBackground(
                new Color(255, 245, 230)
            );

        } else if ("Defective".equalsIgnoreCase(status)) {

            statusLabels[index].setForeground(ORANGE);
            availabilityLabels[index].setText("Unavailable");
            selectButtons[index].setEnabled(false);
            selectButtons[index].setText("Defective");
            computerCards[index].setBackground(
                new Color(255, 235, 225)
            );
        }
    }

    // ==========================================
    // NAVIGATION
    // ==========================================

    private JButton createNavigationButton(
        String text,
        String iconFile
    ) {

        JButton button = new JButton(text);

        button.setIcon(loadIcon(iconFile, 20, 20));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(140, 42));
        button.setPreferredSize(new Dimension(140, 42));
        button.setBackground(SIDEBAR);
        button.setForeground(DARK);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Arial", Font.PLAIN, 14));

        return button;
    }

    private void showPage(String pageName) {

        pageLayout.show(pagePanel, pageName);

        if ("STUDENT".equals(pageName)) {
            studentButton.setBackground(PINK);
            aboutButton.setBackground(SIDEBAR);
        } else {
            studentButton.setBackground(SIDEBAR);
            aboutButton.setBackground(PINK);
        }

        pagePanel.revalidate();
        pagePanel.repaint();
    }

    // ==========================================
    // STUDENT PAGE
    // ==========================================

    private JPanel createStudentPage() {

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(CREAM);
        rightPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 20, 25)
        );

        JPanel summaryPanel = new JPanel(
            new GridLayout(1, 3, 12, 0)
        );

        summaryPanel.setBackground(CREAM);

        availableCount = new JLabel("Available  20");
        occupiedCount = new JLabel("Occupied  0");
        defectiveCount = new JLabel("Defective  0");

        summaryPanel.add(createSummaryCard(
            "available.png", availableCount, new Color(230, 242, 225)
        ));

        summaryPanel.add(createSummaryCard(
            "occupied.png", occupiedCount, new Color(255, 239, 220)
        ));

        summaryPanel.add(createSummaryCard(
            "defective.png", defectiveCount, PINK
        ));

        rightPanel.add(summaryPanel, BorderLayout.NORTH);

        JPanel computerPanel = new JPanel(
            new GridLayout(0, 4, 12, 12)
        );

        computerPanel.setBackground(CREAM);
        computerPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 15, 5)
        );

        for (int i = 0; i < TOTAL_COMPUTERS; i++) {

            final int computerIndex = i;

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(Color.WHITE);
            card.setPreferredSize(new Dimension(145, 155));

            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(235, 220, 225), 1
                ),
                BorderFactory.createEmptyBorder(8, 5, 8, 5)
            ));

            computerCards[i] = card;

            JLabel computerIcon = new JLabel(
                loadIcon("computer.png", 55, 55)
            );

            computerIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel computerName = new JLabel(
                String.format("PC-%02d", i + 1)
            );

            computerName.setFont(new Font("Arial", Font.BOLD, 17));
            computerName.setForeground(DARK);
            computerName.setAlignmentX(Component.CENTER_ALIGNMENT);

            statusLabels[i] = new JLabel("Available");
            statusLabels[i].setFont(new Font("Arial", Font.BOLD, 12));
            statusLabels[i].setForeground(GREEN);
            statusLabels[i].setAlignmentX(Component.CENTER_ALIGNMENT);

            availabilityLabels[i] = new JLabel("Available Now");
            availabilityLabels[i].setFont(new Font("Arial", Font.PLAIN, 10));
            availabilityLabels[i].setForeground(DARK);
            availabilityLabels[i].setAlignmentX(Component.CENTER_ALIGNMENT);

            selectButtons[i] = new JButton("Select");
            selectButtons[i].setAlignmentX(Component.CENTER_ALIGNMENT);
            selectButtons[i].setPreferredSize(new Dimension(90, 27));
            selectButtons[i].setMaximumSize(new Dimension(90, 27));
            selectButtons[i].setBackground(PINK);
            selectButtons[i].setForeground(DARK);
            selectButtons[i].setFocusPainted(false);
            selectButtons[i].setFont(new Font("Arial", Font.BOLD, 11));

            selectButtons[i].addActionListener(e ->
                showStudentForm(computerIndex)
            );

            card.add(computerIcon);
            card.add(Box.createVerticalStrut(2));
            card.add(computerName);
            card.add(Box.createVerticalStrut(3));
            card.add(statusLabels[i]);
            card.add(availabilityLabels[i]);
            card.add(Box.createVerticalStrut(5));
            card.add(selectButtons[i]);

            computerPanel.add(card);
        }

        JScrollPane computerScrollPane = new JScrollPane(
            computerPanel,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        computerScrollPane.setBorder(null);
        computerScrollPane.setBackground(CREAM);
        computerScrollPane.getViewport().setBackground(CREAM);
        computerScrollPane.getVerticalScrollBar().setUnitIncrement(18);

        styleScrollBar(computerScrollPane.getVerticalScrollBar());

        rightPanel.add(computerScrollPane, BorderLayout.CENTER);

        return rightPanel;
    }

    // ==========================================
    // ABOUT PAGE
    // ==========================================

    private JPanel createAboutPage() {

        JPanel aboutPanel = new JPanel(new BorderLayout(0, 15));
        aboutPanel.setBackground(CREAM);
        aboutPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 20, 30)
        );

        JLabel heading = new JLabel("About Com & Go");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(DARK);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(CREAM);

        JPanel hero = new JPanel();
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBackground(new Color(230, 242, 225));
        hero.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 225, 200)),
            BorderFactory.createEmptyBorder(25, 28, 25, 28)
        ));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appName = createAboutHeading("Com & Go");
        appName.setFont(new Font("Arial", Font.BOLD, 32));

        JLabel tagline = createAboutHeading("Click. Check. Go!");
        tagline.setFont(new Font("Arial", Font.ITALIC, 16));
        tagline.setForeground(GREEN);

        JLabel intro = createAboutText(
            "A GUI-Based Computer Laboratory Monitoring and "
            + "Student Usage Management System designed to make "
            + "computer laboratory usage more organized and convenient."
        );

        hero.add(appName);
        hero.add(Box.createVerticalStrut(5));
        hero.add(tagline);
        hero.add(Box.createVerticalStrut(14));
        hero.add(intro);

        JPanel aboutSection = createAboutSection(
            "About the System",
            "Com & Go allows students to view the availability of "
            + "laboratory computers and register their usage. "
            + "It also helps keep track of computer statuses "
            + "and student usage information."
        );

        JPanel purposeSection = createAboutSection(
            "Our Purpose",
            "The system aims to improve the organization of "
            + "computer laboratory operations by reducing manual "
            + "recordkeeping, making computer availability easier "
            + "to monitor, and keeping student usage information "
            + "more accessible."
        );

        JPanel featuresSection = createAboutSection(
            "Student Interface Features",
            "• View the status of laboratory computers\n"
            + "• Select an available computer\n"
            + "• Enter student information\n"
            + "• Set Time In and Expected Time Out\n"
            + "• View computer availability information"
        );

        JLabel teamHeading = createAboutHeading("Meet the Developers");
        teamHeading.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel teamSubtitle = createAboutText(
            "The team behind the development of Com & Go."
        );

        JPanel teamPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        teamPanel.setBackground(CREAM);
        teamPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        teamPanel.add(createTeamCard(
            "icons/team/member 1.png",
            "Sahali, Princess Jarah E."
        ));

        teamPanel.add(createTeamCard(
            "icons/team/member 2.png",
            "Ramirez, Daniella V."
        ));

        teamPanel.add(createTeamCard(
            "icons/team/member 3.png",
            "Valino, Kyle L."
        ));

        content.add(hero);
        content.add(Box.createVerticalStrut(20));
        content.add(aboutSection);
        content.add(Box.createVerticalStrut(15));
        content.add(purposeSection);
        content.add(Box.createVerticalStrut(15));
        content.add(featuresSection);
        content.add(Box.createVerticalStrut(25));
        content.add(teamHeading);
        content.add(Box.createVerticalStrut(5));
        content.add(teamSubtitle);
        content.add(Box.createVerticalStrut(15));
        content.add(teamPanel);
        content.add(Box.createVerticalStrut(20));

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.setBackground(CREAM);
        scrollPane.getViewport().setBackground(CREAM);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        styleScrollBar(scrollPane.getVerticalScrollBar());

        aboutPanel.add(heading, BorderLayout.NORTH);
        aboutPanel.add(scrollPane, BorderLayout.CENTER);

        return aboutPanel;
    }

    private JPanel createAboutSection(
        String title,
        String description
    ) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(235, 220, 225)),
            BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = createAboutHeading(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel textLabel = createAboutText(description);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(9));
        panel.add(textLabel);

        return panel;
    }

    private JPanel createTeamCard(
        String imagePath,
        String memberName
    ) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(235, 220, 225)),
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        ));

        JLabel photo = new JLabel();
        photo.setPreferredSize(new Dimension(130, 130));
        photo.setMinimumSize(new Dimension(130, 130));
        photo.setMaximumSize(new Dimension(130, 130));
        photo.setAlignmentX(Component.CENTER_ALIGNMENT);
        photo.setHorizontalAlignment(SwingConstants.CENTER);

        File file = new File(imagePath);

        if (file.exists()) {

            ImageIcon original = new ImageIcon(imagePath);

            Image scaled = original.getImage().getScaledInstance(
                130, 130, Image.SCALE_SMOOTH
            );

            photo.setIcon(new ImageIcon(scaled));

        } else {

            photo.setText("PHOTO");
            photo.setOpaque(true);
            photo.setBackground(SIDEBAR);
            photo.setForeground(DARK);
            photo.setFont(new Font("Arial", Font.BOLD, 15));
        }

        JLabel name = new JLabel(
            "<html><div style='text-align:center;'>"
            + memberName
            + "</div></html>",
            SwingConstants.CENTER
        );

        name.setFont(new Font("Arial", Font.BOLD, 13));
        name.setForeground(DARK);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        name.setHorizontalAlignment(SwingConstants.CENTER);
        name.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel role = new JLabel("Developer");
        role.setFont(new Font("Arial", Font.PLAIN, 12));
        role.setForeground(GREEN);
        role.setAlignmentX(Component.CENTER_ALIGNMENT);
        role.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(photo);
        card.add(Box.createVerticalStrut(12));
        card.add(name);
        card.add(Box.createVerticalStrut(4));
        card.add(role);

        return card;
    }

    private JLabel createAboutHeading(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 18));
        label.setForeground(DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JLabel createAboutText(String text) {

        JLabel label = new JLabel(
            "<html><div style='width:650px;'>"
            + text.replace("\n", "<br>")
            + "</div></html>"
        );

        label.setFont(new Font("Arial", Font.PLAIN, 15));
        label.setForeground(DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    // ==========================================
    // SCROLLBAR
    // ==========================================

    private void styleScrollBar(JScrollBar scrollBar) {

        scrollBar.setPreferredSize(new Dimension(10, 0));
        scrollBar.setBackground(SIDEBAR);
        scrollBar.setForeground(PINK);
        scrollBar.setUnitIncrement(20);

        scrollBar.setUI(new BasicScrollBarUI() {

            private final Color customThumbColor = PINK;
            private final Color customTrackColor = SIDEBAR;

            @Override
            protected void createDecreaseButton(int orientation) {
                super.createDecreaseButton(orientation);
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
                Graphics g,
                JComponent c,
                Rectangle trackBounds
            ) {
                g.setColor(customTrackColor);
                g.fillRect(
                    trackBounds.x,
                    trackBounds.y,
                    trackBounds.width,
                    trackBounds.height
                );
            }

            @Override
            protected void paintThumb(
                Graphics g,
                JComponent c,
                Rectangle thumbBounds
            ) {

                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(isDragging ? GREEN : customThumbColor);

                g2.fillRoundRect(
                    thumbBounds.x + 1,
                    thumbBounds.y + 2,
                    Math.max(0, thumbBounds.width - 2),
                    Math.max(0, thumbBounds.height - 4),
                    10,
                    10
                );

                g2.dispose();
            }
        });
    }

    // ==========================================
    // STUDENT BOOKING FORM
    // ==========================================

    private void showStudentForm(int index) {

        // Avoid selecting a computer that is no longer available.
        if (!"Available".equals(statusLabels[index].getText())) {

            showStyledMessage(
                "This computer is no longer available. "
                + "Please select another computer.",
                "Computer Unavailable",
                "⚠",
                ORANGE
            );

            refreshFromBackend();
            return;
        }

        JTextField nameField = styledTextField("First   M.I.   Last");
        JTextField srCodeField = styledTextField("e.g., 25-03175");

        ((AbstractDocument) srCodeField.getDocument())
            .setDocumentFilter(new NumericDocumentFilter());

        JComboBox<String> timeInHour =
            new JComboBox<>(createHourOptions());

        JComboBox<String> timeInMinute =
            new JComboBox<>(createMinuteOptions());

        JComboBox<String> timeInPeriod =
            new JComboBox<>(new String[]{"AM", "PM"});

        timeInHour.setSelectedItem("02");
        timeInMinute.setSelectedItem("00");
        timeInPeriod.setSelectedItem("PM");

        JPanel timeInPicker = createTimePicker(
            timeInHour,
            timeInMinute,
            timeInPeriod
        );

        JComboBox<String> timeOutHour =
            new JComboBox<>(createHourOptions());

        JComboBox<String> timeOutMinute =
            new JComboBox<>(createMinuteOptions());

        JComboBox<String> timeOutPeriod =
            new JComboBox<>(new String[]{"AM", "PM"});

        timeOutHour.setSelectedItem("03");
        timeOutMinute.setSelectedItem("00");
        timeOutPeriod.setSelectedItem("PM");

        JPanel timeOutPicker = createTimePicker(
            timeOutHour,
            timeOutMinute,
            timeOutPeriod
        );

        JPanel form = new JPanel(new GridLayout(4, 2, 14, 16));
        form.setBackground(CREAM);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        form.setPreferredSize(new Dimension(510, 235));

        form.add(createFormLabel("Student Name:", "name.png"));
        form.add(nameField);

        form.add(createFormLabel("Student Number:", "student-id.png"));
        form.add(srCodeField);

        form.add(createFormLabel("Time In:", "time-in.png"));
        form.add(timeInPicker);

        form.add(createFormLabel("Expected Time Out:", "time-out.png"));
        form.add(timeOutPicker);

        JDialog dialog = createStyledDialog(
            "Student Information - PC-"
            + String.format("%02d", index + 1)
        );

        JPanel content = dialogContent();

        content.add(dialogHeader(
            "Student Information",
            "Enter your details to reserve a computer."
        ));

        content.add(form);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 12)
        );

        buttons.setBackground(CREAM);

        JButton cancel = styledButton("Cancel", SIDEBAR);
        JButton submit = styledButton("Continue", PINK);

        buttons.add(cancel);
        buttons.add(submit);

        content.add(buttons);
        dialog.setContentPane(content);

        final boolean[] accepted = {false};

        cancel.addActionListener(e -> dialog.dispose());

        submit.addActionListener(e -> {

            if (nameField.getText().trim().isEmpty()
                || srCodeField.getText().trim().isEmpty()) {

                showStyledMessage(
                    "Please complete all required information.",
                    "Incomplete Information",
                    "⚠",
                    ORANGE
                );

                return;
            }

            accepted[0] = true;
            dialog.dispose();
        });

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        if (!accepted[0]) {
            return;
        }

        String studentName = nameField.getText().trim();
        String srCode = srCodeField.getText().trim();

        String timeIn =
            timeInHour.getSelectedItem() + ":"
            + timeInMinute.getSelectedItem() + " "
            + timeInPeriod.getSelectedItem();

        String expectedTimeOut =
            timeOutHour.getSelectedItem() + ":"
            + timeOutMinute.getSelectedItem() + " "
            + timeOutPeriod.getSelectedItem();

        JPanel summary = new JPanel(new GridLayout(0, 1, 5, 7));
        summary.setBackground(CREAM);
        summary.setBorder(
            BorderFactory.createEmptyBorder(18, 24, 18, 24)
        );

        addSummaryLine(summary, "Student", studentName);
        addSummaryLine(summary, "Student Number", srCode);

        String computerId = "PC-" + String.format("%02d", index + 1);

        addSummaryLine(summary, "Computer", computerId);
        addSummaryLine(summary, "Time In", timeIn);
        addSummaryLine(summary, "Expected Time Out", expectedTimeOut);

        if (!showStyledConfirm(
            summary,
            "Confirm Usage",
            "Please review your computer usage details."
        )) {
            return;
        }

        // SEND BOOKING TO THE BACKEND FIRST.
        boolean bookingSuccessful = sendBookingToBackend(
            computerId,
            studentName,
            srCode,
            timeIn,
            expectedTimeOut
        );

        if (!bookingSuccessful) {
            return;
        }

        applyComputerStatus(index, "Occupied", expectedTimeOut);
        updateSummary();

        // Immediately refresh from the database after a successful booking.
        refreshFromBackend();

        showStyledMessage(
            "Computer successfully assigned!",
            "Success",
            "✔",
            GREEN
        );
    }

    // ==========================================
    // FORM AND DIALOG HELPERS
    // ==========================================

    private JLabel createFormLabel(String text, String iconFile) {

        JLabel label = new JLabel(
            text,
            loadIcon(iconFile, 20, 20),
            SwingConstants.LEFT
        );

        label.setForeground(DARK);
        label.setFont(new Font("Arial", Font.PLAIN, 14));

        return label;
    }

    private JTextField styledTextField(String placeholder) {

        JTextField field = new PlaceholderTextField(placeholder, 15);

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBackground(Color.WHITE);
        field.setForeground(DARK);

        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(205, 220, 200), 1
            ),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        return field;
    }

    private class PlaceholderTextField extends JTextField {

        private final String placeholder;

        PlaceholderTextField(String placeholder, int columns) {
            super(columns);
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (getText().isEmpty() && !placeholder.isEmpty()) {

                Graphics copy = g.create();

                copy.setColor(new Color(155, 160, 150));
                copy.setFont(getFont().deriveFont(Font.PLAIN, 11f));

                copy.drawString(
                    placeholder,
                    getInsets().left,
                    getHeight() / 2
                    + getFontMetrics(getFont()).getAscent() / 2 - 2
                );

                copy.dispose();
            }
        }
    }

    private JButton styledButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(DARK);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private JDialog createStyledDialog(String title) {

        JDialog dialog = new JDialog(this, title, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setBackground(CREAM);

        return dialog;
    }

    private JPanel dialogContent() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CREAM);

        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(205, 220, 200), 1
            ),
            BorderFactory.createEmptyBorder(18, 18, 12, 18)
        ));

        return panel;
    }

    private JPanel dialogHeader(String title, String subtitle) {

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(new Color(230, 242, 225));

        header.setBorder(
            BorderFactory.createEmptyBorder(18, 24, 16, 24)
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(DARK);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subLabel.setForeground(DARK);

        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(6));
        header.add(subLabel);

        return header;
    }

    private void addSummaryLine(
        JPanel panel,
        String label,
        String value
    ) {

        JPanel row = new JPanel(new BorderLayout(18, 0));
        row.setBackground(Color.WHITE);

        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(
                0, 0, 1, 0,
                new Color(235, 235, 225)
            ),
            BorderFactory.createEmptyBorder(10, 18, 10, 18)
        ));

        JLabel labelText = new JLabel(label);
        labelText.setFont(new Font("Arial", Font.BOLD, 14));
        labelText.setForeground(new Color(105, 120, 100));

        JLabel valueText = new JLabel(value);
        valueText.setFont(new Font("Arial", Font.PLAIN, 14));
        valueText.setForeground(DARK);
        valueText.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(labelText, BorderLayout.WEST);
        row.add(valueText, BorderLayout.EAST);

        panel.add(row);
    }

    private boolean showStyledConfirm(
        JPanel details,
        String title,
        String subtitle
    ) {

        JDialog dialog = createStyledDialog(title);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(CREAM);

        content.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(205, 220, 200), 1
            ),
            BorderFactory.createEmptyBorder(22, 26, 18, 26)
        ));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(new Color(230, 242, 225));

        header.setBorder(
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        );

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 27));
        titleLabel.setForeground(DARK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle, SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(DARK);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitleLabel);

        details.setBackground(Color.WHITE);
        details.setBorder(
            BorderFactory.createLineBorder(new Color(225, 232, 218), 1)
        );

        JPanel detailsWrap = new JPanel(new BorderLayout());
        detailsWrap.setBackground(CREAM);
        detailsWrap.setBorder(
            BorderFactory.createEmptyBorder(0, 8, 0, 8)
        );

        detailsWrap.add(details, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 14, 4)
        );

        buttons.setBackground(CREAM);

        JButton cancel = styledButton("Cancel", SIDEBAR);
        JButton confirm = styledButton("Confirm", PINK);

        cancel.setPreferredSize(new Dimension(125, 42));
        confirm.setPreferredSize(new Dimension(135, 42));

        buttons.add(cancel);
        buttons.add(confirm);

        content.add(header, BorderLayout.NORTH);
        content.add(detailsWrap, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(content);

        final boolean[] answer = {false};

        cancel.addActionListener(e -> dialog.dispose());

        confirm.addActionListener(e -> {
            answer[0] = true;
            dialog.dispose();
        });

        dialog.setSize(650, 490);
        dialog.setMinimumSize(new Dimension(620, 470));
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return answer[0];
    }

    private void showStyledMessage(
        String message,
        String title,
        String symbol,
        Color accent
    ) {

        JDialog dialog = createStyledDialog(title);
        JPanel content = dialogContent();

        JPanel header = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 14, 14)
        );

        header.setBackground(CREAM);

        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 30));
        icon.setForeground(accent);
        icon.setPreferredSize(new Dimension(42, 42));

        JLabel text = new JLabel(
            "<html><div style='width:300px;'>"
            + message.replace("\n", "<br>")
            + "</div></html>"
        );

        text.setFont(new Font("Arial", Font.PLAIN, 15));
        text.setForeground(DARK);

        header.add(icon);
        header.add(text);

        content.add(header);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 10)
        );

        buttons.setBackground(CREAM);

        JButton ok = styledButton("OK", PINK);
        buttons.add(ok);

        content.add(buttons);
        dialog.setContentPane(content);

        ok.addActionListener(e -> dialog.dispose());

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ==========================================
    // TIME PICKER
    // ==========================================

    private JPanel createTimePicker(
        JComboBox<String> hour,
        JComboBox<String> minute,
        JComboBox<String> period
    ) {

        JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 3, 0)
        );

        panel.setBackground(CREAM);

        styleTimeCombo(hour, 58);
        styleTimeCombo(minute, 58);
        styleTimeCombo(period, 68);

        JLabel colon = new JLabel(":");
        colon.setFont(new Font("Arial", Font.BOLD, 18));
        colon.setForeground(DARK);

        panel.add(hour);
        panel.add(colon);
        panel.add(minute);
        panel.add(period);

        panel.setPreferredSize(new Dimension(205, 38));

        return panel;
    }

    private void styleTimeCombo(
        JComboBox<String> combo,
        int width
    ) {

        combo.setPreferredSize(new Dimension(width, 34));
        combo.setMinimumSize(new Dimension(width, 34));
        combo.setMaximumSize(new Dimension(width, 34));

        combo.setFont(new Font("Arial", Font.BOLD, 15));
        combo.setForeground(DARK);
        combo.setBackground(new Color(238, 245, 233));
        combo.setOpaque(true);
        combo.setMaximumRowCount(8);

        combo.setBorder(
            BorderFactory.createLineBorder(
                new Color(190, 210, 185), 1
            )
        );

        combo.setRenderer(new DefaultListCellRenderer());
    }

    private String[] createHourOptions() {

        String[] hours = new String[12];

        for (int i = 0; i < 12; i++) {
            hours[i] = String.format("%02d", i + 1);
        }

        return hours;
    }

    private String[] createMinuteOptions() {

        String[] minutes = new String[60];

        for (int i = 0; i < 60; i++) {
            minutes[i] = String.format("%02d", i);
        }

        return minutes;
    }

    // ==========================================
    // STUDENT NUMBER FILTER
    // ==========================================

    private class NumericDocumentFilter extends DocumentFilter {

        @Override
        public void insertString(
            FilterBypass fb,
            int offset,
            String text,
            AttributeSet attr
        ) throws BadLocationException {

            if (text != null && text.matches("[0-9 .-]+")) {
                super.insertString(fb, offset, text, attr);
            }
        }

        @Override
        public void replace(
            FilterBypass fb,
            int offset,
            int length,
            String text,
            AttributeSet attrs
        ) throws BadLocationException {

            if (text == null || text.matches("[0-9 .-]*")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }

    // ==========================================
    // SUMMARY COUNTS
    // ==========================================

    private JPanel createSummaryCard(
        String iconFile,
        JLabel countLabel,
        Color background
    ) {

        JPanel card = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 8, 15)
        );

        card.setBackground(background);
        card.setBorder(
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );

        JLabel iconLabel = new JLabel(loadIcon(iconFile, 25, 25));

        countLabel.setFont(new Font("Arial", Font.BOLD, 13));
        countLabel.setForeground(DARK);

        card.add(iconLabel);
        card.add(countLabel);

        return card;
    }

    private void updateSummary() {

        int available = 0;
        int occupied = 0;
        int defective = 0;

        for (int i = 0; i < TOTAL_COMPUTERS; i++) {

            String status = statusLabels[i].getText();

            if (status.equalsIgnoreCase("Available")) {
                available++;
            } else if (status.equalsIgnoreCase("Occupied")) {
                occupied++;
            } else if (status.equalsIgnoreCase("Defective")) {
                defective++;
            }
        }

        availableCount.setText("Available  " + available);
        occupiedCount.setText("Occupied  " + occupied);
        defectiveCount.setText("Defective  " + defective);
    }

    // ==========================================
    // DEFECTIVE COMPUTER
    // ==========================================

    public void setComputerDefective(int index) {

        if (index < 0 || index >= TOTAL_COMPUTERS) {
            return;
        }

        applyComputerStatus(index, "Defective", null);
        updateSummary();
    }

    // ==========================================
    // LOAD ICONS
    // ==========================================

    private ImageIcon loadIcon(
        String fileName,
        int width,
        int height
    ) {

        String path = "icons/" + fileName;
        File file = new File(path);

        if (!file.exists()) {
            System.out.println("Icon not found: " + path);
            return null;
        }

        ImageIcon originalIcon = new ImageIcon(path);

        Image image = originalIcon.getImage().getScaledInstance(
            width,
            height,
            Image.SCALE_SMOOTH
        );

        return new ImageIcon(image);
    }

    // ==========================================
    // MAIN
    // ==========================================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentInterface::new);
    }
}
