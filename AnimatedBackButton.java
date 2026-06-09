import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class AnimatedBackButton extends JButton {
    private double arrowOffset = 0.0;
    private Timer animTimer;
    private boolean isHovered = false;

    public AnimatedBackButton() {
        super("Back");
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(5, 15, 5, 15));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                triggerAnimation(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                triggerAnimation(false);
            }
        });
    }

    private void triggerAnimation(boolean forward) {
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }

        animTimer = new Timer(15, e -> {
            if (forward) {
                if (arrowOffset < 6.0) {
                    arrowOffset += 0.6;
                    repaint();
                } else {
                    arrowOffset = 6.0;
                    animTimer.stop();
                }
            } else {
                if (arrowOffset > 0.0) {
                    arrowOffset -= 0.6;
                    repaint();
                } else {
                    arrowOffset = 0.0;
                    animTimer.stop();
                }
            }
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ThemeManager.Theme t = ThemeManager.getCurrentTheme();

        // Paint background capsule/rounded rectangle
        if (isHovered) {
            g2d.setColor(new Color(t.accent.getRed(), t.accent.getGreen(), t.accent.getBlue(), 40));
        } else {
            g2d.setColor(new Color(t.panelBg.getRed(), t.panelBg.getGreen(), t.panelBg.getBlue(), 120));
        }
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

        // Border outline
        g2d.setColor(isHovered ? t.accent : t.accent.darker());
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 15, 15);

        // Text & Arrow placement
        g2d.setFont(getFont());
        g2d.setColor(isHovered ? t.accentSec : t.text);

        FontMetrics fm = g2d.getFontMetrics();
        String text = getText();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();

        // Calculate combined width (Arrow + gap + Text)
        // Arrow starts at (cx - arrowOffset), text is drawn centered
        int arrowWidth = fm.stringWidth("←");
        int gap = 6;
        int totalW = arrowWidth + gap + textWidth;

        int startX = (getWidth() - totalW) / 2;
        int textY = (getHeight() + textHeight) / 2 - 2;

        // Draw arrow with X offset
        int arrowX = startX - (int) arrowOffset;
        g2d.drawString("←", arrowX, textY);

        // Draw text
        int textX = startX + arrowWidth + gap;
        g2d.drawString(text, textX, textY);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 20, d.height + 6);
    }
}
