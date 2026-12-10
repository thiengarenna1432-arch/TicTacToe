package TicTacToe;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** Màn hình thiết lập tên cho chế độ người chơi đấu với máy. */
public class AISetup extends JFrame {
    private static final Color ACCENT = new Color(76, 175, 140);
    private final JTextField playerField = new JTextField(18);

    public AISetup() {
        setTitle("Tic Tac Toe - Chơi với máy");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        JPanel setupPanel = createSetupPanel();
        setupPanel.setFocusable(true);
        setContentPane(setupPanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        SwingUtilities.invokeLater(setupPanel::requestFocusInWindow);
    }

    private JPanel createSetupPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(24, 28, 40));
        panel.setBorder(BorderFactory.createEmptyBorder(38, 42, 38, 42));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("THIẾT LẬP TRẬN ĐẤU", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(Color.WHITE);
        c.gridy = 0;
        c.insets = new Insets(0, 0, 8, 0);
        panel.add(title, c);

        JLabel subtitle = new JLabel("Bạn có thể nhập tên hoặc để trống", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(185, 194, 210));
        c.gridy = 1;
        c.insets = new Insets(0, 0, 24, 0);
        panel.add(subtitle, c);

        JLabel playerLabel = new JLabel("Tên người chơi (X)");
        playerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        playerLabel.setForeground(Color.WHITE);
        c.gridy = 2;
        c.insets = new Insets(8, 0, 4, 0);
        panel.add(playerLabel, c);

        playerField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        playerField.setPreferredSize(new Dimension(280, 36));
        playerField.setToolTipText("Để trống để sử dụng tên mặc định");
        installPlaceholder(playerField, "Player");
        c.gridy = 3;
        c.insets = new Insets(0, 0, 8, 0);
        panel.add(playerField, c);

        JLabel opponent = new JLabel("Đối thủ: Computer (O)", SwingConstants.CENTER);
        opponent.setFont(new Font("SansSerif", Font.PLAIN, 14));
        opponent.setForeground(new Color(185, 194, 210));
        c.gridy = 4;
        c.insets = new Insets(8, 0, 18, 0);
        panel.add(opponent, c);

        JButton startButton = createButton("BẮT ĐẦU", ACCENT);
        startButton.addActionListener(event -> {
            GameConfig config = new GameConfig(true, getFieldValue(playerField), null);
            dispose();
            Window.openAIGame(config);
        });
        c.gridy = 5;
        c.insets = new Insets(8, 0, 6, 0);
        panel.add(startButton, c);

        JButton backButton = createButton("QUAY LẠI", new Color(55, 63, 80));
        backButton.addActionListener(event -> {
            dispose();
            new ModeSelection();
        });
        c.gridy = 6;
        c.insets = new Insets(6, 0, 0, 0);
        panel.add(backButton, c);

        panel.setPreferredSize(new Dimension(420, 410));
        return panel;
    }

    private String getFieldValue(JTextField field) {
        return Boolean.TRUE.equals(field.getClientProperty("placeholder")) ? "" : field.getText();
    }

    private void installPlaceholder(JTextField field, String placeholder) {
        Color normalColor = field.getForeground();
        Color placeholderColor = new Color(145, 153, 168);
        field.setText(placeholder);
        field.setForeground(placeholderColor);
        field.putClientProperty("placeholder", Boolean.TRUE);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                if (Boolean.TRUE.equals(field.getClientProperty("placeholder"))) {
                    field.setText("");
                    field.setForeground(normalColor);
                    field.putClientProperty("placeholder", Boolean.FALSE);
                }
            }

            @Override
            public void focusLost(FocusEvent event) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(placeholderColor);
                    field.putClientProperty("placeholder", Boolean.TRUE);
                }
            }
        });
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