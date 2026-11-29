
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;

<<<<<<< HEAD
=======

>>>>>>> 1842f635719907aab7f86b30689d16dbf4d1f4c6
public class AdminDashboard extends JFrame {

    // COLORS
    private final Color SAGE = new Color(215, 226, 195);
    private final Color DARK_SAGE = new Color(215, 226, 195);
    private final Color PINK = new Color(239, 174, 187);
    private final Color CREAM = new Color(250, 246, 240);
    private final Color LIGHT_GREEN = new Color(231, 240, 223);
    private final Color LIGHT_YELLOW = new Color(251, 231, 206);
    private final Color LIGHT_RED = new Color(245, 221, 226);
    private final Color TEXT = new Color(45, 45, 45);

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel sidebar;

    private JButton dashboardButton;
    private JButton computersButton;
    private JButton recordsButton;
    private JButton notificationsButton;

    private JLabel totalLabel;
    private JLabel availableLabel;
    private JLabel occupiedLabel;
    private JLabel defectiveLabel;

    private JTable computerTable;
    private DefaultTableModel computerModel;
    private DonutChart donutChart;

    private DefaultTableModel recentUsageModel;
    private JTable recentUsageTable;

    private DefaultTableModel recordsModel;
    private JTable recordsTable;

    private JLabel legendAvailableLabel;
    private JLabel legendOccupiedLabel;
    private JLabel legendDefectiveLabel;

    private String[] computerIDs = new String[20];
    private String[] students = new String[20];
    private String[] studentNumbers = new String[20];
    private String[] timeIn = new String[20];
    private String[] timeOut = new String[20];
    private String[] statuses = new String[20];

    public AdminDashboard() {
        setTitle("Com & Go - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 650));

        getContentPane().setBackground(CREAM);

        initializeComputers();
        createLayout();

        setVisible(true);
    }

    private void initializeComputers() {
        for (int i = 0; i < 20; i++) {
            computerIDs[i] = String.format("PC-%02d", i + 1);
            students[i] = "-";
            studentNumbers[i] = "-";
            timeIn[i] = "-";
            timeOut[i] = "-";
            statuses[i] = "Available";
        }

        students[0] = "Daniella Ramirez";
        studentNumbers[0] = "2026-0001";
        timeIn[0] = "2:15 PM";
        timeOut[0] = "3:15 PM";
        statuses[0] = "Occupied";

        students[3] = "Kyle Valino";
        studentNumbers[3] = "2026-0002";
        timeIn[3] = "1:50 PM";
        timeOut[3] = "3:30 PM";
        statuses[3] = "Occupied";

        students[6] = "Princess Sahali";
        studentNumbers[6] = "2026-0003";
        timeIn[6] = "2:00 PM";
        timeOut[6] = "4:00 PM";
        statuses[6] = "Occupied";

        students[10] = "Student 04";
        studentNumbers[10] = "2026-0004";
        timeIn[10] = "2:30 PM";
        timeOut[10] = "3:30 PM";
        statuses[10] = "Occupied";

        students[11] = "Student 05";
        studentNumbers[11] = "2026-0005";
        timeIn[11] = "2:40 PM";
        timeOut[11] = "3:40 PM";
        statuses[11] = "Occupied";

        students[12] = "Student 06";
        studentNumbers[12] = "2026-0006";
        timeIn[12] = "2:45 PM";
        timeOut[12] = "4:00 PM";
        statuses[12] = "Occupied";

        statuses[8] = "Defective";
        statuses[9] = "Defective";
    }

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

    private JPanel createSidebar() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setBackground(DARK_SAGE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        try {
            ImageIcon icon = new ImageIcon("icons/logo.png");
            Image scaled = icon.getImage().getScaledInstance(
                100, 100, Image.SCALE_SMOOTH
            );
            logo.setIcon(new ImageIcon(scaled));
        } catch (Exception ex) {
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

        dashboardButton.addActionListener(e -> {
            cardLayout.show(mainPanel, "Dashboard");
            setActiveButton(dashboardButton);
        });

        computersButton.addActionListener(e -> {
            cardLayout.show(mainPanel, "Computers");
            setActiveButton(computersButton);
        });

        recordsButton.addActionListener(e -> {
            cardLayout.show(mainPanel, "Records");
            setActiveButton(recordsButton);
        });

        notificationsButton.addActionListener(e -> {
            cardLayout.show(mainPanel, "Notifications");
            setActiveButton(notificationsButton);
        });

        logoutButton.addActionListener(e -> logout());

        return panel;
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

        JLabel subtitle = new JLabel("Computer Laboratory Overview");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(TEXT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(title);
        topPanel.add(Box.createVerticalStrut(5));
        topPanel.add(subtitle);
        topPanel.add(Box.createVerticalStrut(6));

        panel.add(topPanel, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(CREAM);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel cards = new JPanel(new GridLayout(1, 4, 10, 10));
        cards.setBackground(CREAM);

        totalLabel = new JLabel("20");
        availableLabel = new JLabel("0");
        occupiedLabel = new JLabel("0");
        defectiveLabel = new JLabel("0");

        cards.add(createSummaryCard(
            "Total Computers", totalLabel, LIGHT_GREEN
        ));
        cards.add(createSummaryCard(
            "Available", availableLabel, LIGHT_GREEN
        ));
        cards.add(createSummaryCard(
            "Occupied", occupiedLabel, LIGHT_YELLOW
        ));
        cards.add(createSummaryCard(
            "Defective", defectiveLabel, LIGHT_RED
        ));

        content.add(cards);
        content.add(Box.createVerticalStrut(10));

        JPanel lowerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        lowerPanel.setBackground(CREAM);
        lowerPanel.add(createStatusChartPanel());
        lowerPanel.add(createNotificationsPreview());

        lowerPanel.setPreferredSize(new Dimension(900, 185));
        lowerPanel.setMinimumSize(new Dimension(600, 165));
        lowerPanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 185)
        );

        content.add(lowerPanel);
        content.add(Box.createVerticalStrut(10));

        JPanel usagePanel = createRecentUsagePanel();

        usagePanel.setPreferredSize(new Dimension(900, 310));
        usagePanel.setMinimumSize(new Dimension(600, 250));
        usagePanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 310)
        );

        content.add(usagePanel);

        panel.add(content, BorderLayout.CENTER);

        refreshDashboard();

        return panel;
    }

