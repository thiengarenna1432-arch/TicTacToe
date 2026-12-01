package ArtificialIntelligence;

import TicTacToe.Board;

/**
 * Chọn một nước đi ngẫu nhiên trong trò chơi Tic Tac Toe.
 */
class Random {

    /**
     * Không thể tạo đối tượng trực tiếp từ lớp Random.
     */
    private Random () {}

    /**
     * Thực thi thuật toán.
     * @param board     bàn cờ Tic Tac Toe cần thực hiện nước đi.
     */
    static void run (Board board) {
        int[] moves = new int[board.getAvailableMoves().size()];// tạo 1 mảng số nguyên bằng số ô trống trên bàn cờ
        int index = 0;

        for (Integer item : board.getAvailableMoves()) {// duyệt qua từng nước đi hợp lệ
            moves[index++] = item;
        }

        int randomMove = moves[new java.util.Random().nextInt(moves.length)];
        board.move(randomMove);
    }

}