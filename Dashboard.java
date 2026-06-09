import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class Dashboard extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JLabel avatarLabel;
    
    // Stats labels to refresh
    private JLabel totalLabel, lockedLabel, unlockedLabel;
    private JLabel collabAlertLabel;
    private TimelinePanel timelinePanel;
    
    // Thread for background email delivery checks
    private static Thread emailDeliveryDaemon;
    private static boolean runDaemon = true;
    
    private Timer dashboardCountdownTimer;

    public Dashboard() {
        setTitle("Digital Time Capsule - User Dashboard");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ThemeManager.Theme theme = ThemeManager.getCurrentTheme();

        // Main Layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(theme.bg);
        add(mainPanel);

        // --- SIDEBAR PANEL ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(theme.panelBg);
        sidebar.setPreferredSize(new Dimension(220, 600));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, theme.accent.darker()));

        // Brand logo
        JLabel logo = new JLabel("⏳ TIME CAPSULE");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(theme.accent);
        logo.setBorder(new EmptyBorder(25, 20, 10, 20));
        sidebar.add(logo);

        JLabel userTag = new JLabel("Logged as: " + Session.currentUser);
        userTag.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        userTag.setForeground(theme.accentSec);
        userTag.setBorder(new EmptyBorder(0, 20, 25, 20));
        sidebar.add(userTag);

        // Sidebar Navigation Buttons
        JButton btnOverview = createSidebarBtn("📊 Dashboard");
        JButton btnTimeline = createSidebarBtn("⏳ Cosmic Timeline");
        JButton btnProfile = createSidebarBtn("👤 Profile");
        JButton btnFriends = createSidebarBtn("👥 Friend Circle");
        JButton btnSettings = createSidebarBtn("⚙️ Settings");
        JButton btnAdmin = createSidebarBtn("👑 Admin Control");
        JButton btnLogout = createSidebarBtn("🚪 Sign Out");

        sidebar.add(btnOverview);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnTimeline);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnProfile);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnFriends);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnSettings);
        
        // Hide Admin tab if not admin
        if (Session.currentUser.equalsIgnoreCase("admin")) {
            sidebar.add(Box.createVerticalStrut(8));
            sidebar.add(btnAdmin);
        }
        
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);
        sidebar.add(Box.createVerticalStrut(20));

        mainPanel.add(sidebar, BorderLayout.WEST);

        // --- CONTENT CARDS ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Create Panel Views
        JPanel pnlOverview = createOverviewPanel();
        
        timelinePanel = new TimelinePanel();
        JScrollPane scrollTimeline = new JScrollPane(timelinePanel);
        scrollTimeline.setBorder(null);
        scrollTimeline.setOpaque(false);
        scrollTimeline.getViewport().setOpaque(false);
        scrollTimeline.getVerticalScrollBar().setUnitIncrement(16);

        JPanel pnlProfile = createProfilePanel();
        JPanel pnlFriends = createFriendsPanel();
        JPanel pnlSettings = createSettingsPanel();

        contentPanel.add(pnlOverview, "OVERVIEW");
        contentPanel.add(scrollTimeline, "TIMELINE");
        contentPanel.add(pnlProfile, "PROFILE");
        contentPanel.add(pnlFriends, "FRIENDS");
        contentPanel.add(pnlSettings, "SETTINGS");

        // Action Listeners for Sidebar Tabs
        btnOverview.addActionListener(e -> {
            refreshStats();
            cardLayout.show(contentPanel, "OVERVIEW");
        });
        btnTimeline.addActionListener(e -> {
            timelinePanel.refreshTimeline();
            cardLayout.show(contentPanel, "TIMELINE");
        });
        btnProfile.addActionListener(e -> cardLayout.show(contentPanel, "PROFILE"));
        btnFriends.addActionListener(e -> cardLayout.show(contentPanel, "FRIENDS"));
        btnSettings.addActionListener(e -> cardLayout.show(contentPanel, "SETTINGS"));
        
        btnAdmin.addActionListener(e -> {
            new AdminPanel(this);
        });

        btnLogout.addActionListener(e -> {
            stopDeliveryDaemon();
            dispose();
            new LoginPage();
        });

        // Start Email & Reminder Delivery Daemon Thread
        startDeliveryDaemon();

        // Load initially
        refreshStats();
        cardLayout.show(contentPanel, "OVERVIEW");

        setVisible(true);
    }

    private JButton createSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(ThemeManager.getCurrentTheme().text);
        btn.setBackground(ThemeManager.getCurrentTheme().panelBg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(200, 35));
        
        // Custom Hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setForeground(ThemeManager.getCurrentTheme().accent);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setForeground(ThemeManager.getCurrentTheme().text);
            }
        });
        return btn;
    }

    // --- PANEL: OVERVIEW ---
    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);

        JLabel title = new JLabel("Time Capsule Station");
        ThemeManager.styleLabel(title, true);
        title.setBounds(30, 20, 400, 30);
        panel.add(title);

        // Welcome Box
        JPanel welcomeBox = new JPanel(null) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ThemeManager.Theme t = ThemeManager.getCurrentTheme();
                g2d.setColor(t.panelBg);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.setColor(t.accent.darker());
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                g2d.dispose();
            }
        };
        welcomeBox.setOpaque(false);
        welcomeBox.setBounds(30, 65, 560, 105);

        avatarLabel = new JLabel();
        avatarLabel.setBounds(20, 18, 70, 70);
        updateAvatarPreview();
        welcomeBox.add(avatarLabel);

        JLabel greet = new JLabel("Welcome back, " + Session.currentUser + "!");
        greet.setFont(new Font("Segoe UI", Font.BOLD, 18));
        greet.setForeground(Color.WHITE);
        greet.setBounds(110, 20, 400, 25);
        welcomeBox.add(greet);

        JLabel quote = new JLabel("Preserving memories, media, and whispers for the future.");
        quote.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        quote.setForeground(ThemeManager.getCurrentTheme().text);
        quote.setBounds(110, 50, 400, 20);
        welcomeBox.add(quote);

        panel.add(welcomeBox);

        // Collaborative invitations notification banner
        collabAlertLabel = new JLabel("");
        collabAlertLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        collabAlertLabel.setForeground(ThemeManager.getCurrentTheme().accentSec);
        collabAlertLabel.setBounds(30, 175, 560, 20);
        panel.add(collabAlertLabel);

        // Stats Display Cards
        JPanel stats = new JPanel(new GridLayout(1, 3, 15, 0));
        stats.setOpaque(false);
        stats.setBounds(30, 205, 560, 100);

        JPanel card1 = createStatCard("Total Preserved");
        totalLabel = new JLabel("0", SwingConstants.CENTER);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        totalLabel.setForeground(ThemeManager.getCurrentTheme().accentSec);
        card1.add(totalLabel, BorderLayout.CENTER);

        JPanel card2 = createStatCard("Locked In Time");
        lockedLabel = new JLabel("0", SwingConstants.CENTER);
        lockedLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lockedLabel.setForeground(ThemeManager.getCurrentTheme().accent);
        card2.add(lockedLabel, BorderLayout.CENTER);

        JPanel card3 = createStatCard("Unlocked Archives");
        unlockedLabel = new JLabel("0", SwingConstants.CENTER);
        unlockedLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        unlockedLabel.setForeground(Color.GREEN);
        card3.add(unlockedLabel, BorderLayout.CENTER);

        stats.add(card1);
        stats.add(card2);
        stats.add(card3);
        panel.add(stats);

        // Action Buttons
        JButton btnCreate = new JButton("➕ Create Time Capsule");
        ThemeManager.styleButton(btnCreate);
        btnCreate.setBounds(30, 330, 260, 48);
        btnCreate.addActionListener(e -> {
            dispose();
            new CreateCapsulePage();
        });
        panel.add(btnCreate);

        JButton btnView = new JButton("📂 View Capsules Library");
        ThemeManager.styleSecondaryButton(btnView);
        btnView.setBounds(330, 330, 260, 48);
        btnView.addActionListener(e -> {
            dispose();
            new ViewCapsulePage();
        });
        panel.add(btnView);

        // Live Countdown Card Panel
        JPanel countdownCard = new JPanel(null) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ThemeManager.Theme t = ThemeManager.getCurrentTheme();
                g2d.setColor(t.panelBg);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.setColor(t.accentSec.darker());
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                g2d.dispose();
            }
        };
        countdownCard.setOpaque(false);
        countdownCard.setBounds(30, 400, 560, 95);
        panel.add(countdownCard);

        JLabel cdTitle = new JLabel("⏳ NEAREST UNLOCK TIMER");
        cdTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cdTitle.setForeground(ThemeManager.getCurrentTheme().accent);
        cdTitle.setBounds(20, 10, 300, 20);
        countdownCard.add(cdTitle);

        JLabel cdTimerLabel = new JLabel("Searching locked archives...");
        cdTimerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        cdTimerLabel.setForeground(Color.WHITE);
        cdTimerLabel.setBounds(20, 30, 520, 30);
        countdownCard.add(cdTimerLabel);

        JLabel cdTargetLabel = new JLabel("");
        cdTargetLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        cdTargetLabel.setForeground(ThemeManager.getCurrentTheme().text);
        cdTargetLabel.setBounds(20, 60, 520, 20);
        countdownCard.add(cdTargetLabel);

        dashboardCountdownTimer = new Timer(1000, evt -> {
            updateDashboardCountdown(cdTimerLabel, cdTargetLabel);
        });
        dashboardCountdownTimer.start();
        updateDashboardCountdown(cdTimerLabel, cdTargetLabel);

        return panel;
    }

    private JPanel createStatCard(String title) {
        JPanel card = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(ThemeManager.getCurrentTheme().panelBg);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2d.setColor(ThemeManager.getCurrentTheme().text.darker().darker());
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel lbl = new JLabel(title, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(ThemeManager.getCurrentTheme().text);
        card.add(lbl, BorderLayout.NORTH);
        return card;
    }

    private void updateAvatarPreview() {
        User u = UserManager.getUser(Session.currentUser);
        if (u != null && u.profilePicPath != null && !u.profilePicPath.isEmpty() && new File(u.profilePicPath).exists()) {
            ImageIcon icon = new ImageIcon(u.profilePicPath);
            Image img = icon.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            avatarLabel.setIcon(new ImageIcon(img));
        } else {
            // Draw default letters avatar
            avatarLabel.setIcon(null);
            avatarLabel.setText("👤");
            avatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
            avatarLabel.setForeground(ThemeManager.getCurrentTheme().accent);
            avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    private void refreshStats() {
        CapsuleManager.loadCapsules();
        int total = 0;
        int locked = 0;
        int unlocked = 0;

        ArrayList<Capsule> list = CapsuleManager.getUserCapsules(Session.currentUser);
        // Add shared capsules
        list.addAll(CapsuleManager.getSharedCapsules(Session.currentUser));

        for (Capsule c : list) {
            total++;
            try {
                LocalDate unlockDate = LocalDate.parse(c.unlockDate);
                if (LocalDate.now().isBefore(unlockDate)) {
                    locked++;
                } else {
                    unlocked++;
                }
            } catch (Exception ex) {
                unlocked++;
            }
        }

        if (totalLabel != null) {
            totalLabel.setText(String.valueOf(total));
            lockedLabel.setText(String.valueOf(locked));
            unlockedLabel.setText(String.valueOf(unlocked));
        }

        // Collaborative invitations count
        int collabCount = 0;
        for (Capsule c : CapsuleManager.capsules) {
            if (c.contributingFriends != null && c.contributingFriends.contains(Session.currentUser)) {
                // If it is locked in future, count it
                try {
                    LocalDate unlockDate = LocalDate.parse(c.unlockDate);
                    if (LocalDate.now().isBefore(unlockDate)) {
                        collabCount++;
                    }
                } catch (Exception ex) {}
            }
        }

        if (collabAlertLabel != null) {
            if (collabCount > 0) {
                collabAlertLabel.setText("👥 Collaborative Workspace: You have " + collabCount + " time capsule(s) awaiting your memories!");
            } else {
                collabAlertLabel.setText("");
            }
        }
    }

    // --- PANEL: PROFILE ---
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);

        JLabel title = new JLabel("My Profile");
        ThemeManager.styleLabel(title, true);
        title.setBounds(30, 25, 400, 35);
        panel.add(title);

        User u = UserManager.getUser(Session.currentUser);
        if (u == null) return panel;

        // Details Panel
        JPanel card = new JPanel(null);
        ThemeManager.styleCardPanel(card);
        card.setBounds(30, 80, 560, 420);
        panel.add(card);

        JLabel lblUser = new JLabel("Username: " + u.username);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblUser.setForeground(Color.WHITE);
        lblUser.setBounds(30, 30, 300, 25);
        card.add(lblUser);

        JLabel lblEmail = new JLabel("Email Address: " + u.email);
        ThemeManager.styleLabel(lblEmail, false);
        lblEmail.setBounds(30, 65, 300, 25);
        card.add(lblEmail);

        JLabel lblDate = new JLabel("Joined On: " + u.joinedDate.toString());
        ThemeManager.styleLabel(lblDate, false);
        lblDate.setBounds(30, 100, 300, 25);
        card.add(lblDate);

        // Avatar Image Box
        JLabel avatarView = new JLabel();
        avatarView.setBounds(380, 30, 140, 140);
        avatarView.setBorder(BorderFactory.createLineBorder(ThemeManager.getCurrentTheme().accentSec, 2));
        card.add(avatarView);

        // Refresh function
        Runnable updateAvatarView = () -> {
            if (u.profilePicPath != null && !u.profilePicPath.isEmpty() && new File(u.profilePicPath).exists()) {
                ImageIcon icon = new ImageIcon(u.profilePicPath);
                Image img = icon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
                avatarView.setIcon(new ImageIcon(img));
                avatarView.setText("");
            } else {
                avatarView.setIcon(null);
                avatarView.setText("No Avatar");
                avatarView.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                avatarView.setForeground(ThemeManager.getCurrentTheme().text);
                avatarView.setHorizontalAlignment(SwingConstants.CENTER);
            }
        };
        updateAvatarView.run();

        JButton btnChangeAvatar = new JButton("Upload Picture");
        ThemeManager.styleSecondaryButton(btnChangeAvatar);
        btnChangeAvatar.setBounds(380, 180, 140, 30);
        btnChangeAvatar.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                u.profilePicPath = f.getAbsolutePath();
                UserManager.saveUsers();
                updateAvatarView.run();
                updateAvatarPreview();
                JOptionPane.showMessageDialog(this, "Avatar updated successfully!");
            }
        });
        card.add(btnChangeAvatar);

        // Edit Profile section
        JLabel changeEmailTitle = new JLabel("Change Profile Settings");
        changeEmailTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        changeEmailTitle.setForeground(ThemeManager.getCurrentTheme().accent);
        changeEmailTitle.setBounds(30, 180, 300, 25);
        card.add(changeEmailTitle);

        JLabel newEmailLbl = new JLabel("Edit Email Address:");
        ThemeManager.styleLabel(newEmailLbl, false);
        newEmailLbl.setBounds(30, 215, 300, 20);
        card.add(newEmailLbl);

        JTextField emailField = new JTextField(u.email);
        ThemeManager.styleTextField(emailField);
        emailField.setBounds(30, 240, 300, 30);
        card.add(emailField);

        JButton saveProfile = new JButton("Update Profile Info");
        ThemeManager.styleButton(saveProfile);
        saveProfile.setBounds(30, 290, 300, 35);
        saveProfile.addActionListener(e -> {
            String newEmail = emailField.getText().trim();
            if (newEmail.isEmpty() || !newEmail.contains("@")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            u.email = newEmail;
            UserManager.saveUsers();
            lblEmail.setText("Email Address: " + u.email);
            JOptionPane.showMessageDialog(this, "Profile info updated!");
        });
        card.add(saveProfile);

        return panel;
    }

    // --- PANEL: FRIENDS & COLLABORATIONS ---
    private JPanel createFriendsPanel() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);

        JLabel title = new JLabel("Friend Circle & Collaborations");
        ThemeManager.styleLabel(title, true);
        title.setBounds(30, 20, 500, 30);
        panel.add(title);

        // Left Column: Add Friends, Requests, and Friend List (45% Width)
        JPanel leftCard = new JPanel(null);
        ThemeManager.styleCardPanel(leftCard);
        leftCard.setBounds(30, 65, 270, 480);
        panel.add(leftCard);

        JLabel addTitle = new JLabel("Add Friend");
        addTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addTitle.setForeground(ThemeManager.getCurrentTheme().accent);
        addTitle.setBounds(15, 10, 240, 20);
        leftCard.add(addTitle);

        JTextField friendName = new JTextField();
        ThemeManager.styleTextField(friendName);
        friendName.setBounds(15, 35, 240, 28);
        leftCard.add(friendName);

        JButton btnSendRequest = new JButton("Send Request");
        ThemeManager.styleButton(btnSendRequest);
        btnSendRequest.setBounds(15, 70, 240, 30);
        leftCard.add(btnSendRequest);

        JLabel reqTitle = new JLabel("Pending Requests");
        reqTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        reqTitle.setForeground(ThemeManager.getCurrentTheme().accent);
        reqTitle.setBounds(15, 110, 240, 20);
        leftCard.add(reqTitle);

        DefaultListModel<String> requestListModel = new DefaultListModel<>();
        JList<String> requestList = new JList<>(requestListModel);
        requestList.setBackground(ThemeManager.getCurrentTheme().panelBg);
        requestList.setForeground(ThemeManager.getCurrentTheme().text);
        requestList.setSelectionBackground(ThemeManager.getCurrentTheme().accent);
        requestList.setBorder(BorderFactory.createLineBorder(ThemeManager.getCurrentTheme().text.darker(), 1));
        
        JScrollPane scrollReq = new JScrollPane(requestList);
        scrollReq.setBounds(15, 135, 240, 90);
        leftCard.add(scrollReq);

        JButton btnAccept = new JButton("Accept");
        ThemeManager.styleButton(btnAccept);
        btnAccept.setBounds(15, 232, 110, 28);
        leftCard.add(btnAccept);

        JButton btnDecline = new JButton("Decline");
        ThemeManager.styleSecondaryButton(btnDecline);
        btnDecline.setBounds(145, 232, 110, 28);
        leftCard.add(btnDecline);

        JLabel friendsTitle = new JLabel("My Friends");
        friendsTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        friendsTitle.setForeground(ThemeManager.getCurrentTheme().accentSec);
        friendsTitle.setBounds(15, 275, 240, 20);
        leftCard.add(friendsTitle);

        DefaultListModel<String> friendsListModel = new DefaultListModel<>();
        JList<String> friendsList = new JList<>(friendsListModel);
        friendsList.setBackground(ThemeManager.getCurrentTheme().panelBg);
        friendsList.setForeground(ThemeManager.getCurrentTheme().text);
        friendsList.setSelectionBackground(ThemeManager.getCurrentTheme().accentSec);
        friendsList.setBorder(BorderFactory.createLineBorder(ThemeManager.getCurrentTheme().text.darker(), 1));

        JScrollPane scrollFriends = new JScrollPane(friendsList);
        scrollFriends.setBounds(15, 300, 240, 160);
        leftCard.add(scrollFriends);

        // Right Column: Collaborative Capsules Workspace (50% Width)
        JPanel rightCard = new JPanel(null);
        ThemeManager.styleCardPanel(rightCard);
        rightCard.setBounds(320, 65, 270, 480);
        panel.add(rightCard);

        JLabel collabTitle = new JLabel("👥 Collaborations Workspace");
        collabTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        collabTitle.setForeground(ThemeManager.getCurrentTheme().accentSec);
        collabTitle.setBounds(15, 10, 240, 20);
        rightCard.add(collabTitle);

        JLabel collabDesc = new JLabel("<html>Friends invited you to contribute letters/memories before their capsules seal:</html>");
        collabDesc.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        collabDesc.setForeground(ThemeManager.getCurrentTheme().text.darker());
        collabDesc.setBounds(15, 35, 240, 35);
        rightCard.add(collabDesc);

        DefaultListModel<String> collabListModel = new DefaultListModel<>();
        JList<String> collabList = new JList<>(collabListModel);
        collabList.setBackground(ThemeManager.getCurrentTheme().panelBg);
        collabList.setForeground(ThemeManager.getCurrentTheme().text);
        collabList.setSelectionBackground(ThemeManager.getCurrentTheme().accent);
        collabList.setBorder(BorderFactory.createLineBorder(ThemeManager.getCurrentTheme().text.darker(), 1));

        JScrollPane scrollCollabs = new JScrollPane(collabList);
        scrollCollabs.setBounds(15, 80, 240, 335);
        rightCard.add(scrollCollabs);

        JButton btnContribute = new JButton("📝 Contribute Memory");
        ThemeManager.styleButton(btnContribute);
        btnContribute.setBounds(15, 430, 240, 35);
        rightCard.add(btnContribute);

        // Shared array storage mapping collab list index to Capsule objects
        ArrayList<Capsule> activeCollabCapsules = new ArrayList<>();

        // Refresh lists
        Runnable refreshFriendsUI = () -> {
            requestListModel.clear();
            friendsListModel.clear();
            collabListModel.clear();
            activeCollabCapsules.clear();

            User current = UserManager.getUser(Session.currentUser);
            if (current != null) {
                if (current.receivedRequests != null) {
                    for (String r : current.receivedRequests) {
                        requestListModel.addElement(r);
                    }
                }
                if (current.friends != null) {
                    for (String f : current.friends) {
                        friendsListModel.addElement(f);
                    }
                }
            }

            // Load collaborative invites
            CapsuleManager.loadCapsules();
            for (Capsule c : CapsuleManager.capsules) {
                if (c.contributingFriends != null && c.contributingFriends.contains(Session.currentUser)) {
                    // Check if it is locked in the future
                    try {
                        LocalDate unlockDate = LocalDate.parse(c.unlockDate);
                        if (LocalDate.now().isBefore(unlockDate)) {
                            collabListModel.addElement(c.title + " (by " + c.username + ")");
                            activeCollabCapsules.add(c);
                        }
                    } catch (Exception ex) {}
                }
            }
        };
        refreshFriendsUI.run();

        // Button Actions
        btnSendRequest.addActionListener(e -> {
            String target = friendName.getText().trim();
            User self = UserManager.getUser(Session.currentUser);
            User other = UserManager.getUser(target);

            if (target.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a username.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (target.equalsIgnoreCase(Session.currentUser)) {
                JOptionPane.showMessageDialog(this, "You cannot friend request yourself.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (other == null) {
                JOptionPane.showMessageDialog(this, "User not found.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (self.friends.contains(target)) {
                JOptionPane.showMessageDialog(this, "You are already friends.", "Notice", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (self.sentRequests.contains(target)) {
                JOptionPane.showMessageDialog(this, "Request already sent.", "Notice", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            self.sentRequests.add(target);
            other.receivedRequests.add(Session.currentUser);
            UserManager.saveUsers();
            
            friendName.setText("");
            JOptionPane.showMessageDialog(this, "Friend request sent to " + target + "!");
        });

        btnAccept.addActionListener(e -> {
            String selected = requestList.getSelectedValue();
            if (selected == null) return;

            User self = UserManager.getUser(Session.currentUser);
            User other = UserManager.getUser(selected);

            if (self != null && other != null) {
                self.receivedRequests.remove(selected);
                other.sentRequests.remove(Session.currentUser);

                if (self.friends == null) self.friends = new ArrayList<>();
                if (other.friends == null) other.friends = new ArrayList<>();

                self.friends.add(selected);
                other.friends.add(Session.currentUser);
                UserManager.saveUsers();

                refreshFriendsUI.run();
                JOptionPane.showMessageDialog(this, "Accepted friend request from " + selected + ".");
            }
        });

        btnDecline.addActionListener(e -> {
            String selected = requestList.getSelectedValue();
            if (selected == null) return;

            User self = UserManager.getUser(Session.currentUser);
            User other = UserManager.getUser(selected);

            if (self != null && other != null) {
                self.receivedRequests.remove(selected);
                other.sentRequests.remove(Session.currentUser);
                UserManager.saveUsers();

                refreshFriendsUI.run();
                JOptionPane.showMessageDialog(this, "Declined friend request from " + selected + ".");
            }
        });

        btnContribute.addActionListener(e -> {
            int sel = collabList.getSelectedIndex();
            if (sel < 0) {
                JOptionPane.showMessageDialog(this, "Select a collaborative invite from the list.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Capsule selectedCapsule = activeCollabCapsules.get(sel);

            // Open contribution editor
            String text = JOptionPane.showInputDialog(this, 
                    "Write your letter/message to be sealed in '" + selectedCapsule.title + "':\n(Will be revealed when the capsule unlocks)", 
                    "Contribute Note", 
                    JOptionPane.QUESTION_MESSAGE);

            if (text != null && !text.trim().isEmpty()) {
                // Play lock audio on contribute
                SynthAudioEngine.playLockSound();

                if (selectedCapsule.coMessages == null) selectedCapsule.coMessages = new ArrayList<>();
                selectedCapsule.coMessages.add(Session.currentUser + ": " + text.trim());
                CapsuleManager.saveCapsules();

                JOptionPane.showMessageDialog(this, "Your memory note has been added and sealed!");
                refreshFriendsUI.run();
            }
        });

        return panel;
    }

    // --- PANEL: SETTINGS ---
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);

        JLabel title = new JLabel("Settings & Configuration");
        ThemeManager.styleLabel(title, true);
        title.setBounds(30, 25, 400, 35);
        panel.add(title);

        JPanel card = new JPanel(null);
        ThemeManager.styleCardPanel(card);
        card.setBounds(30, 80, 560, 450);
        panel.add(card);

        // --- Theme Selection ---
        JLabel themeTitle = new JLabel("Appearance Themes");
        themeTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        themeTitle.setForeground(ThemeManager.getCurrentTheme().accent);
        themeTitle.setBounds(30, 20, 300, 25);
        card.add(themeTitle);

        JComboBox<String> themeBox = new JComboBox<>(ThemeManager.getThemeNames());
        themeBox.setSelectedItem(ThemeManager.getCurrentTheme().name);
        themeBox.setBounds(30, 50, 300, 32);
        card.add(themeBox);

        themeBox.addActionListener(e -> {
            String selectedTheme = (String) themeBox.getSelectedItem();
            ThemeManager.setTheme(selectedTheme);
            User u = UserManager.getUser(Session.currentUser);
            if (u != null) {
                u.themeName = selectedTheme;
                UserManager.saveUsers();
            }
            // Prompt reboot visual styles
            SwingUtilities.updateComponentTreeUI(this);
            JOptionPane.showMessageDialog(this, "Theme set to: " + selectedTheme + "! (Re-navigating to overview resets layouts)");
        });

        // --- Change Password ---
        JLabel passTitle = new JLabel("Update Account Password");
        passTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        passTitle.setForeground(ThemeManager.getCurrentTheme().accent);
        passTitle.setBounds(30, 105, 300, 25);
        card.add(passTitle);

        JLabel oldPassLbl = new JLabel("Current Password:");
        ThemeManager.styleLabel(oldPassLbl, false);
        oldPassLbl.setBounds(30, 135, 300, 20);
        card.add(oldPassLbl);

        JPasswordField oldPass = new JPasswordField();
        ThemeManager.styleTextField(oldPass);
        oldPass.setBounds(30, 160, 300, 30);
        card.add(oldPass);

        JLabel newPassLbl = new JLabel("New Password:");
        ThemeManager.styleLabel(newPassLbl, false);
        newPassLbl.setBounds(30, 195, 300, 20);
        card.add(newPassLbl);

        JPasswordField newPass = new JPasswordField();
        ThemeManager.styleTextField(newPass);
        newPass.setBounds(30, 220, 300, 30);
        card.add(newPass);

        JButton changePassBtn = new JButton("Change Password");
        ThemeManager.styleButton(changePassBtn);
        changePassBtn.setBounds(30, 265, 300, 35);
        card.add(changePassBtn);

        changePassBtn.addActionListener(e -> {
            String oldP = new String(oldPass.getPassword());
            String newP = new String(newPass.getPassword());

            User u = UserManager.getUser(Session.currentUser);
            if (u != null) {
                if (!u.password.equals(oldP)) {
                    JOptionPane.showMessageDialog(this, "Incorrect old password!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (newP.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "New password cannot be empty!", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                u.password = newP;
                UserManager.saveUsers();
                oldPass.setText("");
                newPass.setText("");
                JOptionPane.showMessageDialog(this, "Password updated successfully!");
            }
        });

        // --- Account Deletion ---
        JLabel dangerousZone = new JLabel("Account Management");
        dangerousZone.setFont(new Font("Segoe UI", Font.BOLD, 15));
        dangerousZone.setForeground(Color.RED);
        dangerousZone.setBounds(30, 320, 300, 25);
        card.add(dangerousZone);

        JButton deleteAccountBtn = new JButton("Permanent Account Deletion");
        deleteAccountBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        deleteAccountBtn.setBackground(new Color(192, 57, 43));
        deleteAccountBtn.setForeground(Color.WHITE);
        deleteAccountBtn.setFocusPainted(false);
        deleteAccountBtn.setBounds(30, 355, 300, 38);
        card.add(deleteAccountBtn);

        deleteAccountBtn.addActionListener(e -> {
            int firstCheck = JOptionPane.showConfirmDialog(this, 
                    "Are you absolutely sure you want to permanently delete your account?", 
                    "Confirm Deletion", 
                    JOptionPane.YES_NO_OPTION, 
                    JOptionPane.WARNING_MESSAGE);
            if (firstCheck == JOptionPane.YES_OPTION) {
                int secondCheck = JOptionPane.showConfirmDialog(this, 
                        "This will delete all your created capsules and cannot be undone. Proceed?", 
                        "Final Deletion Confirmation", 
                        JOptionPane.YES_NO_OPTION, 
                        JOptionPane.ERROR_MESSAGE);
                if (secondCheck == JOptionPane.YES_OPTION) {
                    // Delete User Capsules
                    CapsuleManager.loadCapsules();
                    ArrayList<Capsule> uCapsules = CapsuleManager.getUserCapsules(Session.currentUser);
                    for (Capsule c : uCapsules) {
                        CapsuleManager.deleteCapsule(c);
                    }
                    // Delete User Record
                    UserManager.deleteUser(Session.currentUser);
                    stopDeliveryDaemon();
                    dispose();
                    new LoginPage();
                }
            }
        });

        return panel;
    }

    // --- DAEMON THREAD MANAGEMENT ---
    private void startDeliveryDaemon() {
        if (emailDeliveryDaemon != null && emailDeliveryDaemon.isAlive()) return;
        
        runDaemon = true;
        emailDeliveryDaemon = new Thread(() -> {
            System.out.println("Email Delivery Background Thread Started.");
            while (runDaemon) {
                try {
                    Thread.sleep(10000); // Check every 10 seconds
                    checkCapsulesForDelivery();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("Email Delivery Background Thread Stopped.");
        });
        emailDeliveryDaemon.setDaemon(true);
        emailDeliveryDaemon.start();
    }

    private void stopDeliveryDaemon() {
        runDaemon = false;
        if (emailDeliveryDaemon != null) {
            emailDeliveryDaemon.interrupt();
            emailDeliveryDaemon = null;
        }
    }

    private void checkCapsulesForDelivery() {
        CapsuleManager.loadCapsules();
        LocalDate today = LocalDate.now();
        boolean changed = false;

        for (Capsule c : CapsuleManager.capsules) {
            try {
                LocalDate unlockDate = LocalDate.parse(c.unlockDate);
                
                // Automatic unlocked delivery
                if (!unlockDate.isAfter(today)) {
                    if (!c.isDelivered && c.email != null && !c.email.trim().isEmpty()) {
                        c.isDelivered = true;
                        changed = true;
                        
                        // Send mock delivery email
                        ArrayList<String> attach = new ArrayList<>();
                        if (c.imagePaths != null) attach.addAll(c.imagePaths);
                        if (c.videoPath != null && !c.videoPath.isEmpty()) attach.add(c.videoPath);
                        if (c.voicePath != null && !c.voicePath.isEmpty()) attach.add(c.voicePath);
                        if (c.attachmentPaths != null) attach.addAll(c.attachmentPaths);

                        EmailMockService.showEmail(
                                c.email,
                                "🔓 Time Capsule Opened: " + c.title,
                                "Hello,\n\n" +
                                        "You have received a Digital Time Capsule message that unlocked today (" + c.unlockDate + ")!\n" +
                                        "This capsule was locked by user '" + c.username + "'.\n\n" +
                                        "--- CAPSULE MESSAGE ---\n" +
                                        c.getDecryptedMessage() + "\n\n" +
                                        "Preserved attachments are attached to this electronic package.\n\n" +
                                        "Warm regards,\n" +
                                        "Digital Time Capsule Service",
                                attach
                        );
                    }
                } 
                // Reminder: unlocks tomorrow
                else if (unlockDate.equals(today.plusDays(1))) {
                    User creator = UserManager.getUser(c.username);
                    if (creator != null) {
                        System.out.println("[REPLY] Send unlock reminder to: " + creator.email + " for " + c.title);
                    }
                }
            } catch (DateTimeParseException ex) {
                // If invalid date, default unlock
            }
        }

        if (changed) {
            CapsuleManager.saveCapsules();
            // Refresh stats
            SwingUtilities.invokeLater(this::refreshStats);
        }
    }

    private void updateDashboardCountdown(JLabel timerLabel, JLabel targetLabel) {
        CapsuleManager.loadCapsules();
        ArrayList<Capsule> list = CapsuleManager.getUserCapsules(Session.currentUser);
        list.addAll(CapsuleManager.getSharedCapsules(Session.currentUser));

        LocalDateTime now = LocalDateTime.now();
        Capsule nearest = null;
        LocalDateTime nearestTarget = null;

        for (Capsule c : list) {
            try {
                LocalDateTime target = LocalDate.parse(c.unlockDate).atStartOfDay();
                if (now.isBefore(target)) {
                    if (nearestTarget == null || target.isBefore(nearestTarget)) {
                        nearestTarget = target;
                        nearest = c;
                    }
                }
            } catch (Exception e) {}
        }

        if (nearest != null && nearestTarget != null) {
            Duration d = Duration.between(now, nearestTarget);
            long days = d.toDays();
            long hours = d.toHours() % 24;
            long minutes = d.toMinutes() % 60;
            long seconds = d.getSeconds() % 60;

            timerLabel.setText(String.format("%d days, %02d:%02d:%02d", days, hours, minutes, seconds));
            timerLabel.setForeground(ThemeManager.getCurrentTheme().accentSec);
            targetLabel.setText("Capsule: \"" + nearest.title + "\" | Category: " + nearest.category + " | Unlocks: " + nearest.unlockDate);
        } else {
            timerLabel.setText("No Locked Memories in Queue");
            timerLabel.setForeground(ThemeManager.getCurrentTheme().text.darker());
            targetLabel.setText("Create a new time capsule to set a future unlock target!");
        }
    }

    @Override
    public void dispose() {
        if (dashboardCountdownTimer != null) {
            dashboardCountdownTimer.stop();
        }
        stopDeliveryDaemon();
        super.dispose();
    }
}