    private JPanel createSummaryCard(
        String title,
        JLabel valueLabel,
        Color color
    ) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);

        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1, true),
            new EmptyBorder(12, 15, 12, 15)
        ));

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

    private JPanel createStatusChartPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        panel.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));

        JLabel title = new JLabel("Computer Status Overview");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(TEXT);

        panel.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(5, 5));
        content.setBackground(Color.WHITE);

        donutChart = new DonutChart();
        donutChart.setPreferredSize(new Dimension(90, 90));

        content.add(donutChart, BorderLayout.CENTER);

        JPanel legend = new JPanel();
        legend.setLayout(new BoxLayout(legend, BoxLayout.Y_AXIS));
        legend.setBackground(Color.WHITE);
        legend.setBorder(new EmptyBorder(5, 2, 5, 2));

        legendAvailableLabel = new JLabel("0");
        legendOccupiedLabel = new JLabel("0");
        legendDefectiveLabel = new JLabel("0");

        legend.add(createLegendItem(
            LIGHT_GREEN, "Available", legendAvailableLabel
        ));

        legend.add(Box.createVerticalStrut(3));

        legend.add(createLegendItem(
            LIGHT_YELLOW, "Occupied", legendOccupiedLabel
        ));

        legend.add(Box.createVerticalStrut(3));

        legend.add(createLegendItem(
            LIGHT_RED, "Defective", legendDefectiveLabel
        ));

        content.add(legend, BorderLayout.EAST);
        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createLegendItem(
        Color color,
        String text,
        JLabel valueLabel
    ) {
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
            setMinimumSize(new Dimension(150, 150));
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

            int total = available + occupied + defective;

            int size = Math.min(getWidth(), getHeight()) - 30;
            size = Math.max(size, 80);

            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            if (total > 0) {
                int availableAngle =
                    (int) Math.round(360.0 * available / total);

                int occupiedAngle =
                    (int) Math.round(360.0 * occupied / total);

                int defectiveAngle =
                    360 - availableAngle - occupiedAngle;

                int startAngle = 90;

                g2.setColor(LIGHT_GREEN);
                g2.fillArc(
                    x, y, size, size,
                    startAngle, availableAngle
                );

                startAngle += availableAngle;

                g2.setColor(LIGHT_YELLOW);
                g2.fillArc(
                    x, y, size, size,
                    startAngle, occupiedAngle
                );

                startAngle += occupiedAngle;

                g2.setColor(LIGHT_RED);
                g2.fillArc(
                    x, y, size, size,
                    startAngle, defectiveAngle
                );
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

    private JPanel createNotificationsPreview() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        panel.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));

        JLabel title = new JLabel("Recent Notifications");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(TEXT);

        panel.add(title);

        JLabel subtitle = new JLabel(
            "Updates from the computer laboratory"
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
        subtitle.setForeground(new Color(100, 100, 100));

        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(5));

        panel.add(createNotificationCard(8));
        panel.add(Box.createVerticalStrut(4));

        panel.add(createNotificationCard(9));
        panel.add(Box.createVerticalStrut(4));

        panel.add(createNotificationCard(6));
        panel.add(Box.createVerticalStrut(4));

        panel.add(createNotificationCard(0));

        return panel;
    }

    private JButton createNotificationCard(int computerIndex) {
        String status = statuses[computerIndex];
        String pcName = computerIDs[computerIndex];

        boolean defective = "Defective".equals(status);

        Color accent = defective ? LIGHT_RED : LIGHT_YELLOW;

        String statusText = defective
            ? "DEFECTIVE"
            : "OCCUPIED";

        JButton card = new JButton();

        card.setLayout(new BorderLayout(10, 5));
        card.setBackground(new Color(250, 248, 245));
        card.setForeground(TEXT);

        card.setBorder(new CompoundBorder(
            new LineBorder(accent, 1, true),
            new EmptyBorder(5, 8, 5, 8)
        ));

        card.setFocusPainted(false);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(
            new BoxLayout(textPanel, BoxLayout.Y_AXIS)
        );

        JLabel pcLabel = new JLabel(pcName);
        pcLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        pcLabel.setForeground(TEXT);

        JLabel detail = new JLabel(
            defective
                ? "Needs attention"
                : "Currently in use" +
                    (students[computerIndex].equals("-")
                        ? ""
                        : " — " + students[computerIndex])
        );

        detail.setFont(new Font("SansSerif", Font.PLAIN, 8));
        detail.setForeground(new Color(90, 90, 90));

        textPanel.add(pcLabel);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(detail);

        JLabel badge = new JLabel(statusText);
        badge.setOpaque(true);
        badge.setBackground(accent);
        badge.setForeground(TEXT);
        badge.setFont(new Font("SansSerif", Font.BOLD, 10));
        badge.setBorder(new EmptyBorder(5, 8, 5, 8));

        JLabel arrow = new JLabel("Manage  ›");
        arrow.setFont(new Font("SansSerif", Font.BOLD, 11));
        arrow.setForeground(TEXT);

        JPanel right = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 5, 0)
        );

        right.setOpaque(false);
        right.add(badge);
        right.add(arrow);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);

        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setPreferredSize(new Dimension(0, 34));
        card.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 34)
        );

        card.addActionListener(
            e -> openComputerStatus(computerIndex)
        );

        return card;
    }

    private JButton createClickableNotification(
        String message,
        int computerIndex
    ) {
        JButton button = new JButton("•  " + message);

        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setForeground(TEXT);
        button.setBackground(Color.WHITE);
        button.setBorder(
            BorderFactory.createEmptyBorder(5, 0, 5, 0)
        );

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(
            e -> openComputerStatus(computerIndex)
        );

        return button;
    }

    private void openComputerStatus(int computerIndex) {
        cardLayout.show(mainPanel, "Computers");
        setActiveButton(computersButton);

        if (computerTable != null
                && computerIndex >= 0
                && computerIndex < computerTable.getModel().getRowCount()) {

            int viewRow =
                computerTable.convertRowIndexToView(computerIndex);

            if (viewRow >= 0) {
                computerTable.setRowSelectionInterval(
                    viewRow, viewRow
                );

                computerTable.scrollRectToVisible(
                    computerTable.getCellRect(viewRow, 4, true)
                );

                computerTable.editCellAt(viewRow, 4);

                Component editor =
                    computerTable.getEditorComponent();

                if (editor instanceof JComboBox) {
                    ((JComboBox<?>) editor).requestFocusInWindow();
                }
            }
        }
    }

    private JPanel createRecentUsagePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Color.WHITE);

        panel.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1, true),
            new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel title = new JLabel("Current Student Usage");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT);

        panel.add(title, BorderLayout.NORTH);

        String[] columns = {
            "Computer ID",
            "Student Name",
            "Time In",
            "Expected Time Out"
        };

        recentUsageModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        updateRecentUsageModel();

        recentUsageTable = new JTable(recentUsageModel);

        styleTable(recentUsageTable);
        recentUsageTable.setAutoCreateRowSorter(true);
        recentUsageTable.setRowHeight(25);

        JScrollPane usageScrollPane =
            new JScrollPane(recentUsageTable);

        styleScrollPane(usageScrollPane);

        usageScrollPane.setPreferredSize(
            new Dimension(800, 260)
        );

        usageScrollPane.setMinimumSize(
            new Dimension(400, 220)
        );

        panel.add(usageScrollPane, BorderLayout.CENTER);

        panel.setPreferredSize(new Dimension(800, 300));
        panel.setMinimumSize(new Dimension(400, 250));

        panel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 300)
        );

        return panel;
    }

    private JPanel createComputerManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(CREAM);
        panel.setBorder(new EmptyBorder(30, 35, 30, 35));

        JLabel title = new JLabel("Computer Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "View and update computer statuses"
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(TEXT);

        JPanel header = new JPanel();

        header.setBackground(CREAM);
        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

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
            "Time In",
            "Expected Time Out",
            "Status"
        };

        computerModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        for (int i = 0; i < 20; i++) {
            computerModel.addRow(new Object[]{
                computerIDs[i],
                students[i],
                timeIn[i],
                timeOut[i],
                statuses[i]
            });
        }

        computerTable = new JTable(computerModel);

        styleTable(computerTable);
        computerTable.setAutoCreateRowSorter(true);

        // STATUS DROPDOWN COLORS
        JComboBox<String> statusComboBox = new JComboBox<>(
            new String[]{
                "Available",
                "Occupied",
                "Defective"
            }
        );

        statusComboBox.setBackground(CREAM);
        statusComboBox.setForeground(TEXT);
        statusComboBox.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );
        statusComboBox.setFocusable(false);
        statusComboBox.setBorder(
            new LineBorder(SAGE, 1)
        );

        // DROPDOWN OPTION COLORS
        statusComboBox.setRenderer(
            new DefaultListCellRenderer() {

                @Override
                public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
                ) {

                    JLabel label = (JLabel)
                        super.getListCellRendererComponent(
                            list,
                            value,
                            index,
                            isSelected,
                            cellHasFocus
                        );

                    label.setFont(
                        new Font("SansSerif", Font.PLAIN, 14)
                    );

                    label.setForeground(TEXT);

                    if (isSelected) {
                        label.setBackground(PINK);
                    } else {
                        label.setBackground(Color.WHITE);
                    }

                    label.setBorder(
                        new EmptyBorder(5, 8, 5, 8)
                    );

                    return label;
                }
            }
        );

        computerTable.getColumnModel()
            .getColumn(4)
            .setCellEditor(
                new DefaultCellEditor(statusComboBox)
            );

        computerTable.setRowHeight(40);

        computerModel.addTableModelListener(e -> {

            if (e.getType()
                    == javax.swing.event.TableModelEvent.UPDATE
                    && e.getColumn() == 4
                    && e.getFirstRow() >= 0) {

                int row = e.getFirstRow();

                String newStatus = (String)
                    computerModel.getValueAt(row, 4);

                statuses[row] = newStatus;

                if (!"Occupied".equals(newStatus)) {

                    students[row] = "-";
                    timeIn[row] = "-";
                    timeOut[row] = "-";

                    computerModel.setValueAt("-", row, 1);
                    computerModel.setValueAt("-", row, 2);
                    computerModel.setValueAt("-", row, 3);
                }

                updateRecordsModel();
                updateRecentUsageModel();
                refreshDashboard();
            }
        });

        JScrollPane scrollPane =
            new JScrollPane(computerTable);

        styleScrollPane(scrollPane);

        scrollPane.setBorder(
            new LineBorder(new Color(220, 220, 220))
        );

        panel.add(scrollPane, BorderLayout.CENTER);

        JLabel note = new JLabel(
            "Note: Changing the status to Available or Defective clears the assigned student information."
        );

        note.setForeground(TEXT);
        note.setFont(
            new Font("SansSerif", Font.ITALIC, 12)
        );

        panel.add(note, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createRecordsPanel() {
        JPanel panel = new JPanel(
            new BorderLayout(12, 12)
        );

        panel.setBackground(CREAM);
        panel.setBorder(
            new EmptyBorder(30, 35, 30, 35)
        );

        JLabel title = new JLabel("Student Records");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel(
            "List of students currently assigned to laboratory computers"
        );

        subtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 15)
        );

        subtitle.setForeground(TEXT);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel header = new JPanel();

        header.setBackground(CREAM);
        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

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
            "Status"
        };

        recordsModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        updateRecordsModel();

        recordsTable = new JTable(recordsModel);

        styleTable(recordsTable);
        recordsTable.setAutoCreateRowSorter(true);
        recordsTable.setRowHeight(40);

        JScrollPane scrollPane =
            new JScrollPane(recordsTable);

        styleScrollPane(scrollPane);

        scrollPane.setBorder(
            new LineBorder(new Color(220, 220, 220))
        );

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createNotificationsPanel() {
        JPanel panel = new JPanel(
            new BorderLayout(10, 10)
        );

        panel.setBackground(CREAM);
        panel.setBorder(
            new EmptyBorder(30, 35, 30, 35)
        );

        JLabel title = new JLabel("Notifications");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel message = new JLabel(
            "Click a computer notification to open its status dropdown."
        );

        message.setFont(
            new Font("SansSerif", Font.PLAIN, 15)
        );

        message.setForeground(TEXT);
        message.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel header = new JPanel(
            new BorderLayout(5, 5)
        );

        header.setBackground(CREAM);
        header.add(title, BorderLayout.NORTH);
        header.add(message, BorderLayout.SOUTH);

        panel.add(header, BorderLayout.NORTH);

        JPanel list = new JPanel();

        list.setBackground(Color.WHITE);
        list.setLayout(
            new BoxLayout(list, BoxLayout.Y_AXIS)
        );

        list.setBorder(
            new EmptyBorder(20, 20, 20, 20)
        );

        for (int i = 0; i < 20; i++) {

            final int index = i;

            String noteText =
                computerIDs[i] + " — " + statuses[i];

            if ("Occupied".equals(statuses[i])) {
                noteText += " (" + students[i] + ")";
            }

            JButton note = createClickableNotification(
                noteText, index
            );

            note.setAlignmentX(Component.LEFT_ALIGNMENT);

            list.add(note);
            list.add(Box.createVerticalStrut(5));
        }

        JScrollPane notificationScrollPane =
            new JScrollPane(list);

        styleScrollPane(notificationScrollPane);

        panel.add(
            notificationScrollPane,
            BorderLayout.CENTER
        );

        return panel;
    }

    private void updateRecordsModel() {
        if (recordsModel == null) return;

        recordsModel.setRowCount(0);

        for (int i = 0; i < computerIDs.length; i++) {

            if ("Occupied".equals(statuses[i])) {

                recordsModel.addRow(new Object[]{
                    computerIDs[i],
                    studentNumbers[i],
                    students[i],
                    timeIn[i],
                    timeOut[i],
                    statuses[i]
                });
            }
        }
    }

    private void updateRecentUsageModel() {
        if (recentUsageModel == null) return;

        recentUsageModel.setRowCount(0);

        for (int i = 0; i < computerIDs.length; i++) {

            if ("Occupied".equals(statuses[i])) {

                recentUsageModel.addRow(new Object[]{
                    computerIDs[i],
                    students[i],
                    timeIn[i],
                    timeOut[i]
                });
            }
        }
    }

    private void refreshDashboard() {
        if (totalLabel == null) return;

        totalLabel.setText("20");

        availableLabel.setText(
            String.valueOf(countStatus("Available"))
        );

        occupiedLabel.setText(
            String.valueOf(countStatus("Occupied"))
        );

        defectiveLabel.setText(
            String.valueOf(countStatus("Defective"))
        );

        if (legendAvailableLabel != null) {
            legendAvailableLabel.setText(
                String.valueOf(countStatus("Available"))
            );
        }

        if (legendOccupiedLabel != null) {
            legendOccupiedLabel.setText(
                String.valueOf(countStatus("Occupied"))
            );
        }

        if (legendDefectiveLabel != null) {
            legendDefectiveLabel.setText(
                String.valueOf(countStatus("Defective"))
            );
        }

        if (donutChart != null) {
            donutChart.repaint();
        }

        mainPanel.repaint();
        mainPanel.revalidate();
    }

    private int countStatus(String status) {
        int count = 0;

        for (String s : statuses) {
            if (status.equals(s)) {
                count++;
            }
        }

        return count;
    }

    private void styleTable(JTable table) {

        table.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(230, 230, 230));
        table.setRowHeight(35);

        table.setSelectionBackground(PINK);
        table.setSelectionForeground(TEXT);

        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        JTableHeader header = table.getTableHeader();

        header.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        header.setBackground(SAGE);
        header.setForeground(TEXT);
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        // CLEAR PINK SELECTION WHEN CLICKING OUTSIDE THE TABLE
        table.addFocusListener(
            new java.awt.event.FocusAdapter() {

                @Override
                public void focusLost(
                    java.awt.event.FocusEvent e
                ) {

                    Component next = e.getOppositeComponent();

                    if (next == null
                            || !SwingUtilities.isDescendingFrom(
                                next, table
                            )) {

                        table.clearSelection();
                    }
                }
            }
        );
    }

    // THEME-MATCHED SCROLLBARS
    private void styleScrollPane(JScrollPane scrollPane) {

        scrollPane.setBorder(
            new LineBorder(
                new Color(225, 226, 216),
                1,
                true
            )
        );

        scrollPane.getViewport().setBackground(Color.WHITE);

        scrollPane.getVerticalScrollBar()
            .setUnitIncrement(16);

        scrollPane.getHorizontalScrollBar()
            .setUnitIncrement(16);

        styleScrollBar(
            scrollPane.getVerticalScrollBar()
        );

        styleScrollBar(
            scrollPane.getHorizontalScrollBar()
        );
    }

    private void styleScrollBar(JScrollBar scrollBar) {

        scrollBar.setPreferredSize(
            new Dimension(11, 11)
        );

        scrollBar.setBackground(CREAM);
        scrollBar.setForeground(PINK);
        scrollBar.setBorder(null);

        scrollBar.setUI(new BasicScrollBarUI() {

            private Color trackColor =
                new Color(246, 245, 237);

            private Color thumbColor =
                new Color(224, 184, 194);

            private final Color thumbHoverColor =
                new Color(210, 157, 173);

            @Override
            protected void configureScrollBarColors() {

                thumbColor = new Color(224, 184, 194);
                trackColor = new Color(246, 245, 237);
            }

            @Override
            protected JButton createDecreaseButton(
                int orientation
            ) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(
                int orientation
            ) {
                return createZeroButton();
            }

            private JButton createZeroButton() {

                JButton button = new JButton();

                button.setPreferredSize(
                    new Dimension(0, 0)
                );

                button.setMinimumSize(
                    new Dimension(0, 0)
                );

                button.setMaximumSize(
                    new Dimension(0, 0)
                );

                button.setFocusable(false);
                button.setBorder(null);

                return button;
            }

            @Override
            protected void paintTrack(
                Graphics graphics,
                JComponent component,
                Rectangle bounds
            ) {

                Graphics2D g2 =
                    (Graphics2D) graphics.create();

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
                    8,
                    8
                );

                g2.dispose();
            }

            @Override
            protected void paintThumb(
                Graphics graphics,
                JComponent component,
                Rectangle bounds
            ) {

                if (bounds.isEmpty()
                        || !scrollbar.isEnabled()) {
                    return;
                }

                Graphics2D g2 =
                    (Graphics2D) graphics.create();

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
                    8,
                    8
                );

                g2.dispose();
            }
        });
    }

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            dispose();

            new AdminLogin().setVisible(true);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
            () -> new AdminDashboard()
        );
    }
}