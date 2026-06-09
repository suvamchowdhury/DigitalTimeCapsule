import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;

public class CreateCapsulePage extends JFrame {

    private ArrayList<String> imagePaths = new ArrayList<>();
    private String videoPath = "";
    private String voicePath = "";
    private ArrayList<String> attachmentPaths = new ArrayList<>();
    private ArrayList<String> sharedFriends = new ArrayList<>();
    
    private AudioRecorder audioRecorder = new AudioRecorder();

    public CreateCapsulePage() {
        setTitle("Create Digital Time Capsule");
        setSize(550, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        ThemeManager.Theme theme = ThemeManager.getCurrentTheme();

        // Scrollable content wrapper
        JPanel scrollContainer = new JPanel();
        scrollContainer.setLayout(new BoxLayout(scrollContainer, BoxLayout.Y_AXIS));
        scrollContainer.setBackground(theme.bg);
        scrollContainer.setBorder(new EmptyBorder(20, 30, 20, 30));

        JScrollPane mainScroll = new JScrollPane(scrollContainer);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(mainScroll);

        // Header Panel with Back Button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        AnimatedBackButton back = new AnimatedBackButton();
        back.addActionListener(e -> {
            audioRecorder.stopRecording();
            audioRecorder.stopPlayback();
            dispose();
            new Dashboard();
        });
        headerPanel.add(back, BorderLayout.WEST);

        JLabel titleLbl = new JLabel("New Memory Capsule");
        ThemeManager.styleLabel(titleLbl, true);
        titleLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        headerPanel.add(titleLbl, BorderLayout.CENTER);
        
        scrollContainer.add(headerPanel);
        scrollContainer.add(Box.createVerticalStrut(20));

        // Forms card panel
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        ThemeManager.styleCardPanel(formCard);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                formCard.getBorder(),
                new EmptyBorder(15, 15, 15, 15)
        ));
        scrollContainer.add(formCard);

        // Title Input
        JLabel tLbl = new JLabel("Capsule Title:");
        ThemeManager.styleLabel(tLbl, false);
        tLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(tLbl);
        
        JTextField titleField = new JTextField();
        ThemeManager.styleTextField(titleField);
        titleField.setMaximumSize(new Dimension(500, 30));
        titleField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(titleField);
        formCard.add(Box.createVerticalStrut(10));

        // Category Input
        JLabel cLbl = new JLabel("Category (e.g. Family, Dreams, Travel):");
        ThemeManager.styleLabel(cLbl, false);
        cLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(cLbl);

        JTextField categoryField = new JTextField();
        ThemeManager.styleTextField(categoryField);
        categoryField.setMaximumSize(new Dimension(500, 30));
        categoryField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(categoryField);
        formCard.add(Box.createVerticalStrut(10));

        // Message input
        JLabel mLbl = new JLabel("Secret Capsule Message (Encrypted):");
        ThemeManager.styleLabel(mLbl, false);
        mLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(mLbl);

        JTextArea messageField = new JTextArea(5, 20);
        messageField.setLineWrap(true);
        messageField.setWrapStyleWord(true);
        ThemeManager.styleTextArea(messageField);
        JScrollPane sp = new JScrollPane(messageField);
        sp.setMaximumSize(new Dimension(500, 100));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(sp);
        formCard.add(Box.createVerticalStrut(10));

        // Unlock Date input
        JLabel dLbl = new JLabel("Unlock Date (YYYY-MM-DD):");
        ThemeManager.styleLabel(dLbl, false);
        dLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(dLbl);

        JTextField dateField = new JTextField(LocalDate.now().plusDays(1).toString());
        ThemeManager.styleTextField(dateField);
        dateField.setMaximumSize(new Dimension(500, 30));
        dateField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(dateField);
        formCard.add(Box.createVerticalStrut(10));

        // Email address
        JLabel eLbl = new JLabel("Recipient Email for Automatic Delivery (Optional):");
        ThemeManager.styleLabel(eLbl, false);
        eLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(eLbl);

        JTextField emailField = new JTextField();
        ThemeManager.styleTextField(emailField);
        emailField.setMaximumSize(new Dimension(500, 30));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(emailField);
        formCard.add(Box.createVerticalStrut(15));

