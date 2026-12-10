package TicTacToe;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Màn hình lựa chọn chế độ chơi Tic Tac Toe. */
public class ModeSelection extends JFrame {

    private static final Color ACCENT = new Color(76, 175, 140);

    public ModeSelection() {
        setTitle("Tic Tac Toe - Chọn chế độ");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setContentPane(createSelectionPanel());
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createSelectionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(24, 28, 40));
        panel.setBorder(BorderFactory.createEmptyBorder(42, 56, 42, 56));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(10, 0, 10, 0);

        JLabel title = new JLabel("CHỌN CHẾ ĐỘ", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 10, 0);
        panel.add(title, constraints);

        JLabel subtitle = new JLabel("Bạn muốn chơi với ai?", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(185, 194, 210));
        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 30, 0);
        panel.add(subtitle, constraints);

        JLabel marks = new JLabel("X     O     X", SwingConstants.CENTER);
        marks.setFont(new Font("SansSerif", Font.BOLD, 28));
        marks.setForeground(ACCENT);
        constraints.gridy = 2;
        constraints.insets = new Insets(0, 0, 24, 0);
        panel.add(marks, constraints);

        JButton playerButton = createButton(
                "CHƠI VỚI NGƯỜI", ACCENT, Color.WHITE);
        playerButton.addActionListener(event -> {
            dispose();
            new PlayerSetup();
        });
        constraints.gridy = 3;
        constraints.insets = new Insets(8, 0, 6, 0);
        panel.add(playerButton, constraints);

        JButton aiButton = createButton(
                "CHƠI VỚI MÁY", new Color(65, 125, 190), Color.WHITE);
        aiButton.addActionListener(event -> {
            dispose();
            new AISetup();
        });
        constraints.gridy = 4;
        constraints.insets = new Insets(6, 0, 12, 0);
        panel.add(aiButton, constraints);

        JButton backButton = createButton(
                "QUAY LẠI", new Color(55, 63, 80), Color.WHITE);
        backButton.addActionListener(event -> {
            dispose();
            new MainMenu();
        });
        constraints.gridy = 5;
        constraints.insets = new Insets(8, 0, 0, 0);
        panel.add(backButton, constraints);

        panel.setPreferredSize(new Dimension(420, 440));
        return panel;
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(250, 48));
        button.setMaximumSize(new Dimension(250, 48));
        return button;
    }
}
