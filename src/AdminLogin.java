import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class AdminLogin extends JFrame {

    private final Color BG = new Color(250, 244, 241);
    private final Color GREEN = new Color(224, 233, 207);
    private final Color CARD = new Color(255, 252, 249);
    private final Color PINK = new Color(232, 183, 198);
    private final Color PINK_HOVER = PINK;
    private final Color DARK = new Color(48, 57, 43);
    private final Color MUTED = new Color(110, 125, 100);
    private final Color FIELD_BORDER = new Color(210, 218, 201);

    private JTextField usernameField;
    private JPasswordField passwordField;

    public AdminLogin() {
        setTitle("Com & Go - Admin Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 650));

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(BG);

        // LEFT BRANDING PANEL
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(BG);
        JPanel branding = new JPanel();
        branding.setLayout(new BoxLayout(branding, BoxLayout.Y_AXIS));
        branding.setBackground(BG);

        JLabel logoImage = loadLogo();
        logoImage.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel systemName = new JLabel("COM & GO");
        systemName.setFont(new Font("SansSerif", Font.BOLD, 40));
        systemName.setForeground(DARK);
        systemName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel accentLine = new JPanel();
        accentLine.setBackground(PINK);
        accentLine.setPreferredSize(new Dimension(82, 5));
        accentLine.setMaximumSize(new Dimension(82, 5));
        accentLine.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("COMPUTER LABORATORY");
        tagline.setFont(new Font("SansSerif", Font.BOLD, 14));
        tagline.setForeground(MUTED);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
            "<html><div style='text-align:center; line-height:1.5;'>"
            + "Computer Laboratory Monitoring<br>"
            + "and Student Usage Management System"
            + "</div></html>"
        );
        description.setFont(new Font("SansSerif", Font.PLAIN, 17));
        description.setForeground(DARK);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        branding.add(logoImage);
        branding.add(Box.createVerticalStrut(14));
        branding.add(systemName);
        branding.add(Box.createVerticalStrut(13));
        branding.add(accentLine);
        branding.add(Box.createVerticalStrut(22));
        branding.add(tagline);
        branding.add(Box.createVerticalStrut(16));
        branding.add(description);
        leftPanel.add(branding);

        // RIGHT LOGIN PANEL
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(GREEN);

        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(CARD);
        loginCard.setBorder(new CompoundBorder(
            new LineBorder(new Color(236, 232, 222), 1, true),
            new EmptyBorder(42, 48, 38, 48)
        ));
        loginCard.setPreferredSize(new Dimension(490, 585));

        JLabel adminTag = new JLabel("ADMINISTRATOR");
        adminTag.setFont(new Font("SansSerif", Font.BOLD, 12));
        adminTag.setForeground(MUTED);
        adminTag.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel loginTitle = new JLabel("Welcome Back!");
        loginTitle.setFont(new Font("SansSerif", Font.BOLD, 34));
        loginTitle.setForeground(DARK);
        loginTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel loginSubtitle = new JLabel("Sign in to access your dashboard");
        loginSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        loginSubtitle.setForeground(MUTED);
        loginSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = createField("Enter your username");
        passwordField = createPasswordField("Enter your password");

        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setFont(new Font("SansSerif", Font.PLAIN, 12));
        showPassword.setForeground(DARK);
        showPassword.setBackground(CARD);
        showPassword.setFocusPainted(false);
        showPassword.setAlignmentX(Component.CENTER_ALIGNMENT);
        showPassword.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel showPasswordPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        showPasswordPanel.setBackground(CARD);
        showPasswordPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        showPasswordPanel.setMaximumSize(new Dimension(350, 28));
        showPasswordPanel.add(showPassword);
        passwordField.setEchoChar('\u2022');
        showPassword.addActionListener(e -> passwordField.setEchoChar(
            showPassword.isSelected() ? (char) 0 : '\u2022'
        ));

        JButton loginButton = new JButton("Sign In");
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        loginButton.setForeground(DARK);
        loginButton.setBackground(PINK);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(new EmptyBorder(13, 20, 13, 20));
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(350, 50));
        loginButton.setPreferredSize(new Dimension(350, 50));
        loginButton.setMinimumSize(new Dimension(350, 50));
        loginButton.addActionListener(e -> login());
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                loginButton.setBackground(PINK);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                loginButton.setBackground(PINK);
            }
        });

        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> login());

        JLabel footer = new JLabel("COM & GO");
        footer.setFont(new Font("SansSerif", Font.BOLD, 11));
        footer.setForeground(MUTED);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginCard.add(adminTag);
        loginCard.add(Box.createVerticalStrut(17));
        loginCard.add(loginTitle);
        loginCard.add(Box.createVerticalStrut(9));
        loginCard.add(loginSubtitle);
        loginCard.add(Box.createVerticalStrut(36));

        loginCard.add(createFieldGroup("Username", usernameField));
        loginCard.add(Box.createVerticalStrut(22));
        loginCard.add(createFieldGroup("Password", passwordField));
        loginCard.add(Box.createVerticalStrut(9));
        loginCard.add(showPasswordPanel);
        loginCard.add(Box.createVerticalStrut(26));
        loginCard.add(loginButton);
        loginCard.add(Box.createVerticalStrut(29));
        loginCard.add(footer);

        rightPanel.add(loginCard);
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        add(mainPanel);
        setLocationRelativeTo(null);
    }

    private JLabel loadLogo() {
        ImageIcon icon = new ImageIcon("icons/logo.png");
        if (icon.getIconWidth() > 0) {
            Image image = icon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
            return new JLabel(new ImageIcon(image));
        }
        JLabel fallback = new JLabel("COM & GO");
        fallback.setFont(new Font("SansSerif", Font.BOLD, 32));
        fallback.setForeground(DARK);
        return fallback;
    }

    private JPanel createFieldGroup(String labelText, JTextField field) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setBackground(CARD);
        group.setAlignmentX(Component.CENTER_ALIGNMENT);
        group.setMaximumSize(new Dimension(350, 75));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.add(label);
        group.add(Box.createVerticalStrut(8));
        group.add(field);
        return group;
    }

    private JTextField createField(String placeholder) {
        JTextField field = new JTextField();
        styleField(field);
        addPlaceholder(field, placeholder);
        return field;
    }

    private JPasswordField createPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField();
        styleField(field);
        field.setEchoChar((char) 0);
        field.setText(placeholder);
        field.setForeground(new Color(155, 158, 148));
        field.putClientProperty("placeholder", placeholder);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                if (isPlaceholder(field)) {
                    field.setText("");
                    field.setForeground(DARK);
                    field.setEchoChar('\u2022');
                }
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getPassword().length == 0) {
                    field.setText(placeholder);
                    field.setForeground(new Color(155, 158, 148));
                    field.setEchoChar((char) 0);
                }
            }
        });
        return field;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(DARK);
        field.setBackground(Color.WHITE);
        field.setBorder(new CompoundBorder(
            new LineBorder(FIELD_BORDER, 1, true),
            new EmptyBorder(11, 13, 11, 13)
        ));
        field.setPreferredSize(new Dimension(350, 46));
        field.setMaximumSize(new Dimension(350, 46));
        field.setMinimumSize(new Dimension(350, 46));
    }

    private void addPlaceholder(JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(new Color(155, 158, 148));
        field.putClientProperty("placeholder", placeholder);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(DARK);
                }
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(new Color(155, 158, 148));
                }
            }
        });
    }

    private boolean isPlaceholder(JTextField field) {
        return field.getText().equals(field.getClientProperty("placeholder"));
    }

    private void login() {
        String username = isPlaceholder(usernameField) ? "" : usernameField.getText().trim();
        String password = isPlaceholder(passwordField) ? "" : new String(passwordField.getPassword());

        // TEMPORARY DEMO CREDENTIALS
        if (username.equals("admin") && password.equals("admin123")) {
            new AdminDashboard().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Incorrect username or password.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE
            );
            passwordField.setText("");
            passwordField.setForeground(DARK);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminLogin().setVisible(true));
    }
}
