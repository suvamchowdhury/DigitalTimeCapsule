import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class EqualizerVisualizer extends JPanel {
    private final int BAR_COUNT = 15;
    private int[] barHeights = new int[BAR_COUNT];
    private int[] targetHeights = new int[BAR_COUNT];
    private Timer timer;
    private Random rand = new Random();
    private boolean isPlaying = false;
    private double animationStep = 0.0;

    public EqualizerVisualizer() {
        setPreferredSize(new Dimension(220, 50));
        setBackground(new Color(0,0,0,0)); // transparent
        setOpaque(false);

        // Update loop (every 40ms ~ 25 FPS)
        timer = new Timer(40, e -> {
            if (isPlaying) {
                animationStep += 0.25;
                for (int i = 0; i < BAR_COUNT; i++) {
                    // Create a rhythmic wave pattern combined with slight randomness
                    double wave = Math.sin(animationStep + i * 0.8) * Math.cos(animationStep * 0.4 + i * 0.3);
                    double rawHeight = (wave + 1.0) / 2.0; // 0.0 to 1.0
                    targetHeights[i] = (int) (rawHeight * (getHeight() - 10) + 4);
                    
                    // Smooth transition (lerp)
                    barHeights[i] += (targetHeights[i] - barHeights[i]) * 0.4;
                }
            } else {
                // decay down to flat zero line
                for (int i = 0; i < BAR_COUNT; i++) {
                    barHeights[i] += (2 - barHeights[i]) * 0.25;
                    if (barHeights[i] < 2) barHeights[i] = 2;
                }
            }
            repaint();
        });
        timer.start();
    }

    public void startVisualizer() {
        isPlaying = true;
    }

    public void stopVisualizer() {
        isPlaying = false;
    }

    public void destroy() {
        if (timer != null) {
            timer.stop();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ThemeManager.Theme t = ThemeManager.getCurrentTheme();

        int w = getWidth();
        int h = getHeight();

        int gap = 3;
        int barW = (w - (gap * (BAR_COUNT - 1))) / BAR_COUNT;
        if (barW < 2) barW = 2;

        int startX = (w - (barW * BAR_COUNT + gap * (BAR_COUNT - 1))) / 2;

        for (int i = 0; i < BAR_COUNT; i++) {
            int x = startX + i * (barW + gap);
            int barH = barHeights[i];
            int y = h - barH;

            // Draw glowing gradient bar
            GradientPaint gp = new GradientPaint(
                    x, y, t.accentSec,
                    x, h, t.accent
            );
            g2d.setPaint(gp);
            g2d.fillRoundRect(x, y, barW, barH, 4, 4);

            // Draw a tiny dot glow at the peak
            if (isPlaying && barH > 8) {
                g2d.setColor(Color.WHITE);
                g2d.fillOval(x + barW / 2 - 1, y, 2, 2);
            }
        }
    }
}