        // Multimedia Section Divider
        JLabel mediaDiv = new JLabel("Multimedia & Attachments");
        mediaDiv.setFont(new Font("Segoe UI", Font.BOLD, 14));
        mediaDiv.setForeground(theme.accent);
        mediaDiv.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(mediaDiv);
        formCard.add(Box.createVerticalStrut(8));

        // Multiple Images Picker
        JPanel imgPicker = new JPanel(new BorderLayout());
        imgPicker.setOpaque(false);
        imgPicker.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addImgBtn = new JButton("📷 Add Images");
        ThemeManager.styleSecondaryButton(addImgBtn);
        imgPicker.add(addImgBtn, BorderLayout.WEST);

        JLabel imgCount = new JLabel("No images uploaded");
        ThemeManager.styleLabel(imgCount, false);
        imgCount.setBorder(new EmptyBorder(0, 15, 0, 0));
        imgPicker.add(imgCount, BorderLayout.CENTER);

        addImgBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setMultiSelectionEnabled(true);
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File[] files = fc.getSelectedFiles();
                for (File f : files) {
                    imagePaths.add(f.getAbsolutePath());
                }
                imgCount.setText(imagePaths.size() + " image(s) attached");
            }
        });
        formCard.add(imgPicker);
        formCard.add(Box.createVerticalStrut(8));

        // Video Picker
        JPanel videoPicker = new JPanel(new BorderLayout());
        videoPicker.setOpaque(false);
        videoPicker.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addVideoBtn = new JButton("🎥 Attach Video");
        ThemeManager.styleSecondaryButton(addVideoBtn);
        videoPicker.add(addVideoBtn, BorderLayout.WEST);

        JLabel videoName = new JLabel("No video attached");
        ThemeManager.styleLabel(videoName, false);
        videoName.setBorder(new EmptyBorder(0, 15, 0, 0));
        videoPicker.add(videoName, BorderLayout.CENTER);

        addVideoBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                videoPath = f.getAbsolutePath();
                videoName.setText(f.getName());
            }
        });
        formCard.add(videoPicker);
        formCard.add(Box.createVerticalStrut(8));

        // Audio Recorder Panel
        JPanel voicePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        voicePanel.setOpaque(false);
        voicePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel voiceLbl = new JLabel("Voice Msg:");
        ThemeManager.styleLabel(voiceLbl, false);
        voicePanel.add(voiceLbl);

        JButton btnRec = new JButton("🎙️ Record");
        ThemeManager.styleSecondaryButton(btnRec);
        
        JButton btnStop = new JButton("⏹️ Stop");
        ThemeManager.styleSecondaryButton(btnStop);
        btnStop.setEnabled(false);
        
        JButton btnPlay = new JButton("▶️ Play");
        ThemeManager.styleSecondaryButton(btnPlay);
        btnPlay.setEnabled(false);

        btnRec.addActionListener(e -> {
            try {
                File mediaDir = new File("capsule_media");
                if (!mediaDir.exists()) mediaDir.mkdirs();
                
                File wavFile = new File(mediaDir, "voice_" + System.currentTimeMillis() + ".wav");
                audioRecorder.startRecording(wavFile);
                voicePath = wavFile.getAbsolutePath();

                btnRec.setEnabled(false);
                btnStop.setEnabled(true);
                btnPlay.setEnabled(false);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Microphone access error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnStop.addActionListener(e -> {
            audioRecorder.stopRecording();
            btnRec.setEnabled(true);
            btnStop.setEnabled(false);
            btnPlay.setEnabled(true);
        });

        btnPlay.addActionListener(e -> {
            if (!voicePath.isEmpty()) {
                audioRecorder.playAudio(new File(voicePath));
            }
        });

        voicePanel.add(btnRec);
        voicePanel.add(btnStop);
        voicePanel.add(btnPlay);
        formCard.add(voicePanel);
        formCard.add(Box.createVerticalStrut(8));

        // Attachment File Picker
        JPanel filePicker = new JPanel(new BorderLayout());
        filePicker.setOpaque(false);
        filePicker.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addFileBtn = new JButton("📎 Attach Files");
        ThemeManager.styleSecondaryButton(addFileBtn);
        filePicker.add(addFileBtn, BorderLayout.WEST);

        JLabel fileCount = new JLabel("No attachments");
        ThemeManager.styleLabel(fileCount, false);
        fileCount.setBorder(new EmptyBorder(0, 15, 0, 0));
        filePicker.add(fileCount, BorderLayout.CENTER);

        addFileBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setMultiSelectionEnabled(true);
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File[] files = fc.getSelectedFiles();
                for (File f : files) {
                    attachmentPaths.add(f.getAbsolutePath());
                }
                fileCount.setText(attachmentPaths.size() + " file(s) attached");
            }
        });
        formCard.add(filePicker);
        formCard.add(Box.createVerticalStrut(15));

        // --- 1. FUTURE GOALS BUILDER ---
        formCard.add(Box.createVerticalStrut(10));
        JLabel goalsHeader = new JLabel("Target Goals for Future-Self:");
        ThemeManager.styleLabel(goalsHeader, false);
        goalsHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        goalsHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(goalsHeader);

        JPanel goalAddPanel = new JPanel(new BorderLayout(5, 0));
        goalAddPanel.setOpaque(false);
        goalAddPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        goalAddPanel.setMaximumSize(new Dimension(500, 30));

        JTextField goalInput = new JTextField();
        ThemeManager.styleTextField(goalInput);
        goalAddPanel.add(goalInput, BorderLayout.CENTER);

        JButton addGoalBtn = new JButton("➕ Add Goal");
        ThemeManager.styleButton(addGoalBtn);
        addGoalBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        goalAddPanel.add(addGoalBtn, BorderLayout.EAST);
        formCard.add(goalAddPanel);

        DefaultListModel<String> goalsModel = new DefaultListModel<>();
        JList<String> goalsList = new JList<>(goalsModel);
        goalsList.setBackground(theme.panelBg);
        goalsList.setForeground(theme.text);
        goalsList.setBorder(BorderFactory.createLineBorder(theme.text.darker(), 1));
        JScrollPane scrollGoals = new JScrollPane(goalsList);
        scrollGoals.setMaximumSize(new Dimension(500, 75));
        scrollGoals.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(Box.createVerticalStrut(5));
        formCard.add(scrollGoals);

        addGoalBtn.addActionListener(evt -> {
            String text = goalInput.getText().trim();
            if (!text.isEmpty()) {
                goalsModel.addElement(text);
                goalInput.setText("");
            }
        });

        // --- 2. PUZZLE LOCK CHECKBOX ---
        formCard.add(Box.createVerticalStrut(15));
        JCheckBox puzzleLockCb = new JCheckBox("🔒 Seal with Matrix Key Alignment Bypass Puzzle");
        puzzleLockCb.setFont(new Font("Segoe UI", Font.BOLD, 12));
        puzzleLockCb.setForeground(theme.accent);
        puzzleLockCb.setBackground(theme.panelBg);
        puzzleLockCb.setFocusPainted(false);
        puzzleLockCb.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(puzzleLockCb);

        // --- 3. FRIENDS INTEGRATION ---
        formCard.add(Box.createVerticalStrut(15));
        JLabel friendShareDiv = new JLabel("Friends Circle Sharing & Collaborations:");
        friendShareDiv.setFont(new Font("Segoe UI", Font.BOLD, 13));
        friendShareDiv.setForeground(theme.accentSec);
        friendShareDiv.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(friendShareDiv);
        formCard.add(Box.createVerticalStrut(5));

        User current = UserManager.getUser(Session.currentUser);
        JPanel friendListPanel = new JPanel();
        friendListPanel.setLayout(new BoxLayout(friendListPanel, BoxLayout.Y_AXIS));
        friendListPanel.setBackground(theme.panelBg);

        ArrayList<JCheckBox> checkBoxes = new ArrayList<>();
        if (current != null && current.friends != null && !current.friends.isEmpty()) {
            for (String f : current.friends) {
                JCheckBox cb = new JCheckBox(f);
                cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                cb.setForeground(theme.text);
                cb.setBackground(theme.panelBg);
                cb.setFocusPainted(false);
                friendListPanel.add(cb);
                checkBoxes.add(cb);
            }
        } else {
            JLabel noF = new JLabel("Add friends in Friend Circle to share or co-create!");
            noF.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            noF.setForeground(theme.text.darker());
            friendListPanel.add(noF);
        }

        JScrollPane scrollFriendsList = new JScrollPane(friendListPanel);
        scrollFriendsList.setMaximumSize(new Dimension(500, 90));
        scrollFriendsList.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(scrollFriendsList);
        formCard.add(Box.createVerticalStrut(8));

        // Collaborative Mode Toggles
        JPanel toggleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        toggleRow.setOpaque(false);
        toggleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox shareOnUnlockCb = new JCheckBox("Share Recipient");
        shareOnUnlockCb.setSelected(true);
        shareOnUnlockCb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        shareOnUnlockCb.setForeground(theme.text);
        shareOnUnlockCb.setOpaque(false);
        toggleRow.add(shareOnUnlockCb);

        JCheckBox inviteToCollabCb = new JCheckBox("Invite Co-contributor");
        inviteToCollabCb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        inviteToCollabCb.setForeground(theme.text);
        inviteToCollabCb.setOpaque(false);
        toggleRow.add(inviteToCollabCb);

        formCard.add(toggleRow);
        formCard.add(Box.createVerticalStrut(20));

        // Submit Save Button
        JButton saveBtn = new JButton("🔒 Seal Time Capsule");
        ThemeManager.styleButton(saveBtn);
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.setMaximumSize(new Dimension(500, 42));
        formCard.add(saveBtn);

        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String category = categoryField.getText().trim();
            String message = messageField.getText().trim();
            String uDate = dateField.getText().trim();
            String email = emailField.getText().trim();

            if (title.isEmpty() || category.isEmpty() || message.isEmpty() || uDate.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title, category, message, and date are required!", "Validation Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                LocalDate.parse(uDate); // Validate format YYYY-MM-DD
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Unlock date must match format YYYY-MM-DD!", "Date Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Gather selected friends
            ArrayList<String> recipients = new ArrayList<>();
            ArrayList<String> collaborators = new ArrayList<>();
            for (JCheckBox cb : checkBoxes) {
                if (cb.isSelected()) {
                    if (shareOnUnlockCb.isSelected()) {
                        recipients.add(cb.getText());
                    }
                    if (inviteToCollabCb.isSelected()) {
                        collaborators.add(cb.getText());
                    }
                }
            }

            // Construct capsule (first image will populate default legacy field c.imagePath)
            String primaryImage = imagePaths.isEmpty() ? "" : imagePaths.get(0);
            Capsule c = new Capsule(
                    Session.currentUser,
                    title,
                    category,
                    message,
                    uDate,
                    primaryImage,
                    email
            );

            // Populate multi-multimedia fields
            c.imagePaths = new ArrayList<>(imagePaths);
            c.videoPath = videoPath;
            c.voicePath = voicePath;
            c.attachmentPaths = new ArrayList<>(attachmentPaths);
            c.sharedWith = new ArrayList<>(recipients);
            c.contributingFriends = new ArrayList<>(collaborators);
            
            // Set Puzzle Lock
            c.hasPuzzleLock = puzzleLockCb.isSelected();

            // Populate Goals List
            c.goals = new ArrayList<>();
            c.goalCompletions = new ArrayList<>();
            for (int i = 0; i < goalsModel.size(); i++) {
                c.goals.add(goalsModel.getElementAt(i));
                c.goalCompletions.add(false); // initially incomplete
            }

            // Play synth sound on seal!
            SynthAudioEngine.playLockSound();

            CapsuleManager.loadCapsules();
            CapsuleManager.capsules.add(c);
            CapsuleManager.saveCapsules();

            audioRecorder.stopRecording();
            audioRecorder.stopPlayback();

            JOptionPane.showMessageDialog(this, "Time Capsule successfully sealed and saved!", "Sealed", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new Dashboard();
        });

        setVisible(true);
    }
}