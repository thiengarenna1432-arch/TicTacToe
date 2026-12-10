package TicTacToe;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

import javazoom.jl.player.Player;
import javazoom.jl.player.JavaSoundAudioDevice;
import javazoom.jl.decoder.JavaLayerException;

import ArtificialIntelligence.*;

public class Window extends JFrame {

    private static final int WIDTH = 600;
    private static final int HEIGHT = 600;
    private static final int MARK_SIZE = 160;

    private Board board;
    private Panel panel;
    private BufferedImage imageBackground, imageX, imageO;

    /** Hai bản nhạc nền được phát lần lượt và lặp lại từ đầu danh sách. */
    private static final String[] BACKGROUND_MUSIC_TRACKS = {
        "/Assets/sub_clair-game-music-628077.mp3",
        "/Assets/u_wf7ekyr6qb-ambiente-minecraft-455107.mp3"
    };

    private volatile boolean musicRunning;
    private volatile int musicVolumePercent = 20;
    private volatile Player currentMusicPlayer;
    private volatile VolumeAudioDevice currentMusicDevice;
    private Thread musicThread;

    /** Bộ phát MP3 có thể thay đổi âm lượng ngay khi nhạc đang chạy. */
    private static class VolumeAudioDevice extends JavaSoundAudioDevice {
        private volatile float volume = 0.5f;

        void setVolume(int percent) {
            volume = Math.max(0, Math.min(100, percent)) / 100.0f;
        }

        @Override
        protected void writeImpl(short[] samples, int offset, int length)
                throws JavaLayerException {
            float currentVolume = volume;
            if (currentVolume >= 0.999f) {
                super.writeImpl(samples, offset, length);
                return;
            }

            short[] adjustedSamples = new short[length];
            for (int i = 0; i < length; i++) {
                adjustedSamples[i] = (short) Math.round(samples[offset + i] * currentVolume);
            }
            super.writeImpl(adjustedSamples, 0, length);
        }
    }

    private enum Mode {Player, AI}
    private Mode mode;
    private String playerXName = "Player 1";
    private String playerOName = "Player 2";

    /** Các thuật toán dùng để lựa chọn nước đi cho máy tính. */
    private enum AIAlgorithm {
        RANDOM("Ngẫu nhiên"),
        MINIMAX("Minimax (độ sâu 2)"),
        ALPHA_BETA_PRUNING("Alpha-Beta"),
        ALPHA_BETA_ADVANCED("Alpha-Beta nâng cao");

        private final String displayName;

        AIAlgorithm (String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString () {
            return displayName;
        }
    }

    private JComboBox<AIAlgorithm> algorithmSelector;

    // Lịch sử chỉ được lưu trong bộ nhớ, không ghi ra tệp.
    private DefaultListModel<String> historyModel;
    private JLabel historyCountLabel;
    private JLabel playerVsPlayerSummary;
    private JLabel playerVsAiSummary;

    private int playerXWins;
    private int playerOWins;
    private int playerVsPlayerDraws;
    private int humanWins;
    private int aiWins;
    private int playerVsAiDraws;
    private boolean currentGameRecorded;

    /**
     * Lưu tọa độ tâm của từng ô tại đây.
     * Dùng để xác định người chơi đã nhấp vào ô nào.
     */
    private Point[] cells;

    /**
     * Khoảng cách tính từ tâm của một ô để được xem
     * là một lần nhấp chuột.
     */
    private static final int DISTANCE = 100;

    /**
     * Khởi tạo cửa sổ trò chơi.
     */
    private Window () {
        this(Mode.AI);
    }

    /**
     * Khởi tạo cửa sổ trò chơi.
     * @param mode      chế độ chơi (Người chơi với Người chơi hoặc Người chơi với Máy).
     */
    private Window (Mode mode) {
        this(new GameConfig(mode == Mode.AI, null, null));
    }

