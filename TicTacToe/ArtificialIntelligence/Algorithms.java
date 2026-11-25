package ArtificialIntelligence;

import TicTacToe.Board;

/**
 * Sử dụng nhiều thuật toán khác nhau để chơi Tic Tac Toe.
 */
public class Algorithms {

    /**
     * Không thể tạo đối tượng trực tiếp từ lớp Algorithms.
     */
    private Algorithms() {}

    /**
     * Thực hiện một nước đi ngẫu nhiên.
     * @param board     bàn cờ Tic Tac Toe cần thực hiện nước đi.
     */
    public static void random (Board board) {
        Random.run(board);
    }

    /**
     * Thực hiện nước đi bằng thuật toán MiniMax.
     * @param board     bàn cờ Tic Tac Toe cần thực hiện nước đi.
     */
    public static void miniMax (Board board) {
        MiniMax.run(board.getTurn(), board, Double.POSITIVE_INFINITY);
    }

    /**
     * Thực hiện nước đi bằng thuật toán MiniMax có giới hạn độ sâu tìm kiếm.
     * @param board     bàn cờ Tic Tac Toe cần thực hiện nước đi.
     * @param ply       độ sâu tìm kiếm tối đa.
     */
    public static void miniMax (Board board, int ply) {
        MiniMax.run(board.getTurn(), board, ply);
    }

    /**
     * Thực hiện nước đi bằng thuật toán cắt tỉa Alpha-Beta.
     * @param board     bàn cờ Tic Tac Toe cần thực hiện nước đi.
     */
    public static void alphaBetaPruning (Board board) {
        AlphaBetaPruning.run(board.getTurn(), board, Double.POSITIVE_INFINITY);
    }

    /**
     * Thực hiện nước đi bằng thuật toán cắt tỉa Alpha-Beta có giới hạn độ sâu tìm kiếm.
     * @param board     bàn cờ Tic Tac Toe cần thực hiện nước đi.
     * @param ply       độ sâu tìm kiếm tối đa.
     */
    public static void alphaBetaPruning (Board board, int ply) {
        AlphaBetaPruning.run(board.getTurn(), board, ply);
    }

    /**
     * Thực hiện nước đi bằng thuật toán cắt tỉa Alpha-Beta, đồng thời đưa độ sâu
     * vào hàm đánh giá.
     * @param board     bàn cờ Tic Tac Toe cần thực hiện nước đi.
     */
    public static void alphaBetaAdvanced (Board board) {
        AlphaBetaAdvanced.run(board.getTurn(), board, Double.POSITIVE_INFINITY);
    }

    /**
     * Thực hiện nước đi bằng thuật toán cắt tỉa Alpha-Beta, đồng thời đưa độ sâu
     * vào hàm đánh giá và giới hạn độ sâu tìm kiếm.
     * @param board     bàn cờ Tic Tac Toe cần thực hiện nước đi.
     * @param ply       độ sâu tìm kiếm tối đa.
     */
    public static void alphaBetaAdvanced (Board board, int ply) {
        AlphaBetaAdvanced.run(board.getTurn(), board, ply);
    }

}