package TicTacToe;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;

import ArtificialIntelligence.*;

public class Window extends JFrame {

    private static final int WIDTH = 600;
    private static final int HEIGHT = 600;
    private static final int MARK_SIZE = 160;

    private Board board;
    private Panel panel;
    private BufferedImage imageBackground, imageX, imageO;

    private enum Mode {Player, AI}
    private Mode mode;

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
        this.mode = mode;
        board = new Board();
        loadCells();
        panel = createPanel();
        loadImages();
        setWindowProperties();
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
        setTitle("Lazo's Tic Tac Toe");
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
        cp.add(panel);
        panel.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        panel.addMouseListener(new MyMouseAdapter());
        return panel;
    }

    /**
     * Tải ảnh nền và hai ảnh ký hiệu X, O.
     */
    private void loadImages () {
        imageBackground = getImage("background");
        imageX = removePaperBackground(getImage("x"));
        imageO = removePaperBackground(getImage("o"));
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
                    s = board.getWinner() + " Wins!";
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

            if (board.isGameOver()) {
                board.reset();
                panel.repaint();
            } else {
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
                if (mode == Mode.AI && validMove && !board.isGameOver()) {
                    Algorithms.alphaBetaAdvanced(board);
                }
                panel.repaint();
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

    public static void main(String[] args) {

        if (args.length == 1) {
            System.out.println("Game Mode: Player vs. Player");
            SwingUtilities.invokeLater(() -> new Window(Mode.Player));
        } else {
            System.out.println("Game Mode: Player vs. AI");
            SwingUtilities.invokeLater(() -> new Window(Mode.AI));
        }

    }

}