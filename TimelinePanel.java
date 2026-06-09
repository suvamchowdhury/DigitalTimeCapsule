import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;

public class TimelinePanel extends JPanel {

    public TimelinePanel() {
        setLayout(null);
        ThemeManager.Theme theme = ThemeManager.getCurrentTheme();
        setBackground(theme.bg);
        
        refreshTimeline();
    }

    public void refreshTimeline() {
        removeAll();
        ThemeManager.Theme theme = ThemeManager.getCurrentTheme();

        // Load and sort capsules by unlockDate
        CapsuleManager.loadCapsules();
        ArrayList<Capsule> list = CapsuleManager.getUserCapsules(Session.currentUser);
        list.addAll(CapsuleManager.getSharedCapsules(Session.currentUser));

        // Sort chronologically
        Collections.sort(list, (c1, c2) -> {
            try {
                LocalDate d1 = LocalDate.parse(c1.unlockDate);
                LocalDate d2 = LocalDate.parse(c2.unlockDate);
                return d1.compareTo(d2);
            } catch (Exception e) {
                return 0;
            }
        });

        int cardWidth = 220;
        int cardHeight = 85;
        int verticalGap = 120;
        int startY = 60;

        int index = 0;
        for (Capsule c : list) {
            boolean isLocked = false;
            long daysLeft = 0;
            try {
                LocalDate unlock = LocalDate.parse(c.unlockDate);
                isLocked = LocalDate.now().isBefore(unlock);
                daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), unlock);
            } catch (Exception ex) {
                // assume unlocked if parse fails
            }

            // Stagger cards: even index = left side, odd index = right side
            int cardX;
            if (index % 2 == 0) {
                cardX = 50; // left side of center line
            } else {
                cardX = 330; // right side of center line
            }
            int cardY = startY + index * verticalGap;

            // Make a mini card panel
            JPanel nodeCard = createTimelineNodeCard(c, isLocked, daysLeft);
            nodeCard.setBounds(cardX, cardY, cardWidth, cardHeight);
            add(nodeCard);

            index++;
        }

        // Set dimensions of container for scroll pane compatibility
        int totalHeight = startY + index * verticalGap + 40;
        setPreferredSize(new Dimension(600, Math.max(totalHeight, 500)));

        revalidate();
        repaint();
    }

    private JPanel createTimelineNodeCard(Capsule c, boolean isLocked, long daysLeft) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        ThemeManager.styleCardPanel(card);
        card.setBorder(BorderFactory.createCompoundBorder(
                card.getBorder(),
                new EmptyBorder(8, 10, 8, 10)
        ));

        JLabel title = new JLabel(c.title.toUpperCase());
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(ThemeManager.getCurrentTheme().accent);
        card.add(title);

        JLabel cat = new JLabel("Category: " + c.category);
        cat.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        cat.setForeground(ThemeManager.getCurrentTheme().text);
        card.add(cat);

        JLabel unlock = new JLabel("Date: " + c.unlockDate);
        unlock.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        unlock.setForeground(ThemeManager.getCurrentTheme().text.darker());
        card.add(unlock);

        JLabel status = new JLabel(isLocked ? "🔒 Locked (" + daysLeft + "d left)" : "🔓 Unlocked");
        status.setFont(new Font("Segoe UI", Font.BOLD, 10));
        status.setForeground(isLocked ? Color.RED : Color.GREEN);
        card.add(status);

        return card;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ThemeManager.Theme theme = ThemeManager.getCurrentTheme();

        int centerX = getWidth() / 2;
        int height = getHeight();

        // 1. Draw central glowing neon time-axis beam
        g2d.setStroke(new BasicStroke(3.0f));
        g2d.setColor(theme.accent.darker().darker());
        g2d.drawLine(centerX, 0, centerX, height);

        g2d.setStroke(new BasicStroke(1.5f));
        g2d.setColor(theme.accentSec);
        g2d.drawLine(centerX, 0, centerX, height);

        // 2. Draw connections and circles for each node
        int verticalGap = 120;
        int startY = 60;
        int nodeRadius = 8;
        int cardHeight = 85;

        // Fetch count
        CapsuleManager.loadCapsules();
        ArrayList<Capsule> list = CapsuleManager.getUserCapsules(Session.currentUser);
        list.addAll(CapsuleManager.getSharedCapsules(Session.currentUser));

        for (int i = 0; i < list.size(); i++) {
            Capsule c = list.get(i);
            boolean isLocked = false;
            try {
                isLocked = LocalDate.now().isBefore(LocalDate.parse(c.unlockDate));
            } catch (Exception ex) {}

            int nodeY = startY + i * verticalGap + cardHeight / 2;

            // Draw horizontal connection link to card
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.setColor(isLocked ? theme.accent.darker() : Color.GREEN.darker());
            
            if (i % 2 == 0) {
                // Link left: from (centerX) to (270)
                g2d.drawLine(centerX, nodeY, 270, nodeY);
            } else {
                // Link right: from (centerX) to (330)
                g2d.drawLine(centerX, nodeY, 330, nodeY);
            }

            // Draw glowing time-node circle in the center line
            Color nodeColor = isLocked ? theme.accent : Color.GREEN;
            g2d.setColor(new Color(nodeColor.getRed(), nodeColor.getGreen(), nodeColor.getBlue(), 80));
            g2d.fillOval(centerX - nodeRadius - 3, nodeY - nodeRadius - 3, (nodeRadius + 3) * 2, (nodeRadius + 3) * 2);

            g2d.setColor(nodeColor);
            g2d.fillOval(centerX - nodeRadius, nodeY - nodeRadius, nodeRadius * 2, nodeRadius * 2);

            g2d.setColor(Color.WHITE);
            g2d.fillOval(centerX - 3, nodeY - 3, 6, 6);
        }
    }
}
