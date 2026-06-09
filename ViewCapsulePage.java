import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class ViewCapsulePage extends JFrame {

    private JPanel mainPanel;
    private JTextField searchField;
    private JCheckBox bookmarkFilter;
    private JCheckBox sharedFilter;
    private Timer timer;
    private ArrayList<CapsuleCard> activeCards = new ArrayList<>();
    private AudioRecorder audioPlayer = new AudioRecorder();

    public ViewCapsulePage() {
        setTitle("Digital Time Capsule - Archives Library");
        setSize(800, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        ThemeManager.Theme theme = ThemeManager.getCurrentTheme();
        setLayout(new BorderLayout());
        getContentPane().setBackground(theme.bg);

        // --- TOP NAVIGATION PANEL ---
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(theme.panelBg);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, theme.accent.darker()),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 5, 0, 5);

        // Back button
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        AnimatedBackButton back = new AnimatedBackButton();
        back.addActionListener(e -> {
            audioPlayer.stopPlayback();
            if (timer != null) timer.stop();
            dispose();
            new Dashboard();
        });
        topPanel.add(back, gbc);

        // Search bar
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        searchField = new JTextField();
        ThemeManager.styleTextField(searchField);
        // Add hint/placeholder text
        searchField.setBorder(BorderFactory.createCompoundBorder(
                searchField.getBorder(),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        topPanel.add(searchField, gbc);

        // Search trigger
        gbc.gridx = 2;
        gbc.weightx = 0.0;
        JButton btnSearch = new JButton("🔍 Search");
        ThemeManager.styleButton(btnSearch);
        topPanel.add(btnSearch, gbc);

        // Filter checkboxes row below
        gbc.gridy = 1;
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 5, 0, 5);
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        filterRow.setOpaque(false);

        bookmarkFilter = new JCheckBox("⭐ Bookmarks Only");
        bookmarkFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        bookmarkFilter.setForeground(theme.text);
        bookmarkFilter.setBackground(theme.panelBg);
        bookmarkFilter.setFocusPainted(false);
        filterRow.add(bookmarkFilter);

        sharedFilter = new JCheckBox("👥 Shared With Me");
        sharedFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sharedFilter.setForeground(theme.text);
        sharedFilter.setBackground(theme.panelBg);
        sharedFilter.setFocusPainted(false);
        filterRow.add(sharedFilter);

        topPanel.add(filterRow, gbc);

        add(topPanel, BorderLayout.NORTH);

        // --- CENTRAL ARCHIVES SCROLL ---
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setOpaque(false);
        mainPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Load Action Listeners
        btnSearch.addActionListener(e -> reloadCapsuleList());
        bookmarkFilter.addActionListener(e -> reloadCapsuleList());
        sharedFilter.addActionListener(e -> reloadCapsuleList());
        
        // Dynamic search as typing
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { reloadCapsuleList(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { reloadCapsuleList(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { reloadCapsuleList(); }
        });

        // Initialize display
        reloadCapsuleList();

        // 1-second countdown ticking timer
        timer = new Timer(1000, e -> {
            for (CapsuleCard card : activeCards) {
                card.tick();
            }
        });
        timer.start();

        setVisible(true);
    }

    private void reloadCapsuleList() {
        mainPanel.removeAll();
        activeCards.clear();

        CapsuleManager.loadCapsules();
        String query = searchField.getText().toLowerCase().trim();
        boolean filterBookmarks = bookmarkFilter.isSelected();
        boolean filterShared = sharedFilter.isSelected();

        ArrayList<Capsule> list;
        if (filterShared) {
            list = CapsuleManager.getSharedCapsules(Session.currentUser);
        } else {
            list = CapsuleManager.getUserCapsules(Session.currentUser);
        }

        for (Capsule c : list) {
            // Text query filter
            if (!query.isEmpty()) {
                String decryptedMsg = c.getDecryptedMessage();
                boolean matchesTitle = c.title.toLowerCase().contains(query);
                boolean matchesCategory = c.category.toLowerCase().contains(query);
                boolean matchesMsg = decryptedMsg != null && decryptedMsg.toLowerCase().contains(query);
                
                if (!matchesTitle && !matchesCategory && !matchesMsg) {
                    continue;
                }
            }

            // Bookmark filter
            if (filterBookmarks && !c.isBookmarked) {
                continue;
            }

            CapsuleCard card = new CapsuleCard(c);
            activeCards.add(card);
            mainPanel.add(card);
            mainPanel.add(Box.createVerticalStrut(15));
        }

        if (activeCards.isEmpty()) {
            JLabel noCapsule = new JLabel("No capsules found matching criteria.", SwingConstants.CENTER);
            noCapsule.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noCapsule.setForeground(ThemeManager.getCurrentTheme().text.darker());
            noCapsule.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainPanel.add(Box.createVerticalStrut(50));
            mainPanel.add(noCapsule);
        }

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    // --- INNER CLASS: CAPSULE CARD UI ---
    private class CapsuleCard extends JPanel {
        private Capsule capsule;
        private JLabel countdownLabel;
        private JPanel contentPane;
        
        // Decrypted State
        private boolean isDecryptedRevealed = false;
        private int currentImageIndex = 0;
        
        CapsuleCard(Capsule c) {
            this.capsule = c;
            setLayout(new BorderLayout());
            ThemeManager.styleCardPanel(this);
            setBorder(BorderFactory.createCompoundBorder(
                    getBorder(),
                    new EmptyBorder(15, 18, 15, 18)
            ));
            setMaximumSize(new Dimension(720, 420));
            setAlignmentX(Component.CENTER_ALIGNMENT);

            // Card Header (Title & Bookmark star)
            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);

            JLabel titleLbl = new JLabel(c.title.toUpperCase() + " [" + c.category + "]");
            titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            titleLbl.setForeground(ThemeManager.getCurrentTheme().accent);
            header.add(titleLbl, BorderLayout.WEST);

            // Bookmark Toggle button
            JButton btnBookmark = new JButton(c.isBookmarked ? "⭐ Bookmarked" : "☆ Bookmark");
            btnBookmark.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnBookmark.setForeground(ThemeManager.getCurrentTheme().accentSec);
            btnBookmark.setContentAreaFilled(false);
            btnBookmark.setBorderPainted(false);
            btnBookmark.setFocusPainted(false);
            btnBookmark.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnBookmark.addActionListener(e -> {
                c.isBookmarked = !c.isBookmarked;
                CapsuleManager.saveCapsules();
                btnBookmark.setText(c.isBookmarked ? "⭐ Bookmarked" : "☆ Bookmark");
            });
            header.add(btnBookmark, BorderLayout.EAST);

            add(header, BorderLayout.NORTH);

            // Card Body Center
            contentPane = new JPanel();
            contentPane.setLayout(new BoxLayout(contentPane, BoxLayout.Y_AXIS));
            contentPane.setOpaque(false);
            contentPane.setBorder(new EmptyBorder(10, 0, 10, 0));
            add(contentPane, BorderLayout.CENTER);

            countdownLabel = new JLabel("🔒 Initializing...");
            countdownLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            countdownLabel.setForeground(ThemeManager.getCurrentTheme().text);
            contentPane.add(countdownLabel);

            tick(); // Initialize countdown immediately
        }

        void tick() {
            LocalDate today = LocalDate.now();
            try {
                LocalDateTime target = LocalDate.parse(capsule.unlockDate).atStartOfDay();
                LocalDateTime now = LocalDateTime.now();

                if (now.isBefore(target)) {
                    // Locked: Calculate countdown
                    Duration d = Duration.between(now, target);
                    long days = d.toDays();
                    long hours = d.toHours() % 24;
                    long minutes = d.toMinutes() % 60;
                    long seconds = d.getSeconds() % 60;

                    countdownLabel.setText(String.format("🔒 Time Locked • Remaining: %d days, %02d:%02d:%02d", days, hours, minutes, seconds));
                    countdownLabel.setForeground(ThemeManager.getCurrentTheme().accent);
                    
                    // Show locked options (only edit/delete)
                    if (contentPane.getComponentCount() == 1) {
                        showLockedActions();
                    }
                } else {
                    // Unlocked
                    countdownLabel.setText("🔓 Unlocked Archive");
                    countdownLabel.setForeground(Color.GREEN);

                    if (!isDecryptedRevealed) {
                        // Show "Reveal Decrypt" Button
                        showDecryptionAction();
                    }
                }
            } catch (Exception ex) {
                countdownLabel.setText("🔓 Unlocked (Format Error)");
                if (!isDecryptedRevealed) showDecryptionAction();
            }
        }

        private void showLockedActions() {
            // Edit / Delete Buttons Row
            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            btnRow.setOpaque(false);

            JButton btnEdit = new JButton("✏️ Edit Capsule Settings");
            ThemeManager.styleSecondaryButton(btnEdit);
            btnEdit.addActionListener(e -> openEditDialog());
            btnRow.add(btnEdit);

            JButton btnDelete = new JButton("🗑️ Delete");
            btnDelete.setBackground(new Color(192, 57, 43));
            btnDelete.setForeground(Color.WHITE);
            btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnDelete.setFocusPainted(false);
            btnDelete.addActionListener(e -> {
                int chk = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this capsule?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (chk == JOptionPane.YES_OPTION) {
                    CapsuleManager.deleteCapsule(capsule);
                    reloadCapsuleList();
                }
            });
            btnRow.add(btnDelete);

            contentPane.add(btnRow);
        }

        private void showDecryptionAction() {
            // Clear prior buttons
            while (contentPane.getComponentCount() > 1) {
                contentPane.remove(1);
            }

            JButton btnDecrypt = new JButton("🔓 Decrypt & Open Memory Archive");
            ThemeManager.styleButton(btnDecrypt);
            btnDecrypt.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnDecrypt.setMargin(new Insets(10, 15, 10, 15));
            btnDecrypt.addActionListener(e -> {
                if (capsule.hasPuzzleLock) {
                    MemoryMatrixPuzzle puzzle = new MemoryMatrixPuzzle(ViewCapsulePage.this);
                    puzzle.setVisible(true);
                    if (!puzzle.isSolved()) {
                        JOptionPane.showMessageDialog(ViewCapsulePage.this, 
                                "Key bypass failed. Decryption aborted.", 
                                "Decryption Aborted", 
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                // Trigger animation Dialog
                CapsuleOpeningDialog cod = new CapsuleOpeningDialog(ViewCapsulePage.this, capsule.title);
                cod.setVisible(true); // blocks until complete
                
                isDecryptedRevealed = true;
                revealDecryptedContent();
            });

            contentPane.add(Box.createVerticalStrut(15));
            contentPane.add(btnDecrypt);
            contentPane.revalidate();
            contentPane.repaint();
        }

        private void revealDecryptedContent() {
            // Clear content panel
            contentPane.removeAll();
            
            // Decrypted status label
            JLabel unlockedTag = new JLabel("🔓 Unlocked & Decrypted");
            unlockedTag.setFont(new Font("Segoe UI", Font.BOLD, 13));
            unlockedTag.setForeground(Color.GREEN);
            contentPane.add(unlockedTag);
            contentPane.add(Box.createVerticalStrut(8));

            // Message Area
            JTextArea area = new JTextArea(capsule.getDecryptedMessage());
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            ThemeManager.styleTextArea(area);
            
            JScrollPane scrollText = new JScrollPane(area);
            scrollText.setMaximumSize(new Dimension(680, 80));
            scrollText.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPane.add(scrollText);
            contentPane.add(Box.createVerticalStrut(10));

            // --- 1. FUTURE-SELF GOALS CHECKLIST PANEL ---
            if (capsule.goals != null && !capsule.goals.isEmpty()) {
                JPanel goalsCard = new JPanel();
                goalsCard.setLayout(new BoxLayout(goalsCard, BoxLayout.Y_AXIS));
                goalsCard.setBackground(ThemeManager.getCurrentTheme().panelBg);
                goalsCard.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeManager.getCurrentTheme().accent.darker(), 1),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
                goalsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
                goalsCard.setMaximumSize(new Dimension(680, 110));

                JLabel goalsTitle = new JLabel("🎯 FUTURE-SELF GOALS CHECKLIST:");
                goalsTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
                goalsTitle.setForeground(ThemeManager.getCurrentTheme().accent);
                goalsCard.add(goalsTitle);
                goalsCard.add(Box.createVerticalStrut(5));

                JPanel checklists = new JPanel(new GridLayout(0, 2, 10, 2));
                checklists.setOpaque(false);
                goalsCard.add(checklists);

                JProgressBar goalProgress = new JProgressBar(0, 100);
                goalProgress.setStringPainted(true);
                goalProgress.setForeground(ThemeManager.getCurrentTheme().accentSec);
                goalProgress.setBackground(ThemeManager.getCurrentTheme().bg);
                goalProgress.setMaximumSize(new Dimension(680, 20));

                Runnable updateGoalUI = () -> {
                    int met = 0;
                    for (boolean b : capsule.goalCompletions) {
                        if (b) met++;
                    }
                    int pct = (int) (((double) met / capsule.goals.size()) * 100);
                    goalProgress.setValue(pct);
                    goalProgress.setString("Accomplishment Rating: " + pct + "% (" + met + "/" + capsule.goals.size() + " Goals Met)");
                };

                for (int i = 0; i < capsule.goals.size(); i++) {
                    final int idx = i;
                    JCheckBox gCb = new JCheckBox(capsule.goals.get(i));
                    gCb.setSelected(capsule.goalCompletions.get(i));
                    gCb.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                    gCb.setForeground(ThemeManager.getCurrentTheme().text);
                    gCb.setOpaque(false);
                    gCb.setFocusPainted(false);
                    gCb.addActionListener(evt -> {
                        capsule.goalCompletions.set(idx, gCb.isSelected());
                        CapsuleManager.saveCapsules();
                        updateGoalUI.run();
                    });
                    checklists.add(gCb);
                }

                updateGoalUI.run();
                goalsCard.add(Box.createVerticalStrut(8));
                goalsCard.add(goalProgress);
                contentPane.add(goalsCard);
                contentPane.add(Box.createVerticalStrut(10));
            }

            // Grid for Multimedia
            JPanel mediaRow = new JPanel(new GridLayout(1, 2, 15, 0));
            mediaRow.setOpaque(false);
            mediaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            mediaRow.setMaximumSize(new Dimension(680, 140));

            // Carousel Image Panel
            JPanel imgCarousel = new JPanel(new BorderLayout());
            imgCarousel.setBackground(ThemeManager.getCurrentTheme().panelBg);
            imgCarousel.setBorder(BorderFactory.createLineBorder(ThemeManager.getCurrentTheme().text.darker(), 1));

            JLabel imgLabel = new JLabel("No Images Attached", SwingConstants.CENTER);
            imgLabel.setForeground(ThemeManager.getCurrentTheme().text.darker());
            imgCarousel.add(imgLabel, BorderLayout.CENTER);

            if (capsule.imagePaths != null && !capsule.imagePaths.isEmpty()) {
                Runnable updateImage = () -> {
                    String path = capsule.imagePaths.get(currentImageIndex);
                    File f = new File(path);
                    if (f.exists()) {
                        ImageIcon icon = new ImageIcon(path);
                        // Scale image
                        Image img = icon.getImage().getScaledInstance(200, 100, Image.SCALE_SMOOTH);
                        imgLabel.setIcon(new ImageIcon(img));
                        imgLabel.setText("");
                    } else {
                        imgLabel.setIcon(null);
                        imgLabel.setText("File missing: " + f.getName());
                    }
                };
                updateImage.run();

                if (capsule.imagePaths.size() > 1) {
                    JButton btnLeft = new JButton("◀");
                    btnLeft.setFocusPainted(false);
                    btnLeft.setFont(new Font("Arial", Font.BOLD, 12));
                    btnLeft.addActionListener(evt -> {
                        currentImageIndex = (currentImageIndex - 1 + capsule.imagePaths.size()) % capsule.imagePaths.size();
                        updateImage.run();
                    });
                    imgCarousel.add(btnLeft, BorderLayout.WEST);

                    JButton btnRight = new JButton("▶");
                    btnRight.setFocusPainted(false);
                    btnRight.setFont(new Font("Arial", Font.BOLD, 12));
                    btnRight.addActionListener(evt -> {
                        currentImageIndex = (currentImageIndex + 1) % capsule.imagePaths.size();
                        updateImage.run();
                    });
                    imgCarousel.add(btnRight, BorderLayout.EAST);
                }
            }
            mediaRow.add(imgCarousel);

            // Controls Column (Video, Voice, Attachments)
            JPanel controlsCol = new JPanel();
            controlsCol.setLayout(new BoxLayout(controlsCol, BoxLayout.Y_AXIS));
            controlsCol.setOpaque(false);

            // Video button
            if (capsule.videoPath != null && !capsule.videoPath.isEmpty()) {
                JButton btnVideo = new JButton("🎥 Play Attached Video");
                ThemeManager.styleSecondaryButton(btnVideo);
                btnVideo.setMaximumSize(new Dimension(300, 30));
                btnVideo.addActionListener(evt -> {
                    try {
                        Desktop.getDesktop().open(new File(capsule.videoPath));
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Could not open video file directly: " + ex.getMessage(), "Video Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
                controlsCol.add(btnVideo);
                controlsCol.add(Box.createVerticalStrut(5));
            }

            // Voice playback button & Equalizer Visualizer
            if (capsule.voicePath != null && !capsule.voicePath.isEmpty()) {
                JPanel voiceWrapper = new JPanel(new BorderLayout(8, 0));
                voiceWrapper.setOpaque(false);
                voiceWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
                voiceWrapper.setMaximumSize(new Dimension(300, 32));

                JButton btnVoice = new JButton("🔊 Play Voice message");
                ThemeManager.styleSecondaryButton(btnVoice);
                voiceWrapper.add(btnVoice, BorderLayout.CENTER);

                EqualizerVisualizer eq = new EqualizerVisualizer();
                eq.setPreferredSize(new Dimension(80, 30));
                voiceWrapper.add(eq, BorderLayout.EAST);

                btnVoice.addActionListener(evt -> {
                    audioPlayer.playAudio(new File(capsule.voicePath));
                    eq.startVisualizer();
                    // Stop visualizer after 5s or play length
                    Timer eqTimer = new Timer(5000, ae -> eq.stopVisualizer());
                    eqTimer.setRepeats(false);
                    eqTimer.start();
                });
                
                controlsCol.add(voiceWrapper);
                controlsCol.add(Box.createVerticalStrut(5));
            }

            // Attachment Files List
            if (capsule.attachmentPaths != null && !capsule.attachmentPaths.isEmpty()) {
                JButton btnAttach = new JButton("📎 Attachments (" + capsule.attachmentPaths.size() + ")");
                ThemeManager.styleSecondaryButton(btnAttach);
                btnAttach.setMaximumSize(new Dimension(300, 30));
                btnAttach.addActionListener(evt -> {
                    showAttachmentsDialog();
                });
                controlsCol.add(btnAttach);
            }
            
            if (controlsCol.getComponentCount() == 0) {
                JLabel lblNoMedia = new JLabel("No multimedia attachments.", SwingConstants.CENTER);
                lblNoMedia.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                lblNoMedia.setForeground(ThemeManager.getCurrentTheme().text.darker());
                controlsCol.add(lblNoMedia);
            }

            mediaRow.add(controlsCol);
            contentPane.add(mediaRow);
            contentPane.add(Box.createVerticalStrut(10));

            // --- 2. COLLABORATIVE NOTES SECTION ---
            if (capsule.coMessages != null && !capsule.coMessages.isEmpty()) {
                JPanel collabNotes = new JPanel();
                collabNotes.setLayout(new BoxLayout(collabNotes, BoxLayout.Y_AXIS));
                collabNotes.setBackground(ThemeManager.getCurrentTheme().panelBg);
                collabNotes.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeManager.getCurrentTheme().accentSec.darker(), 1),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
                collabNotes.setAlignmentX(Component.LEFT_ALIGNMENT);
                collabNotes.setMaximumSize(new Dimension(680, 110));

                JLabel collabHeader = new JLabel("👥 COLLABORATIVE LETTERS (FRIENDS CONTRIBUTIONS):");
                collabHeader.setFont(new Font("Segoe UI", Font.BOLD, 11));
                collabHeader.setForeground(ThemeManager.getCurrentTheme().accentSec);
                collabNotes.add(collabHeader);
                collabNotes.add(Box.createVerticalStrut(5));

                JPanel notesGrid = new JPanel();
                notesGrid.setLayout(new BoxLayout(notesGrid, BoxLayout.Y_AXIS));
                notesGrid.setOpaque(false);

                for (String noteMsg : capsule.coMessages) {
                    JLabel noteLbl = new JLabel("   • " + noteMsg);
                    noteLbl.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                    noteLbl.setForeground(ThemeManager.getCurrentTheme().text);
                    noteLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                    notesGrid.add(noteLbl);
                    notesGrid.add(Box.createVerticalStrut(2));
                }

                JScrollPane scrollNotes = new JScrollPane(notesGrid);
                scrollNotes.setBorder(null);
                scrollNotes.setOpaque(false);
                scrollNotes.getViewport().setOpaque(false);
                collabNotes.add(scrollNotes);

                contentPane.add(collabNotes);
                contentPane.add(Box.createVerticalStrut(10));
            }

            // Delete option for unlocked capsules too
            JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            bottomRow.setOpaque(false);
            bottomRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            bottomRow.setMaximumSize(new Dimension(680, 30));

            JButton btnDel = new JButton("Delete Archive");
            btnDel.setBackground(new Color(192, 57, 43));
            btnDel.setForeground(Color.WHITE);
            btnDel.setFocusPainted(false);
            btnDel.addActionListener(evt -> {
                int chk = JOptionPane.showConfirmDialog(this, "Permanently delete this unlocked memory?", "Delete Capsule", JOptionPane.YES_NO_OPTION);
                if (chk == JOptionPane.YES_OPTION) {
                    CapsuleManager.deleteCapsule(capsule);
                    reloadCapsuleList();
                }
            });
            bottomRow.add(btnDel);
            contentPane.add(bottomRow);

            contentPane.revalidate();
            contentPane.repaint();
        }

        private void showAttachmentsDialog() {
            JDialog dlg = new JDialog(ViewCapsulePage.this, "Capsule Attachments", true);
            dlg.setSize(400, 300);
            dlg.setLocationRelativeTo(this);
            dlg.setLayout(new BorderLayout());

            ThemeManager.Theme theme = ThemeManager.getCurrentTheme();

            JPanel listPanel = new JPanel();
            listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
            listPanel.setBackground(theme.bg);
            listPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

            for (String path : capsule.attachmentPaths) {
                File f = new File(path);
                JPanel item = new JPanel(new BorderLayout());
                item.setOpaque(false);
                item.setMaximumSize(new Dimension(360, 35));

                JLabel name = new JLabel(f.getName() + " (" + (f.length() / 1024) + " KB)");
                ThemeManager.styleLabel(name, false);
                item.add(name, BorderLayout.CENTER);

                JButton btnOpen = new JButton("Open");
                ThemeManager.styleButton(btnOpen);
                btnOpen.addActionListener(evt -> {
                    try {
                        Desktop.getDesktop().open(f);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dlg, "Error opening attachment: " + ex.getMessage());
                    }
                });
                item.add(btnOpen, BorderLayout.EAST);

                listPanel.add(item);
                listPanel.add(Box.createVerticalStrut(8));
            }

            JScrollPane scroll = new JScrollPane(listPanel);
            scroll.setBorder(null);
            dlg.add(scroll, BorderLayout.CENTER);
            dlg.setVisible(true);
        }

        private void openEditDialog() {
            JDialog editDlg = new JDialog(ViewCapsulePage.this, "Edit Capsule Settings", true);
            editDlg.setSize(450, 480);
            editDlg.setLocationRelativeTo(this);
            editDlg.setLayout(null);

            ThemeManager.Theme t = ThemeManager.getCurrentTheme();
            
            JPanel panel = new JPanel();
            panel.setLayout(null);
            panel.setBackground(t.bg);
            panel.setBounds(0, 0, 450, 480);
            editDlg.add(panel);

            JLabel header = new JLabel("Edit Time Capsule");
            ThemeManager.styleLabel(header, true);
            header.setBounds(30, 20, 300, 25);
            panel.add(header);

            JLabel titleLbl = new JLabel("Title:");
            ThemeManager.styleLabel(titleLbl, false);
            titleLbl.setBounds(30, 65, 390, 20);
            panel.add(titleLbl);

            JTextField tField = new JTextField(capsule.title);
            ThemeManager.styleTextField(tField);
            tField.setBounds(30, 90, 390, 30);
            panel.add(tField);

            JLabel catLbl = new JLabel("Category:");
            ThemeManager.styleLabel(catLbl, false);
            catLbl.setBounds(30, 130, 390, 20);
            panel.add(catLbl);

            JTextField cField = new JTextField(capsule.category);
            ThemeManager.styleTextField(cField);
            cField.setBounds(30, 155, 390, 30);
            panel.add(cField);

            JLabel msgLbl = new JLabel("Secret Message:");
            ThemeManager.styleLabel(msgLbl, false);
            msgLbl.setBounds(30, 195, 390, 20);
            panel.add(msgLbl);

            JTextArea mArea = new JTextArea(capsule.getDecryptedMessage());
            ThemeManager.styleTextArea(mArea);
            JScrollPane scrollM = new JScrollPane(mArea);
            scrollM.setBounds(30, 220, 390, 80);
            panel.add(scrollM);

            JLabel dLbl = new JLabel("Unlock Date:");
            ThemeManager.styleLabel(dLbl, false);
            dLbl.setBounds(30, 310, 390, 20);
            panel.add(dLbl);

            JTextField dField = new JTextField(capsule.unlockDate);
            ThemeManager.styleTextField(dField);
            dField.setBounds(30, 335, 390, 30);
            panel.add(dField);

            JButton save = new JButton("Save Changes");
            ThemeManager.styleButton(save);
            save.setBounds(30, 390, 390, 38);
            panel.add(save);

            save.addActionListener(evt -> {
                String title = tField.getText().trim();
                String category = cField.getText().trim();
                String msg = mArea.getText().trim();
                String uDate = dField.getText().trim();

                if (title.isEmpty() || category.isEmpty() || msg.isEmpty() || uDate.isEmpty()) {
                    JOptionPane.showMessageDialog(editDlg, "Fields cannot be empty!");
                    return;
                }
                try {
                    LocalDate.parse(uDate);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(editDlg, "Date format must be YYYY-MM-DD!");
                    return;
                }

                capsule.title = title;
                capsule.category = category;
                capsule.setDecryptedMessage(msg);
                capsule.unlockDate = uDate;

                CapsuleManager.saveCapsules();
                editDlg.dispose();
                reloadCapsuleList();
            });

            editDlg.setVisible(true);
        }
    }
}