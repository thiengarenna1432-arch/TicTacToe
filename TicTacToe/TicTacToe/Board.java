package TicTacToe;

import java.util.HashSet;

/**
 * Đại diện cho bàn cờ Tic Tac Toe.
 */
public class Board {

    static final int BOARD_WIDTH = 3;

    public enum State {Blank, X, O}
    private State[][] board; // Mảng 2 chiều dùng để lưu trạng thái từng ô
    private State playersTurn;// lưu trạng thái hiện tại sau khi đáng xong lượt sẽ chuyển
    private State winner; // lưu người chiến thắng
    private HashSet<Integer> movesAvailable; // lập danh sách để lưu các ô còn trống kiểu integer
    	// VD: {0, 1, 2, 3, 4, 5, 6, 7, 8}
    	//nếu X hoặc O đánh vào ô số 4
    	// {0, 1, 2, 3, 5, 6, 7, 8}
    private int moveCount;// đếm tổng nước đi đã thực hiện VD:X đánh lần 1 → moveCount = 1. O đánh lần 2 → moveCount = 2.
    private boolean gameOver;//xác định trò chơi đã kết thúc hay chưa false chưa kết thúc, true trò chơi đã kết thúc

    /**
     *Hàm Khởi tạo bàn cờ Tic Tac Toe.
     */
    Board() {
        board = new State[BOARD_WIDTH][BOARD_WIDTH];// tạo mảng bàn cờ 3x3
        movesAvailable = new HashSet<>();// tạo HashSet để lưu ô còn trống
        reset();//khởi tạo trạng thái ban đầu
    }

    /**
     * Đặt tất cả các ô về trạng thái trống và nạp danh sách nước đi còn hợp lệ
     * (ở đầu ván chơi, tất cả các nước đi đều hợp lệ).
     */
    private void initialize () {
        for (int row = 0; row < BOARD_WIDTH; row++) {// đi qua các dòng và các cột
            for (int col = 0; col < BOARD_WIDTH; col++) {
                board[row][col] = State.Blank;// đặt tất cả các cột dòng thành Blank
            }
        }

        movesAvailable.clear(); //đặt lại danh sách nước đã đi, lúc này danh sách {}

        for (int i = 0; i < BOARD_WIDTH*BOARD_WIDTH; i++) {
            movesAvailable.add(i); //thêm vào danh sách các nước đi hợp lệ {0, 1, 2, 3, 5, 6, 7, 8}
        }
    }

    /**
     * Khởi động lại trò chơi với một bàn cờ trống mới.
     */
    void reset () {
        moveCount = 0;
        gameOver = false;
        playersTurn = State.X;
        winner = State.Blank;
        initialize();
    }

    /**
     * Đặt X hoặc O vào ô có chỉ số được chỉ định, tùy theo lượt của người chơi.
     * @param index     vị trí trên bàn cờ (ví dụ: chỉ số 4 tương ứng vị trí (0, 1)).
     * @return          true nếu ô đó chưa được đánh trước đó.
     */
    public boolean move (int index) {// cho phép đánh cờ bằng cách đánh số Console.java
        return move(index% BOARD_WIDTH, index/ BOARD_WIDTH);
    }

    /**
     * Đặt X hoặc O tại tọa độ được chỉ định, tùy theo lượt của người chơi.
     * @param x         tọa độ x của vị trí.
     * @param y         tọa độ y của vị trí.
     * @return          true nếu ô đó chưa được đánh trước đó.
     */
    private boolean move (int x, int y) {// đưa vào vị trí người chơi chọn

        if (gameOver) {// kiểm tra xem trò chơi đã kết thúc chưa
            throw new IllegalStateException("TicTacToe is over. No moves can be played.");
        }//throw new IllegalStateException phát sinh ngoại lệ khi thao tác không hợp lệ

        if (board[y][x] == State.Blank) {
            board[y][x] = playersTurn;// nếu ô được chọn là rỗng gán trạng thái cho ô đó
        } else {
            return false;
        }

        moveCount++;
        movesAvailable.remove(y * BOARD_WIDTH + x);

        // Ván chơi kết thúc với kết quả hòa.
        if (moveCount == BOARD_WIDTH * BOARD_WIDTH) {
            winner = State.Blank;
            gameOver = true;
        }

        // Kiểm tra người chiến thắng.
        checkRow(y);
        checkColumn(x);
        checkDiagonalFromTopLeft(x, y);
        checkDiagonalFromTopRight(x, y);

        playersTurn = (playersTurn == State.X) ? State.O : State.X;
        return true;
    }

