import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;

public class ThemeManager {

    public static class Theme {
        public String name;
        public Color bg;
        public Color panelBg;
        public Color text;
        public Color accent;
        public Color accentSec;
        public Color buttonBg;
        public Color buttonText;

        public Theme(String name, Color bg, Color panelBg, Color text, Color accent, Color accentSec, Color buttonBg, Color buttonText) {
            this.name = name;
            this.bg = bg;
            this.panelBg = panelBg;
            this.text = text;
            this.accent = accent;
            this.accentSec = accentSec;
            this.buttonBg = buttonBg;
            this.buttonText = buttonText;
        }
    }

    private static HashMap<String, Theme> themes = new HashMap<>();
    private static Theme currentTheme;

    static {
        themes.put("Cyberpunk Neon", new Theme(
                "Cyberpunk Neon",
                new Color(15, 12, 30),
                new Color(25, 20, 50),
                Color.WHITE,
                new Color(255, 0, 128),
                new Color(0, 240, 255),
                new Color(25, 20, 50),
                Color.WHITE
        ));

        themes.put("Aurora Teal", new Theme(
                "Aurora Teal",
                new Color(10, 25, 30),
                new Color(18, 40, 48),
                new Color(240, 248, 255),
                new Color(0, 220, 180),
                new Color(160, 255, 180),
                new Color(18, 40, 48),
                Color.WHITE
        ));

        themes.put("Deep Purple", new Theme(
                "Deep Purple",
                new Color(20, 10, 30),
                new Color(35, 18, 55),
                Color.WHITE,
                new Color(150, 60, 255),
                new Color(255, 120, 255),
                new Color(35, 18, 55),
                Color.WHITE
        ));

        themes.put("Forest Green", new Theme(
                "Forest Green",
                new Color(10, 22, 16),
                new Color(18, 38, 28),
                new Color(235, 245, 235),
                new Color(46, 204, 113),
                new Color(241, 196, 15),
                new Color(18, 38, 28),
                Color.WHITE
        ));

        themes.put("Classic Light", new Theme(
                "Classic Light",
                new Color(245, 246, 250),
                Color.WHITE,
                new Color(47, 53, 66),
                new Color(74, 144, 226),
                new Color(112, 161, 255),
                new Color(220, 225, 235),
                new Color(47, 53, 66)
        ));

        // Default theme
        currentTheme = themes.get("Cyberpunk Neon");
    }

    public static Theme getCurrentTheme() {
        return currentTheme;
    }

    public static void setTheme(String name) {
        if (themes.containsKey(name)) {
            currentTheme = themes.get(name);
        }
    }

    public static String[] getThemeNames() {
        return themes.keySet().toArray(new String[0]);
    }

    // Component Styling Helpers
    public static void styleButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(currentTheme.accent);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(currentTheme.accentSec);
                btn.setForeground(currentTheme.name.equals("Classic Light") ? Color.BLACK : Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(currentTheme.accent);
                btn.setForeground(Color.WHITE);
            }
        });
    }

    public static void styleSecondaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(currentTheme.panelBg);
        btn.setForeground(currentTheme.text);
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(currentTheme.accent, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBorder(new LineBorder(currentTheme.accentSec, 2));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBorder(new LineBorder(currentTheme.accent, 1));
            }
        });
    }

    public static void styleTextField(JTextField txt) {
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setBackground(currentTheme.panelBg);
        txt.setForeground(currentTheme.text);
        txt.setCaretColor(currentTheme.accent);
        txt.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(currentTheme.text.darker(), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        txt.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txt.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(currentTheme.accent, 1),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txt.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(currentTheme.text.darker(), 1),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
            }
        });
    }

    public static void styleTextArea(JTextArea txt) {
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setBackground(currentTheme.panelBg);
        txt.setForeground(currentTheme.text);
        txt.setCaretColor(currentTheme.accent);
        txt.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(currentTheme.text.darker(), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }

    public static void styleLabel(JLabel lbl, boolean isHeader) {
        if (isHeader) {
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lbl.setForeground(currentTheme.accent);
        } else {
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            lbl.setForeground(currentTheme.text);
        }
    }

    public static void stylePanel(JPanel pnl) {
        pnl.setBackground(currentTheme.bg);
    }

    public static void styleCardPanel(JPanel pnl) {
        pnl.setBackground(currentTheme.panelBg);
        pnl.setBorder(new LineBorder(currentTheme.accent.darker(), 1));
    }
}
