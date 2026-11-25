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
        int[] moves = new int[board.getAvailableMoves().size()];
        int index = 0;

        for (Integer item : board.getAvailableMoves()) {
            moves[index++] = item;
        }

        int randomMove = moves[new java.util.Random().nextInt(moves.length)];
        board.move(randomMove);
    }

}