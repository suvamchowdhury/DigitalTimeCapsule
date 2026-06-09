import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Random;

public class CapsuleOpeningDialog extends JDialog {
    private int progress = 0;
    private double rotationAngle = 0;
    private String statusText = "Initializing secure connection...";
    private Timer animTimer;
    private boolean isFinished = false;

    // Burst particles
    private static class BurstParticle {
        double x, y;
        double vx, vy;
        int size;
        Color color;

        BurstParticle(int startX, int startY, Random rand, Color c) {
            x = startX;
            y = startY;
            double angle = rand.nextDouble() * 2 * Math.PI;
            double speed = rand.nextDouble() * 5 + 2;
            vx = Math.cos(angle) * speed;
            vy = Math.sin(angle) * speed;
            size = rand.nextInt(6) + 4;
            color = c;
        }

        void update() {
            x += vx;
            y += vy;
            vy += 0.1; // gravity
        }
    }

    private ArrayList<BurstParticle> particles = new ArrayList<>();
    private Random rand = new Random();

    public CapsuleOpeningDialog(Frame owner, String capsuleTitle) {
        super(owner, "Opening: " + capsuleTitle, true);
        setSize(450, 320);
        setLocationRelativeTo(owner);
        setUndecorated(true); // Borderless modern window
        getRootPane().setBorder(BorderFactory.createLineBorder(ThemeManager.getCurrentTheme().accent, 2));

        AnimationPanel animPanel = new AnimationPanel();
        add(animPanel);

        ThemeManager.Theme theme = ThemeManager.getCurrentTheme();

        animTimer = new Timer(25, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (progress < 100) {
                    progress += 1;
                    rotationAngle += 0.08;

                    // Update statuses
                    if (progress < 25) {
                        statusText = "Establishing quantum connection...";
                    } else if (progress < 55) {
                        statusText = "Decrypting archive data (AES-128)...";
                    } else if (progress < 80) {
                        statusText = "Reconstructing voice and files...";
                    } else {
                        statusText = "Assembling digital memory...";
                    }
                } else if (!isFinished) {
                    isFinished = true;
                    statusText = "Archive successfully retrieved!";
                    // Trigger particle burst at center
                    Color c1 = theme.accent;
                    Color c2 = theme.accentSec;
                    for (int i = 0; i < 60; i++) {
                        particles.add(new BurstParticle(225, 120, rand, rand.nextBoolean() ? c1 : c2));
                    }
                } else {
                    // Update particles
                    for (BurstParticle p : particles) {
                        p.update();
                    }
                    // Wait a bit after 100% to let particles explode
                    if (particles.size() > 0 && particles.get(0).y > 350) {
                        animTimer.stop();
                        dispose();
                    }
                    // Timeout fallback if particles take too long
                    if (progress++ > 140) {
                        animTimer.stop();
                        dispose();
                    }
                }
                animPanel.repaint();
            }
        });
        animTimer.start();
    }

    private class AnimationPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            ThemeManager.Theme t = ThemeManager.getCurrentTheme();

            // Background fill
            g2d.setColor(t.panelBg);
            g2d.fillRect(0, 0, getWidth(), getHeight());

            // Subtle inner glow border
            g2d.setColor(new Color(t.accent.getRed(), t.accent.getGreen(), t.accent.getBlue(), 30));
            g2d.setStroke(new BasicStroke(4.0f));
            g2d.drawRect(5, 5, getWidth() - 10, getHeight() - 10);

            // Title
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2d.setColor(t.accent);
            FontMetrics fm = g2d.getFontMetrics();
            String title = "UNLOCKING TIME CAPSULE";
            g2d.drawString(title, (getWidth() - fm.stringWidth(title)) / 2, 45);

            // Decryption Visual Ring
            int cx = getWidth() / 2;
            int cy = 120;
            int radius = 55;

            // Draw rotating holographic arc
            g2d.setStroke(new BasicStroke(3.0f));
            g2d.setColor(new Color(t.accentSec.getRed(), t.accentSec.getGreen(), t.accentSec.getBlue(), 80));
            g2d.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);

            g2d.setStroke(new BasicStroke(4.0f));
            g2d.setColor(t.accent);
            int startAngle = (int) Math.toDegrees(rotationAngle);
            g2d.drawArc(cx - radius, cy - radius, radius * 2, radius * 2, startAngle, 120);

            // Inner circle filling with progress
            g2d.setColor(new Color(t.accent.getRed(), t.accent.getGreen(), t.accent.getBlue(), 40));
            int fillRadius = (int) (radius * (progress / 100.0));
            g2d.fillOval(cx - fillRadius, cy - fillRadius, fillRadius * 2, fillRadius * 2);

            // Draw Lock icon inside
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 28));
            String lockIcon = progress < 100 ? "🔒" : "🔓";
            FontMetrics fmLock = g2d.getFontMetrics();
            g2d.drawString(lockIcon, cx - fmLock.stringWidth(lockIcon) / 2, cy + fmLock.getAscent() / 2 - 2);

            // Draw progress percentage text below lock
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2d.setColor(t.text);
            String pct = progress <= 100 ? progress + "%" : "100%";
            FontMetrics fmPct = g2d.getFontMetrics();
            g2d.drawString(pct, cx - fmPct.stringWidth(pct) / 2, cy + radius + 25);

            // Status message
            g2d.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            g2d.setColor(t.accentSec);
            FontMetrics fmStatus = g2d.getFontMetrics();
            g2d.drawString(statusText, (getWidth() - fmStatus.stringWidth(statusText)) / 2, cy + radius + 55);

            // Draw particles
            g2d.setStroke(new BasicStroke(1.0f));
            for (BurstParticle p : particles) {
                g2d.setColor(p.color);
                g2d.fillOval((int) p.x, (int) p.y, p.size, p.size);
            }
        }
    }
}
