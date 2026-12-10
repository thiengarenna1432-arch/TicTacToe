package TicTacToe;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Màn hình hiển thị kết quả sau khi một ván đấu kết thúc. */
public class ResultForm extends JFrame {

    private static final Color BACKGROUND = new Color(24, 28, 40);
    private static final Color ACCENT = new Color(76, 175, 140);

    public ResultForm(String titleText, String message,
            Runnable onPlayAgain, Runnable onMainMenu) {
        setTitle("Tic Tac Toe - Kết quả");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setResizable(false);
        setContentPane(createResultPanel(titleText, message, onPlayAgain, onMainMenu));
        pack();
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                dispose();
                onMainMenu.run();
            }
        });

        setVisible(true);
    }

    private JPanel createResultPanel(String titleText, String message,
            Runnable onPlayAgain, Runnable onMainMenu) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(36, 42, 36, 42));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("GAME OVER", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        c.gridy = 0;
        c.insets = new Insets(0, 0, 18, 0);
        panel.add(title, c);

        JLabel result = new JLabel(titleText, SwingConstants.CENTER);
        result.setFont(new Font("SansSerif", Font.BOLD, 25));
        result.setForeground(ACCENT);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 10, 0);
        panel.add(result, c);

        JLabel detail = new JLabel(message, SwingConstants.CENTER);
        detail.setFont(new Font("SansSerif", Font.PLAIN, 14));
        detail.setForeground(new Color(185, 194, 210));
        c.gridy = 2;
        c.insets = new Insets(0, 0, 28, 0);
        panel.add(detail, c);

        JButton playAgainButton = createButton("CHƠI LẠI", ACCENT);
        playAgainButton.addActionListener(event -> {
            dispose();
            onPlayAgain.run();
        });
        c.gridy = 3;
        c.insets = new Insets(6, 0, 6, 0);
        panel.add(playAgainButton, c);

        JButton menuButton = createButton("VỀ MENU CHÍNH", new Color(55, 63, 80));
        menuButton.addActionListener(event -> {
            dispose();
            onMainMenu.run();
        });
        c.gridy = 4;
        c.insets = new Insets(6, 0, 0, 0);
        panel.add(menuButton, c);

        panel.setPreferredSize(new Dimension(420, 330));
        return panel;
    }

    private JButton createButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(250, 46));
        return button;
    }
}