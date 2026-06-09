import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginPage extends JFrame implements ActionListener {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;
    private AnimatedBackgroundPanel bgPanel;

    public LoginPage() {
        setTitle("Digital Time Capsule - Login");
        setSize(450, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Particle background
        bgPanel = new AnimatedBackgroundPanel();
        bgPanel.setLayout(null);
        setContentPane(bgPanel);

        // Glassmorphic Card Panel
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ThemeManager.Theme t = ThemeManager.getCurrentTheme();
                // Glassmorphism: semi-transparent panel background
                g2d.setColor(new Color(t.panelBg.getRed(), t.panelBg.getGreen(), t.panelBg.getBlue(), 220));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2d.setColor(t.accent);
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 25, 25);
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(null);
        card.setBounds(50, 40, 350, 310);
        bgPanel.add(card);

        // Title
        JLabel title = new JLabel("DIGITAL CAPSULE");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        ThemeManager.styleLabel(title, true);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBounds(20, 20, 310, 35);
        card.add(title);

        // Username
        JLabel userLabel = new JLabel("Username:");
        ThemeManager.styleLabel(userLabel, false);
        userLabel.setBounds(30, 80, 290, 20);
        card.add(userLabel);

        usernameField = new JTextField();
        ThemeManager.styleTextField(usernameField);
        usernameField.setBounds(30, 105, 290, 30);
        card.add(usernameField);

        // Password
        JLabel passLabel = new JLabel("Password:");
        ThemeManager.styleLabel(passLabel, false);
        passLabel.setBounds(30, 145, 290, 20);
        card.add(passLabel);

        passwordField = new JPasswordField();
        ThemeManager.styleTextField(passwordField); // also inherits focus borders
        passwordField.setBounds(30, 170, 290, 30);
        card.add(passwordField);

        // Buttons
        loginButton = new JButton("Login");
        ThemeManager.styleButton(loginButton);
        loginButton.setBounds(30, 230, 130, 35);
        card.add(loginButton);

        registerButton = new JButton("Register");
        ThemeManager.styleSecondaryButton(registerButton);
        registerButton.setBounds(190, 230, 130, 35);
        card.add(registerButton);

        loginButton.addActionListener(this);
        registerButton.addActionListener(this);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == registerButton) {
            showRegisterDialog();
        } else if (e.getSource() == loginButton) {
            loginUser();
        }
    }

    private void showRegisterDialog() {
        JDialog regDialog = new JDialog(this, "Create Account", true);
        regDialog.setSize(380, 420);
        regDialog.setLocationRelativeTo(this);
        regDialog.setLayout(null);

        ThemeManager.Theme t = ThemeManager.getCurrentTheme();

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(ThemeManager.getCurrentTheme().bg);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(null);
        panel.setBounds(0, 0, 380, 420);
        regDialog.add(panel);

        JLabel header = new JLabel("Register Account");
        ThemeManager.styleLabel(header, true);
        header.setBounds(30, 20, 320, 30);
        panel.add(header);

        JLabel userLbl = new JLabel("Username:");
        ThemeManager.styleLabel(userLbl, false);
        userLbl.setBounds(30, 70, 320, 20);
        panel.add(userLbl);

        JTextField regUser = new JTextField();
        ThemeManager.styleTextField(regUser);
        regUser.setBounds(30, 95, 300, 30);
        panel.add(regUser);

        JLabel emailLbl = new JLabel("Email Address:");
        ThemeManager.styleLabel(emailLbl, false);
        emailLbl.setBounds(30, 135, 320, 20);
        panel.add(emailLbl);

        JTextField regEmail = new JTextField();
        ThemeManager.styleTextField(regEmail);
        regEmail.setBounds(30, 160, 300, 30);
        panel.add(regEmail);

        JLabel passLbl = new JLabel("Password:");
        ThemeManager.styleLabel(passLbl, false);
        passLbl.setBounds(30, 200, 320, 20);
        panel.add(passLbl);

        JPasswordField regPass = new JPasswordField();
        ThemeManager.styleTextField(regPass);
        regPass.setBounds(30, 225, 300, 30);
        panel.add(regPass);

        JButton regSubmit = new JButton("Submit Registration");
        ThemeManager.styleButton(regSubmit);
        regSubmit.setBounds(30, 300, 300, 38);
        panel.add(regSubmit);

        regSubmit.addActionListener(evt -> {
            String uname = regUser.getText().trim();
            String email = regEmail.getText().trim();
            String pwd = new String(regPass.getPassword());

            if (uname.isEmpty() || email.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(regDialog, "All fields are required!", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(regDialog, "Invalid email format!", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (UserManager.getUser(uname) != null) {
                JOptionPane.showMessageDialog(regDialog, "Username already exists!", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Register Pending User
            User u = UserManager.registerUser(uname, pwd, email);
            if (u == null) {
                JOptionPane.showMessageDialog(regDialog, "Registration failed!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Mock Outbox Verification Code
            EmailMockService.showEmail(
                    u.email,
                    "Verify Your Digital Time Capsule Account",
                    "Hi " + u.username + ",\n\n" +
                            "Thank you for registering at Digital Time Capsule!\n" +
                            "Please enter the following verification code in the application to complete your signup:\n\n" +
                            "Verification Code: " + u.verificationCode + "\n\n" +
                            "Securely yours,\n" +
                            "The Capsule Team",
                    null
            );

            // Prompt Verification
            regDialog.dispose();
            promptEmailVerification(u);
        });

        regDialog.setVisible(true);
    }

    private void promptEmailVerification(User u) {
        String code = JOptionPane.showInputDialog(this, 
                "A verification email was sent to " + u.email + ".\nEnter the 6-digit code:", 
                "Email Verification", 
                JOptionPane.QUESTION_MESSAGE);

        if (code != null && code.equals(u.verificationCode)) {
            u.isVerified = true;
            UserManager.saveUsers();
            JOptionPane.showMessageDialog(this, "Account verified! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Verification failed or cancelled. You must verify your account before accessing.", "Verification Required", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loginUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User u = UserManager.authenticateUser(username, password);

        if (u != null) {
            // Check verification status
            if (!u.isVerified && !u.username.equalsIgnoreCase("admin")) {
                // If unverified, prompt code entry again
                int sendNew = JOptionPane.showConfirmDialog(this, 
                        "This account is not verified. Would you like us to resend the verification email?",
                        "Unverified Account",
                        JOptionPane.YES_NO_OPTION);
                if (sendNew == JOptionPane.YES_OPTION) {
                    int code = (int)(Math.random() * 900000) + 100000;
                    u.verificationCode = String.valueOf(code);
                    UserManager.saveUsers();
                    
                    EmailMockService.showEmail(
                            u.email,
                            "Resent Account Verification Code",
                            "Your new verification code is: " + u.verificationCode,
                            null
                    );
                }
                promptEmailVerification(u);
                return;
            }

            // Set session
            Session.currentUser = u.username;
            ThemeManager.setTheme(u.themeName);

            // Navigate to Dashboard
            bgPanel.stopAnimation();
            new Dashboard();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}