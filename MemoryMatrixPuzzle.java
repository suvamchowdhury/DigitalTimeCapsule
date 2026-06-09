import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;

public class MemoryMatrixPuzzle extends JDialog {
    private final int GRID_SIZE = 16;
    private final String[] SYMBOLS = {"0xAF", "0xD2", "0x5C", "0x89", "0xEE", "0x3A", "0xB7", "0x9F"};
    private ArrayList<String> cardValues = new ArrayList<>();
    private JButton[] buttons = new JButton[GRID_SIZE];
    
    private int firstCardIndex = -1;
    private int secondCardIndex = -1;
    private int pairsMatched = 0;
    private boolean isBusy = false;
    private boolean wasSolved = false;

    public MemoryMatrixPuzzle(Frame owner) {
        super(owner, "Security Key Bypass", true);
        setSize(420, 480);
        setLocationRelativeTo(owner);
        setUndecorated(true);
        
        ThemeManager.Theme theme = ThemeManager.getCurrentTheme();
        getRootPane().setBorder(BorderFactory.createLineBorder(theme.accent, 2));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(theme.panelBg);
        add(mainPanel);

        // Header Instructions
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(theme.bg);
        header.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        
        JLabel title = new JLabel("🔒 MEMORY MATRIX CORRUPTED", SwingConstants.CENTER);
        ThemeManager.styleLabel(title, true);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(title);

        JLabel instruct = new JLabel("Align matching hex codes to bypass encryption keys:", SwingConstants.CENTER);
        instruct.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        instruct.setForeground(theme.accentSec);
        header.add(instruct);

        mainPanel.add(header, BorderLayout.NORTH);

        // Grid Panel
        JPanel gridPanel = new JPanel(new GridLayout(4, 4, 8, 8));
        gridPanel.setBackground(theme.panelBg);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        mainPanel.add(gridPanel, BorderLayout.CENTER);

        // Setup values
        for (String s : SYMBOLS) {
            cardValues.add(s);
            cardValues.add(s);
        }
        Collections.shuffle(cardValues);

        // Create Grid Buttons
        for (int i = 0; i < GRID_SIZE; i++) {
            final int index = i;
            buttons[i] = new JButton("?");
            buttons[i].setFont(new Font("Consolas", Font.BOLD, 15));
            buttons[i].setBackground(theme.bg);
            buttons[i].setForeground(theme.text.darker());
            buttons[i].setFocusPainted(false);
            buttons[i].setBorder(BorderFactory.createLineBorder(theme.accent.darker(), 1));
            buttons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));

            buttons[i].addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (isBusy || index == firstCardIndex || index == secondCardIndex || buttons[index].getText().isEmpty()) {
                        return;
                    }
                    // Sound cue on click
                    SynthAudioEngine.playLockSound();
                    revealCard(index);
                }
            });
            gridPanel.add(buttons[i]);
        }

        // Footer status bar
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(theme.bg);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        JLabel status = new JLabel("Pairs Matched: 0 / 8", SwingConstants.CENTER);
        status.setFont(new Font("Segoe UI", Font.BOLD, 13));
        status.setForeground(theme.text);
        footer.add(status, BorderLayout.CENTER);

        mainPanel.add(footer, BorderLayout.SOUTH);
    }

    private void revealCard(int index) {
        ThemeManager.Theme theme = ThemeManager.getCurrentTheme();
        buttons[index].setText(cardValues.get(index));
        buttons[index].setForeground(theme.accentSec);
        buttons[index].setBorder(BorderFactory.createLineBorder(theme.accentSec, 2));

        if (firstCardIndex == -1) {
            firstCardIndex = index;
        } else {
            secondCardIndex = index;
            checkMatch();
        }
    }

    private void checkMatch() {
        if (cardValues.get(firstCardIndex).equals(cardValues.get(secondCardIndex))) {
            // MATCH
            pairsMatched++;
            
            // Highlight match green
            buttons[firstCardIndex].setBorder(BorderFactory.createLineBorder(Color.GREEN, 2));
            buttons[secondCardIndex].setBorder(BorderFactory.createLineBorder(Color.GREEN, 2));
            buttons[firstCardIndex].setForeground(Color.GREEN);
            buttons[secondCardIndex].setForeground(Color.GREEN);

            // Clean references
            firstCardIndex = -1;
            secondCardIndex = -1;

            // Update matched text
            JLabel statusLbl = (JLabel) ((JPanel) getContentPane().getComponent(0)).getComponent(2);
            statusLbl.setText("Pairs Matched: " + pairsMatched + " / 8");

            if (pairsMatched == 8) {
                wasSolved = true;
                // Success Audio arpeggio
                SynthAudioEngine.playUnlockSound();
                JOptionPane.showMessageDialog(this, "DECRYPTION BYPASS GRANTED!\nEncryption matrix successfully aligned.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
        } else {
            // MISMATCH
            isBusy = true;
            Timer mismatchTimer = new Timer(500, e -> {
                ThemeManager.Theme t = ThemeManager.getCurrentTheme();
                buttons[firstCardIndex].setText("?");
                buttons[firstCardIndex].setForeground(t.text.darker());
                buttons[firstCardIndex].setBorder(BorderFactory.createLineBorder(t.accent.darker(), 1));

                buttons[secondCardIndex].setText("?");
                buttons[secondCardIndex].setForeground(t.text.darker());
                buttons[secondCardIndex].setBorder(BorderFactory.createLineBorder(t.accent.darker(), 1));

                firstCardIndex = -1;
                secondCardIndex = -1;
                isBusy = false;
            });
            mismatchTimer.setRepeats(false);
            mismatchTimer.start();
        }
    }

    public boolean isSolved() {
        return wasSolved;
    }
}
