package ArtificialIntelligence;

import TicTacToe.Board;

/**
 * Sử dụng thuật toán cắt tỉa Alpha-Beta để chọn nước đi trong trò chơi Tic Tac Toe.
 */
class AlphaBetaPruning {

    private static double maxPly;

    /**
     * Không thể tạo đối tượng trực tiếp từ lớp AlphaBetaPruning.
     */
    private AlphaBetaPruning () {}

    /**
     * Thực thi thuật toán.
     * @param player        ký hiệu người chơi mà AI sẽ đại diện.
     * @param board         bàn cờ Tic Tac Toe cần thực hiện nước đi.
     * @param maxPly        độ sâu tìm kiếm tối đa.
     */
    static void run (Board.State player, Board board, double maxPly) {
        if (maxPly < 1) {
            throw new IllegalArgumentException("Maximum depth must be greater than 0.");
        }

        AlphaBetaPruning.maxPly = maxPly;
        alphaBetaPruning(player, board, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, 0);
    }

    /**
     * Phần xử lý cốt lõi của thuật toán.
     * @param player        ký hiệu người chơi mà AI sẽ đại diện.
     * @param board         bàn cờ Tic Tac Toe cần thực hiện nước đi.
     * @param alpha         giá trị alpha, dùng để lưu cận dưới tốt nhất hiện tại.
     * @param beta          giá trị beta, dùng để lưu cận trên tốt nhất hiện tại.
     * @param currentPly    độ sâu tìm kiếm hiện tại.
     * @return              điểm đánh giá của trạng thái bàn cờ.
     */
    private static int alphaBetaPruning (Board.State player, Board board, double alpha, double beta, int currentPly) {
        if (currentPly++ == maxPly || board.isGameOver()) {
            return score(player, board);
        }

        if (board.getTurn() == player) {
            return getMax(player, board, alpha, beta, currentPly);
        } else {
            return getMin(player, board, alpha, beta, currentPly);
        }
    }

    /**
     * Thực hiện nước đi có điểm đánh giá cao nhất.
     * @param player        ký hiệu người chơi mà AI sẽ đại diện.
     * @param board         bàn cờ Tic Tac Toe cần thực hiện nước đi.
     * @param alpha         giá trị alpha, dùng để lưu cận dưới tốt nhất hiện tại.
     * @param beta          giá trị beta, dùng để lưu cận trên tốt nhất hiện tại.
     * @param currentPly    độ sâu tìm kiếm hiện tại.
     * @return              điểm đánh giá của trạng thái bàn cờ.
     */
    private static int getMax (Board.State player, Board board, double alpha, double beta, int currentPly) {
        int indexOfBestMove = -1;

        for (Integer theMove : board.getAvailableMoves()) {

            Board modifiedBoard = board.getDeepCopy();
            modifiedBoard.move(theMove);
            int score = alphaBetaPruning(player, modifiedBoard, alpha, beta, currentPly);

            if (score > alpha) {
                alpha = score;
                indexOfBestMove = theMove;
            }

            // Thực hiện cắt tỉa nhánh tìm kiếm.
            if (alpha >= beta) {
                break;
            }
        }

        if (indexOfBestMove != -1) {
            board.move(indexOfBestMove);
        }
        return (int)alpha;
    }

    /**
     * Thực hiện nước đi có điểm đánh giá thấp nhất.
     * @param player        ký hiệu người chơi mà AI sẽ đại diện.
     * @param board         bàn cờ Tic Tac Toe cần thực hiện nước đi.
     * @param alpha         giá trị alpha, dùng để lưu cận dưới tốt nhất hiện tại.
     * @param beta          giá trị beta, dùng để lưu cận trên tốt nhất hiện tại.
     * @param currentPly    độ sâu tìm kiếm hiện tại.
     * @return              điểm đánh giá của trạng thái bàn cờ.
     */
    private static int getMin (Board.State player, Board board, double alpha, double beta, int currentPly) {
        int indexOfBestMove = -1;

        for (Integer theMove : board.getAvailableMoves()) {

            Board modifiedBoard = board.getDeepCopy();
            modifiedBoard.move(theMove);

            int score = alphaBetaPruning(player, modifiedBoard, alpha, beta, currentPly);

            if (score < beta) {
                beta = score;
                indexOfBestMove = theMove;
            }

            // Thực hiện cắt tỉa nhánh tìm kiếm.
            if (alpha >= beta) {
                break;
            }
        }

        if (indexOfBestMove != -1) {
            board.move(indexOfBestMove);
        }
        return (int)beta;
    }

    /**
     * Tính điểm đánh giá của bàn cờ.
     * @param player        ký hiệu người chơi mà AI đại diện.
     * @param board         bàn cờ Tic Tac Toe cần thực hiện nước đi.
     * @return              điểm đánh giá của trạng thái bàn cờ.
     */
    private static int score (Board.State player, Board board) {
        if (player == Board.State.Blank) {
            throw new IllegalArgumentException("Player must be X or O.");
        }

        Board.State opponent = (player == Board.State.X) ? Board.State.O : Board.State.X;

        if (board.isGameOver() && board.getWinner() == player) {
            return 10;
        } else if (board.isGameOver() && board.getWinner() == opponent) {
            return -10;
        } else {
            return 0;
        }
    }

}