    /**
     * Kiểm tra trò chơi đã kết thúc hay chưa (đã có người thắng hoặc ván đấu hòa).
     * @return          true nếu trò chơi đã kết thúc.
     */
    public boolean isGameOver () {
        return gameOver;
    }

    /**
     * Lấy bản sao của mảng biểu diễn bàn cờ.
     * @return          mảng biểu diễn bàn cờ.
     */
    State[][] toArray () {
        return board.clone();
    }

    /**
     * Kiểm tra xem hiện tại đến lượt người chơi nào.
     * @return          người chơi đang có lượt.
     */
    public State getTurn () {
        return playersTurn;
    }

    /**
     * Kiểm tra người chơi nào đã chiến thắng.
     * @return          người chiến thắng (hoặc Blank nếu ván đấu hòa).
     */
    public State getWinner () {
        if (!gameOver) {
            throw new IllegalStateException("TicTacToe is not over yet.");
        }
        return winner;
    }

    /**
     * Lấy chỉ số của tất cả các ô còn trống trên bàn cờ.
     * @return          tập hợp các ô còn trống.
     */
    public HashSet<Integer> getAvailableMoves () {
        return movesAvailable;
    }

    /**
     * Kiểm tra hàng được chỉ định xem có người chiến thắng hay không.
     * @param row       hàng cần kiểm tra.
     */
    private void checkRow (int row) {
        for (int i = 1; i < BOARD_WIDTH; i++) {
            if (board[row][i] != board[row][i-1]) {
                break;
            }
            if (i == BOARD_WIDTH -1) {
                winner = playersTurn;
                gameOver = true;
            }
        }
    }

    /**
     * Kiểm tra cột được chỉ định xem có người chiến thắng hay không.
     * @param column    cột cần kiểm tra.
     */
    private void checkColumn (int column) {
        for (int i = 1; i < BOARD_WIDTH; i++) {
            if (board[i][column] != board[i-1][column]) {
                break;
            }
            if (i == BOARD_WIDTH -1) {
                winner = playersTurn;
                gameOver = true;
            }
        }
    }

    /**
     * Kiểm tra đường chéo từ góc trên bên trái xem có người chiến thắng hay không.
     * @param x         tọa độ x của nước đi vừa được thực hiện.
     * @param y         tọa độ y của nước đi vừa được thực hiện.
     */
    private void checkDiagonalFromTopLeft (int x, int y) {
        if (x == y) {
            for (int i = 1; i < BOARD_WIDTH; i++) {
                if (board[i][i] != board[i-1][i-1]) {
                    break;
                }
                if (i == BOARD_WIDTH -1) {
                    winner = playersTurn;
                    gameOver = true;
                }
            }
        }
    }

    /**
     * Kiểm tra đường chéo từ góc trên bên phải xem có người chiến thắng hay không.
     * @param x     tọa độ x của nước đi vừa được thực hiện.
     * @param y     tọa độ y của nước đi vừa được thực hiện.
     */
    private void checkDiagonalFromTopRight (int x, int y) {
        if (BOARD_WIDTH -1-x == y) {
            for (int i = 1; i < BOARD_WIDTH; i++) {
                if (board[BOARD_WIDTH -1-i][i] != board[BOARD_WIDTH -i][i-1]) {
                    break;
                }
                if (i == BOARD_WIDTH -1) {
                    winner = playersTurn;
                    gameOver = true;
                }
            }
        }
    }

    /**
     * Tạo một bản sao sâu của bàn cờ Tic Tac Toe.
     * @return      bản sao có dữ liệu độc lập nhưng giống hệt bàn cờ hiện tại.
     */
    public Board getDeepCopy () {
        Board board             = new Board();

        for (int i = 0; i < board.board.length; i++) {
            board.board[i] = this.board[i].clone();
        }

        board.playersTurn       = this.playersTurn;
        board.winner            = this.winner;
        board.movesAvailable    = new HashSet<>();
        board.movesAvailable.addAll(this.movesAvailable);
        board.moveCount         = this.moveCount;
        board.gameOver          = this.gameOver;
        return board;
    }

    @Override
    public String toString () {
        StringBuilder sb = new StringBuilder();

        for (int y = 0; y < BOARD_WIDTH; y++) {
            for (int x = 0; x < BOARD_WIDTH; x++) {

                if (board[y][x] == State.Blank) {
                    sb.append("-");
                } else {
                    sb.append(board[y][x].name());
                }
                sb.append(" ");

            }
            if (y != BOARD_WIDTH -1) {
                sb.append("\n");
            }
        }

        return new String(sb);
    }

}