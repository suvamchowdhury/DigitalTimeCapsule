import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.Random;

public class AnimatedBackgroundPanel extends JPanel {
    private static class Particle {
        double x, y;
        double vx, vy;
        double size;
        Color color;

        Particle(int width, int height, Random rand) {
            x = rand.nextInt(width > 0 ? width : 800);
            y = rand.nextInt(height > 0 ? height : 600);
            vx = (rand.nextDouble() - 0.5) * 1.5;
            vy = (rand.nextDouble() - 0.5) * 1.5;
            size = rand.nextDouble() * 4 + 2;
        }

        void update(int width, int height) {
            x += vx;
            y += vy;

            if (x < 0 || x > width) vx *= -1;
            if (y < 0 || y > height) vy *= -1;

            // Constrain
            if (x < 0) x = 0;
            if (x > width) x = width;
            if (y < 0) y = 0;
            if (y > height) y = height;
        }
    }

    private ArrayList<Particle> particles = new ArrayList<>();
    private final int PARTICLE_COUNT = 45;
    private final Random rand = new Random();
    private Timer timer;

    public AnimatedBackgroundPanel() {
        setLayout(null);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                initParticles();
            }
        });

        // Background repaint timer (approx 50 FPS)
        timer = new Timer(20, e -> {
            updateParticles();
            repaint();
        });
        timer.start();
    }

    private void initParticles() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        particles.clear();
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            particles.add(new Particle(w, h, rand));
        }
    }

    private void updateParticles() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // If list is somehow empty (e.g. resized before initialization)
        if (particles.isEmpty()) {
            initParticles();
        }

        for (Particle p : particles) {
            p.update(w, h);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ThemeManager.Theme t = ThemeManager.getCurrentTheme();
        
        // Draw main background gradient
        GradientPaint gp = new GradientPaint(
                0, 0, t.bg,
                0, getHeight(), t.bg.darker()
        );
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Draw connections
        g2d.setStroke(new BasicStroke(1.0f));
        Color accent = t.accent;
        Color accentSec = t.accentSec;

        int connectionDistance = 100;
        for (int i = 0; i < particles.size(); i++) {
            Particle p1 = particles.get(i);
            for (int j = i + 1; j < particles.size(); j++) {
                Particle p2 = particles.get(j);
                double dx = p1.x - p2.x;
                double dy = p1.y - p2.y;
                double dist = Math.sqrt(dx * dx + dy * dy);

                if (dist < connectionDistance) {
                    double alpha = (1.0 - (dist / connectionDistance)) * 0.25; // max 25% opacity
                    int alphaVal = (int) (alpha * 255);
                    Color connColor = new Color(accentSec.getRed(), accentSec.getGreen(), accentSec.getBlue(), alphaVal);
                    g2d.setColor(connColor);
                    g2d.drawLine((int) p1.x, (int) p1.y, (int) p2.x, (int) p2.y);
                }
            }
        }

        // Draw particles
        for (Particle p : particles) {
            double alpha = 0.6; // 60% opacity
            int alphaVal = (int) (alpha * 255);
            Color pColor = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), alphaVal);
            g2d.setColor(pColor);
            g2d.fillOval((int) (p.x - p.size / 2), (int) (p.y - p.size / 2), (int) p.size, (int) p.size);
            
            // Draw subtle glow
            Color glowColor = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), (int)(alphaVal * 0.3));
            g2d.setColor(glowColor);
            g2d.fillOval((int) (p.x - p.size), (int) (p.y - p.size), (int) (p.size * 2), (int) (p.size * 2));
        }
    }

    public void stopAnimation() {
        if (timer != null) timer.stop();
    }
}
