
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class AdminLogin extends JFrame {

    private final Color BG = new Color(250, 244, 241);
    private final Color GREEN = new Color(224, 233, 207);
    private final Color CARD = new Color(255, 252, 249);
    private final Color PINK = new Color(244, 190, 202);
    private final Color DARK = new Color(48, 57, 43);
    private final Color MUTED = new Color(110, 125, 100);

    private JTextField usernameField;
    private JPasswordField passwordField;

    public AdminLogin() {

        setTitle("Com & Go - Admin Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 650));

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(BG);

        // LEFT PANEL
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(BG);

        JPanel branding = new JPanel();
        branding.setLayout(new BoxLayout(branding, BoxLayout.Y_AXIS));
        branding.setBackground(BG);

        // LOGO
        ImageIcon originalLogo = new ImageIcon("icons/logo.png");

        JLabel logoImage;

        if (originalLogo.getIconWidth() > 0) {
            Image scaledImage = originalLogo.getImage().getScaledInstance(
                190, 190, Image.SCALE_SMOOTH
            );
            logoImage = new JLabel(new ImageIcon(scaledImage));
        } else {
            logoImage = new JLabel("COM & GO");
            logoImage.setFont(new Font("SansSerif", Font.BOLD, 35));
            logoImage.setForeground(DARK);
        }

        logoImage.setAlignmentX(Component.CENTER_ALIGNMENT);

        // SYSTEM NAME
        JLabel systemName = new JLabel("COM & GO");
        systemName.setFont(new Font("SansSerif", Font.BOLD, 38));
        systemName.setForeground(DARK);
        systemName.setAlignmentX(Component.CENTER_ALIGNMENT);

        // TAGLINE
        JLabel tagline = new JLabel("COMPUTER LABORATORY");
        tagline.setFont(new Font("SansSerif", Font.BOLD, 13));
        tagline.setForeground(MUTED);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        // DESCRIPTION
        JLabel description = new JLabel(
            "<html><div style='text-align:center;'>"
            + "Computer Laboratory Monitoring<br>"
            + "and Student Usage Management System"
            + "</div></html>"
        );

        description.setFont(new Font("SansSerif", Font.PLAIN, 16));
        description.setForeground(DARK);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        // DECORATIVE LINE
        JPanel accentLine = new JPanel();
        accentLine.setBackground(PINK);
        accentLine.setMaximumSize(new Dimension(65, 5));
        accentLine.setPreferredSize(new Dimension(65, 5));
        accentLine.setAlignmentX(Component.CENTER_ALIGNMENT);

        // LEFT PANEL CONTENT
        branding.add(logoImage);
        branding.add(Box.createVerticalStrut(10));
        branding.add(systemName);
        branding.add(Box.createVerticalStrut(10));
        branding.add(accentLine);
        branding.add(Box.createVerticalStrut(18));
        branding.add(tagline);
        branding.add(Box.createVerticalStrut(15));
        branding.add(description);

        leftPanel.add(branding);

        // RIGHT PANEL
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(GREEN);

        // LOGIN CARD
        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(CARD);
        loginCard.setBorder(new EmptyBorder(45, 45, 40, 45));
        loginCard.setPreferredSize(new Dimension(430, 520));

        // ADMIN ICON
        JLabel adminIcon = new JLabel("ADMINISTRATOR");
        adminIcon.setFont(new Font("SansSerif", Font.BOLD, 11));
        adminIcon.setForeground(MUTED);
        adminIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        // TITLE
        JLabel loginTitle = new JLabel("Welcome Back!");
        loginTitle.setFont(new Font("SansSerif", Font.BOLD, 30));
        loginTitle.setForeground(DARK);
        loginTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // SUBTITLE
        JLabel loginSubtitle = new JLabel("Sign in to access your dashboard");
        loginSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        loginSubtitle.setForeground(MUTED);
        loginSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // USERNAME
        JLabel usernameLabel = createLabel("Username");
        usernameField = createField();

        // PASSWORD
        JLabel passwordLabel = createLabel("Password");
        passwordField = new JPasswordField();
        styleField(passwordField);

        // SHOW PASSWORD
        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setFont(new Font("SansSerif", Font.PLAIN, 12));
        showPassword.setForeground(DARK);
        showPassword.setBackground(CARD);
        showPassword.setAlignmentX(Component.CENTER_ALIGNMENT);
        showPassword.setFocusPainted(false);

        passwordField.setEchoChar('•');

        showPassword.addActionListener(e -> {
            passwordField.setEchoChar(
                showPassword.isSelected() ? (char) 0 : '•'
            );
        });

        // LOGIN BUTTON
        JButton loginButton = new JButton("Sign In");
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        loginButton.setForeground(DARK);
        loginButton.setBackground(PINK);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(new EmptyBorder(12, 20, 12, 20));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(340, 48));
        loginButton.setPreferredSize(new Dimension(340, 48));

        loginButton.addActionListener(e -> login());

        // ENTER KEY LOGIN
        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> login());

        // FOOTER
        JLabel footer = new JLabel("COM & GO");
        footer.setFont(new Font("SansSerif", Font.BOLD, 11));
        footer.setForeground(MUTED);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ADD TO CARD
        loginCard.add(adminIcon);
        loginCard.add(Box.createVerticalStrut(15));
        loginCard.add(loginTitle);
        loginCard.add(Box.createVerticalStrut(8));
        loginCard.add(loginSubtitle);
        loginCard.add(Box.createVerticalStrut(35));

        loginCard.add(usernameLabel);
        loginCard.add(Box.createVerticalStrut(8));
        loginCard.add(usernameField);
        loginCard.add(Box.createVerticalStrut(22));

        loginCard.add(passwordLabel);
        loginCard.add(Box.createVerticalStrut(8));
        loginCard.add(passwordField);
        loginCard.add(Box.createVerticalStrut(10));

        loginCard.add(showPassword);
        loginCard.add(Box.createVerticalStrut(25));

        loginCard.add(loginButton);
        loginCard.add(Box.createVerticalStrut(30));
        loginCard.add(footer);

        rightPanel.add(loginCard);

        // MAIN LAYOUT
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);
        setLocationRelativeTo(null);
    }

    // LABEL STYLE
    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(DARK);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setHorizontalAlignment(SwingConstants.CENTER);

        return label;
    }

    private JTextField createField() {

        JTextField field = new JTextField();
        styleField(field);

        return field;
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(DARK);
        field.setBackground(Color.WHITE);

        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 218, 201), 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));

        field.setMaximumSize(new Dimension(340, 45));
        field.setPreferredSize(new Dimension(340, 45));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    // LOGIN FUNCTION
    private void login() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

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
        }
    }

    // MAIN
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new AdminLogin().setVisible(true);
        });
    }
}
