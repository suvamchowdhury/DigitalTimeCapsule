import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;

public class EmailMockService {

    public static void showEmail(String to, String subject, String body, ArrayList<String> attachmentPaths) {
        // Run on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            JDialog dialog = new JDialog((Frame) null, "Mock Email Client - Delivery Confirmation", true);
            dialog.setSize(550, 420);
            dialog.setLocationRelativeTo(null);
            dialog.setLayout(new BorderLayout());

            ThemeManager.Theme t = ThemeManager.getCurrentTheme();

            // Root panel with theme styling
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(t.panelBg);
            mainPanel.setBorder(BorderFactory.createLineBorder(t.accent, 2));

            // Email Header Panel
            JPanel headerPanel = new JPanel(new GridBagLayout());
            headerPanel.setBackground(t.bg);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.insets = new Insets(2, 0, 2, 0);

            JLabel fromLbl = new JLabel("From: noreply@digitalcapsule.com (Digital Time Capsule)");
            fromLbl.setForeground(t.accentSec);
            fromLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            headerPanel.add(fromLbl, gbc);

            gbc.gridy++;
            JLabel toLbl = new JLabel("To: " + to);
            toLbl.setForeground(t.text);
            toLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            headerPanel.add(toLbl, gbc);

            gbc.gridy++;
            JLabel subLbl = new JLabel("Subject: " + subject);
            subLbl.setForeground(Color.WHITE);
            subLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            headerPanel.add(subLbl, gbc);

            mainPanel.add(headerPanel, BorderLayout.NORTH);

            // Email Body Content
            JTextArea bodyArea = new JTextArea(body);
            bodyArea.setEditable(false);
            bodyArea.setLineWrap(true);
            bodyArea.setWrapStyleWord(true);
            bodyArea.setBackground(t.panelBg);
            bodyArea.setForeground(t.text);
            bodyArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            bodyArea.setCaretColor(t.accent);

            JScrollPane scrollBody = new JScrollPane(bodyArea);
            scrollBody.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 1, 0, t.accent.darker()),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            scrollBody.getViewport().setBackground(t.panelBg);

            mainPanel.add(scrollBody, BorderLayout.CENTER);

            // Bottom Panel: Attachments & Buttons
            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.setBackground(t.bg);
            bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

            // Attachments list
            if (attachmentPaths != null && !attachmentPaths.isEmpty()) {
                JPanel attachPanel = new JPanel();
                attachPanel.setLayout(new BoxLayout(attachPanel, BoxLayout.Y_AXIS));
                attachPanel.setBackground(t.bg);
                
                JLabel attachTitle = new JLabel("📎 Attachments (" + attachmentPaths.size() + "):");
                attachTitle.setForeground(t.accent);
                attachTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
                attachPanel.add(attachTitle);

                for (String path : attachmentPaths) {
                    if (path != null && !path.trim().isEmpty()) {
                        File f = new File(path);
                        JLabel fileLbl = new JLabel("   • " + f.getName() + " (" + (f.length() / 1024) + " KB)");
                        fileLbl.setForeground(t.text);
                        fileLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                        attachPanel.add(fileLbl);
                    }
                }
                bottomPanel.add(attachPanel, BorderLayout.CENTER);
            }

            // Close button
            JButton okBtn = new JButton("Dismiss Message");
            ThemeManager.styleButton(okBtn);
            okBtn.addActionListener(e -> dialog.dispose());

            JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnWrapper.setBackground(t.bg);
            btnWrapper.add(okBtn);
            bottomPanel.add(btnWrapper, BorderLayout.SOUTH);

            mainPanel.add(bottomPanel, BorderLayout.SOUTH);

            dialog.add(mainPanel);
            dialog.setVisible(true);
        });
    }
}