    /**
     * Khởi tạo cửa sổ trò chơi từ cấu hình do màn hình thiết lập cung cấp.
     */
    private Window (GameConfig config) {
        this.mode = config.isAiMode() ? Mode.AI : Mode.Player;
        this.playerXName = config.getPlayerXName();
        this.playerOName = config.getPlayerOName();
        board = new Board();
        loadCells();
        panel = createPanel();
        loadImages();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                stopBackgroundMusic();
            }
        });

        setWindowProperties();
        startBackgroundMusic();
    }

    /**
     * Phát hai bản nhạc nền nối tiếp nhau trên một luồng riêng để không làm treo giao diện.
     * JLayer giải mã MP3; khi bài hiện tại kết thúc, bài tiếp theo sẽ tự động phát.
     */
    private void startBackgroundMusic() {
        if (musicThread != null && musicThread.isAlive()) {
            return;
        }

        musicRunning = true;
        musicThread = new Thread(() -> {
            int trackIndex = 0;

            while (musicRunning) {
                String trackPath = BACKGROUND_MUSIC_TRACKS[trackIndex];

                try (InputStream stream = Window.class.getResourceAsStream(trackPath)) {
                    if (stream == null) {
                        throw new IOException("Không tìm thấy tệp nhạc: " + trackPath);
                    }

                    VolumeAudioDevice audioDevice = new VolumeAudioDevice();
                    audioDevice.setVolume(musicVolumePercent);
                    currentMusicDevice = audioDevice;

                    Player player = new Player(new BufferedInputStream(stream), audioDevice);
                    currentMusicPlayer = player;

                    if (musicRunning) {
                        player.play();
                    } else {
                        player.close();
                    }
                } catch (Exception ex) {
                    if (musicRunning) {
                        System.err.println("Không thể phát nhạc nền (" + trackPath + "): "
                                + ex.getMessage());
                    }
                    break;
                } finally {
                    currentMusicPlayer = null;
                    currentMusicDevice = null;
                }

                if (musicRunning) {
                    trackIndex = (trackIndex + 1) % BACKGROUND_MUSIC_TRACKS.length;
                }
            }
        }, "TicTacToe-Background-Music");

        musicThread.setDaemon(true);
        musicThread.start();
    }

    /** Dừng nhạc nền khi cửa sổ trò chơi đóng lại. */
    private void stopBackgroundMusic() {
        musicRunning = false;

        Player player = currentMusicPlayer;
        if (player != null) {
            player.close();
        }

        if (musicThread != null) {
            musicThread.interrupt();
        }
    }

    /**
     * Tải tọa độ tâm của từng ô trên bàn cờ.
     */
    private void loadCells () {
        cells = new Point[9];

        cells[0] = new Point(109, 109);
        cells[1] = new Point(299, 109);
        cells[2] = new Point(489, 109);
        cells[3] = new Point(109, 299);
        cells[4] = new Point(299, 299);
        cells[5] = new Point(489, 299);
        cells[6] = new Point(109, 489);
        cells[7] = new Point(299, 489);
        cells[8] = new Point(489, 489);
    }

    /**
     * Thiết lập kích thước, tiêu đề, trạng thái hiển thị và các thuộc tính khác của cửa sổ.
     */
    private void setWindowProperties () {
        setResizable(false);
        pack();
        setTitle(playerXName + " (X) vs " + playerOName + " (O) - Tic Tac Toe");
        setIconImage(getApplicationIcon());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    /**
     * Tạo vùng vẽ (panel) dùng để hiển thị bàn cờ Tic Tac Toe lên màn hình.
     * @return      panel có kích thước đã chỉ định và bộ lắng nghe sự kiện chuột.
     */
    private Panel createPanel () {
        Panel panel = new Panel();
        Container cp = getContentPane();

        JPanel northPanel = new JPanel(new BorderLayout());
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        controlPanel.add(new JLabel("Thuật toán AI:"));
        algorithmSelector = new JComboBox<>(AIAlgorithm.values());
        // Giữ nguyên thuật toán đang được dự án sử dụng trước khi thêm menu.
        algorithmSelector.setSelectedItem(AIAlgorithm.MINIMAX);
        algorithmSelector.setEnabled(mode == Mode.AI);
        controlPanel.add(algorithmSelector);
        controlPanel.setVisible(mode == Mode.AI);

        // Thanh điều chỉnh âm lượng luôn hiển thị ở cả hai chế độ chơi.
        JPanel musicVolumePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        musicVolumePanel.add(new JLabel("Âm lượng nhạc:"));

        JSlider musicVolumeSlider = new JSlider(0, 100, musicVolumePercent);
        musicVolumeSlider.setPreferredSize(new Dimension(130, 24));
        musicVolumeSlider.setToolTipText("0 = tắt tiếng, 100 = âm lượng tối đa");

        JLabel musicVolumeLabel = new JLabel(musicVolumePercent + "%");
        musicVolumeLabel.setPreferredSize(new Dimension(38, 24));

        musicVolumeSlider.addChangeListener(event -> {
            musicVolumePercent = musicVolumeSlider.getValue();
            musicVolumeLabel.setText(musicVolumePercent + "%");

            VolumeAudioDevice audioDevice = currentMusicDevice;
            if (audioDevice != null) {
                audioDevice.setVolume(musicVolumePercent);
            }
        });

        musicVolumePanel.add(musicVolumeSlider);
        musicVolumePanel.add(musicVolumeLabel);
        northPanel.add(controlPanel, BorderLayout.WEST);
        northPanel.add(musicVolumePanel, BorderLayout.EAST);

        JPanel gameContentPanel = new JPanel(new BorderLayout(12, 0));
        gameContentPanel.add(panel, BorderLayout.CENTER);
        gameContentPanel.add(createHistoryPanel(), BorderLayout.EAST);

        cp.add(northPanel, BorderLayout.NORTH);
        cp.add(gameContentPanel, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        panel.addMouseListener(new MyMouseAdapter());
        return panel;
    }

    /** Tạo bảng lịch sử ván đấu ở bên phải bàn cờ. */
    private JPanel createHistoryPanel () {
        JPanel historyPanel = new JPanel(new BorderLayout(8, 8));
        historyPanel.setBorder(BorderFactory.createTitledBorder("Lịch sử trận đấu"));
        historyPanel.setPreferredSize(new Dimension(290, HEIGHT));

        historyCountLabel = new JLabel("Tổng số trận: 0");
        playerVsPlayerSummary = new JLabel(
                "<html><b>Người vs Người</b><br>X thắng: 0 | O thắng: 0 | Hòa: 0</html>");
        playerVsAiSummary = new JLabel(
                "<html><b>Người vs Máy</b><br>Bạn thắng: 0 | Máy thắng: 0 | Hòa: 0</html>");

        JPanel summaryPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        summaryPanel.add(historyCountLabel);
        summaryPanel.add(playerVsPlayerSummary);
        summaryPanel.add(playerVsAiSummary);

        historyModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyModel);
        historyList.setFont(new Font("SansSerif", Font.PLAIN, 12));
        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyList.setFixedCellHeight(48);
        JScrollPane historyScrollPane = new JScrollPane(historyList);
        historyScrollPane.setBorder(BorderFactory.createTitledBorder("Các ván đã kết thúc"));

        JLabel sessionNotice = new JLabel(
                "Lịch sử chỉ lưu trong phiên hiện tại.");
        sessionNotice.setFont(new Font("SansSerif", Font.ITALIC, 11));

        historyPanel.add(summaryPanel, BorderLayout.NORTH);
        historyPanel.add(historyScrollPane, BorderLayout.CENTER);
        historyPanel.add(sessionNotice, BorderLayout.SOUTH);
        return historyPanel;
    }

    /** Cập nhật số trận thắng, thua và hòa cho từng chế độ. */
    private void updateHistorySummary () {
        historyCountLabel.setText("Tổng số trận: " + historyModel.getSize());
        playerVsPlayerSummary.setText(
                "<html><b>Người vs Người</b><br>X thắng: " + playerXWins
                + " | O thắng: " + playerOWins
                + " | Hòa: " + playerVsPlayerDraws + "</html>");
        playerVsAiSummary.setText(
                "<html><b>Người vs Máy</b><br>Bạn thắng: " + humanWins
                + " | Máy thắng: " + aiWins
                + " | Hòa: " + playerVsAiDraws + "</html>");
    }

    /**
     * Ghi nhận kết quả đúng một lần khi một ván đấu kết thúc.
     * Lịch sử chỉ tồn tại trong bộ nhớ và tự mất khi đóng chương trình.
     */
    private void recordGameResult () {
        if (!board.isGameOver() || currentGameRecorded) {
            return;
        }

        currentGameRecorded = true;
        Board.State winner = board.getWinner();
        String gameMode;
        String result;

        if (mode == Mode.Player) {
            gameMode = "Player vs. Player";
            if (winner == Board.State.X) {
                playerXWins++;
                result = playerXName + " chiến thắng (X)";
            } else if (winner == Board.State.O) {
                playerOWins++;
                result = playerOName + " chiến thắng (O)";
            } else {
                playerVsPlayerDraws++;
                result = "Hai người hòa";
            }
        } else {
            gameMode = "Player vs. AI";
            if (winner == Board.State.X) {
                humanWins++;
                result = playerXName + " chiến thắng (X)";
            } else if (winner == Board.State.O) {
                aiWins++;
                result = playerOName + " chiến thắng (O)";
            } else {
                playerVsAiDraws++;
                result = "Bạn và máy hòa";
            }
        }

        String time = new java.text.SimpleDateFormat("HH:mm:ss")
                .format(new java.util.Date());
        int matchNumber = historyModel.getSize() + 1;
        historyModel.add(0, "<html><b>#" + matchNumber + " - " + time
                + "</b><br>" + gameMode + "<br>" + result + "</html>");
        updateHistorySummary();
    }

    /** Hiển thị kết quả bằng hộp thoại sau khi đã ghi nhận trận đấu. */
    private void showResultForm() {
        Board.State winner = board.getWinner();
        String resultTitle;
        String resultMessage;

        if (winner == Board.State.Blank) {
            resultTitle = "HÒA!";
            resultMessage = playerXName + " và " + playerOName + " đã hòa.";
        } else {
            String winnerName = winner == Board.State.X ? playerXName : playerOName;
            resultTitle = winnerName + " THẮNG!";
            resultMessage = "Người chiến thắng: " + winnerName + " (" + winner + ")";
        }

        Object[] options = {"CHƠI LẠI", "VỀ MENU CHÍNH"};
        int choice = JOptionPane.showOptionDialog(
                this,
                resultTitle + "\n" + resultMessage,
                "Kết quả trận đấu",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 0) {
            restartGame();
        } else {
            // Chọn Về menu hoặc đóng hộp thoại đều kết thúc phiên chơi hiện tại.
            returnToMainMenu();
        }
    }

    /** Bắt đầu ván mới trên cùng Window để giữ nguyên lịch sử và thống kê. */
    private void restartGame() {
        board.reset();
        currentGameRecorded = false;
        setVisible(true);
        panel.repaint();
    }

    /** Đóng phiên chơi hiện tại và quay về menu chính. */
    private void returnToMainMenu() {
        stopBackgroundMusic();
        dispose();
        new MainMenu();
    }

    /**
     * Tải ảnh nền và hai ảnh ký hiệu X, O.
     */
    private void loadImages () {
        imageBackground = getImage("background");
        imageX = removePaperBackground(getImage("x"));
        imageO = removePaperBackground(getImage("o"));
    }

    /** Tải biểu tượng ứng dụng PNG được lưu dạng Base64 trong Assets. */
    private static Image getApplicationIcon() {
        String resource = "/Assets/icon.png.b64";
        try (InputStream stream = Window.class.getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IOException("Không tìm thấy biểu tượng: " + resource);
            }
            String encoded = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.US_ASCII);
            byte[] imageBytes = Base64.getDecoder().decode(encoded);
            BufferedImage icon = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (icon == null) {
                throw new IOException("Tệp biểu tượng không phải PNG hợp lệ.");
            }
            return icon;
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Không thể tải biểu tượng ứng dụng: " + ex.getMessage());
            return null;
        }
    }

    /**
     * Phương thức hỗ trợ lấy ảnh từ thư mục Assets.
     * @param name      tên ảnh, không bao gồm phần mở rộng của tệp.
     * @return          ảnh đã được tải.
     */
    private static BufferedImage getImage (String name) {
        String resource = "/Assets/" + name + ".png";

        try {
            java.net.URL imageUrl = Window.class.getResource(resource);
            if (imageUrl == null) {
                throw new RuntimeException("Image resource not found: " + resource);
            }

            BufferedImage image = ImageIO.read(imageUrl);
            if (image == null) {
                throw new RuntimeException("Unsupported image format: " + resource);
            }
            return image;
        } catch (IOException ex) {
            throw new RuntimeException("Image could not be loaded: " + resource, ex);
        }
    }

    /**
     * Loại bỏ nền giấy gần màu trắng khỏi hai ảnh X và O được vẽ bằng nét cọ.
     * Các nét cọ có màu sắc rõ rệt, trong khi nền giấy có độ bão hòa màu rất thấp.
     * @param source    ảnh gốc.
     * @return          ảnh định dạng ARGB trong đó phần nền giấy đã được làm trong suốt.
     */
    private static BufferedImage removePaperBackground (BufferedImage source) {
        BufferedImage result = new BufferedImage(
                source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int pixel = source.getRGB(x, y);
                int originalAlpha = (pixel >>> 24) & 0xff;
                int red = (pixel >>> 16) & 0xff;
                int green = (pixel >>> 8) & 0xff;
                int blue = pixel & 0xff;

                int max = Math.max(red, Math.max(green, blue));
                int min = Math.min(red, Math.min(green, blue));
                int chroma = max - min;

                // Nền giấy màu trắng hoặc xám trung tính hầu như không có độ chênh lệch giữa các kênh màu.
                double alpha = Math.max(0.0, Math.min(1.0, (chroma - 5.0) / 53.0));
                alpha *= originalAlpha / 255.0;

                if (alpha < 0.035) {
                    result.setRGB(x, y, 0);
                    continue;
                }

                // Khử ánh trắng của giấy ở các cạnh nét cọ bán trong suốt.
                red = unblendPaper(red, alpha);
                green = unblendPaper(green, alpha);
                blue = unblendPaper(blue, alpha);

                int a = (int) Math.round(alpha * 255.0);
                int argb = (a << 24) | (red << 16) | (green << 8) | blue;
                result.setRGB(x, y, argb);
            }
        }

        return result;
    }

    private static int unblendPaper (int channel, double alpha) {
        double color = (channel - (1.0 - alpha) * 250.0) / alpha;
        return (int) Math.max(0, Math.min(255, Math.round(color)));
    }

    /**
     * Dùng để vẽ trò chơi Tic Tac Toe lên màn hình.
     */
    private class Panel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintTicTacToe((Graphics2D) g);
        }

        /**
         * Phương thức vẽ chính, chịu trách nhiệm vẽ toàn bộ giao diện.
         * @param g     đối tượng Graphics dùng để thực hiện việc vẽ.
         */
        private void paintTicTacToe (Graphics2D g) {
            setProperties(g);
            paintBoard(g);
            paintWinner(g);
        }

        /**
         * Thiết lập các tùy chọn kết xuất hình ảnh cho đối tượng Graphics.
         * @param g     đối tượng Graphics cần thiết lập các tùy chọn kết xuất.
         */
        private void setProperties (Graphics2D g) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(imageBackground, 0, 0, getWidth(), getHeight(), null);

            // Lần đầu tiên vẽ một chuỗi văn bản, chương trình thường bị chậm.
            // Vẽ một chuỗi đơn giản ngay từ đầu để nạp phông chữ trước.
            // Chấp nhận chậm lúc khởi động còn hơn bị chậm giữa ván chơi.
            g.drawString("", 0, 0);
        }

        /**
         * Vẽ ảnh nền cùng các ký hiệu X và O lên bàn cờ.
         * @param g     đối tượng Graphics dùng để thực hiện việc vẽ.
         */
        private void paintBoard (Graphics2D g) {
            Board.State[][] boardArray = board.toArray();

            for (int y = 0; y < 3; y++) {
                for (int x = 0; x < 3; x++) {
                    int index = y * 3 + x;
                    int drawX = cells[index].x - MARK_SIZE / 2;
                    int drawY = cells[index].y - MARK_SIZE / 2;

                    if (boardArray[y][x] == Board.State.X) {
                        g.drawImage(imageX, drawX, drawY, MARK_SIZE, MARK_SIZE, null);
                    } else if (boardArray[y][x] == Board.State.O) {
                        g.drawImage(imageO, drawX, drawY, MARK_SIZE, MARK_SIZE, null);
                    }
                }
            }
        }

        /**
         * Hiển thị thông tin người chiến thắng lên màn hình.
         * @param g     đối tượng Graphics dùng để thực hiện việc vẽ.
         */
        private void paintWinner (Graphics2D g) {
            if (board.isGameOver()) {
                g.setColor(new Color(255, 255, 255));
                g.setFont(new Font("TimesRoman", Font.PLAIN, 50));

                String s;

                if (board.getWinner() == Board.State.Blank) {
                    s = "Draw";
                } else {
                    s = (board.getWinner() == Board.State.X ? playerXName : playerOName)
                            + " Wins!";
                }

                g.drawString(s, 300 - getFontMetrics(g.getFont()).stringWidth(s)/2, 315);

            }
        }
    }

    /**
     * Dùng để phát hiện thao tác nhấp chuột.
     */
    private class MyMouseAdapter extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            super.mouseClicked(e);

            if (!board.isGameOver()) {
                playMove(e);
            }

        }

        /**
         * Thực hiện nước đi tại vị trí người chơi nhấp chuột, nếu nước đi hợp lệ.
         * @param e     sự kiện chuột do người dùng thực hiện.
         */
        private void playMove (MouseEvent e) {
            int move = getMove(e.getPoint());

            if (!board.isGameOver() && move != -1) {
                boolean validMove = board.move(move);
                if (validMove) {
                    SoundEffects.play("Pen Clicks.M.wav", 300);
                }

                if (mode == Mode.AI && validMove && !board.isGameOver()) {
                    playAIMove();
                }

                // Ghi lịch sử đúng một lần rồi chuyển sang màn hình kết quả.
                if (board.isGameOver()) {
                    recordGameResult();
                    showResultForm();
                }
                panel.repaint();
            }
        }

        /** Thực hiện nước đi bằng thuật toán AI đang được chọn trên giao diện. */
        private void playAIMove () {
            AIAlgorithm selected = (AIAlgorithm) algorithmSelector.getSelectedItem();

            if (selected == null) {
                selected = AIAlgorithm.MINIMAX;
            }

            switch (selected) {
                case RANDOM:
                    Algorithms.random(board);
                    break;
                case MINIMAX:
                    Algorithms.miniMax(board, 2);
                    break;
                case ALPHA_BETA_PRUNING:
                    Algorithms.alphaBetaPruning(board);
                    break;
                case ALPHA_BETA_ADVANCED:
                    Algorithms.alphaBetaAdvanced(board);
                    break;
                default:
                    Algorithms.miniMax(board, 2);
                    break;
            }

        }

        /**
         * Chuyển vị trí nhấp chuột thành chỉ số của một ô trên bàn cờ.
         * @param point     tọa độ vị trí người chơi nhấp chuột.
         * @return          chỉ số ô trên bàn cờ Tic Tac Toe (trả về -1 nếu vị trí nhấp không hợp lệ).
         */
        private int getMove (Point point) {
            for (int i = 0; i < cells.length; i++) {
                if (distance(cells[i], point) <= DISTANCE) {
                    return i;
                }
            }
            return -1;
        }

        /**
         * Tính khoảng cách giữa hai điểm. Dùng để xác định người chơi có nhấp
         * vào một ô để thực hiện nước đi hay không.
         * @param p1    điểm thứ nhất (tọa độ tâm dự kiến của ô).
         * @param p2    điểm thứ hai (tọa độ vị trí nhấp chuột).
         * @return      khoảng cách giữa hai điểm.
         */
        private double distance (Point p1, Point p2) {
            double xDiff = p1.getX() - p2.getX();
            double yDiff = p1.getY() - p2.getY();

            double xDiffSquared = xDiff*xDiff;
            double yDiffSquared = yDiff*yDiff;

            return Math.sqrt(xDiffSquared+yDiffSquared);
        }
    }

    /** Mở chế độ hai người chơi với cấu hình tên đã thiết lập. */
    static void openPlayerGame(GameConfig config) {
        new Window(config);
    }

    /** Mở chế độ người chơi đấu với máy với cấu hình tên đã thiết lập. */
    static void openAIGame(GameConfig config) {
        new Window(config);
    }

    /** Giữ lại điểm vào cũ để tương thích với cách mở cửa sổ mặc định. */
    static void openPlayerGame() {
        new Window(Mode.Player);
    }

    /** Giữ lại điểm vào cũ để tương thích với cách mở cửa sổ mặc định. */
    static void openAIGame() {
        new Window(Mode.AI);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu());
    }

}