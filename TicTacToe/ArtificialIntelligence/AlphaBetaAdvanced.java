package ArtificialIntelligence;

import TicTacToe.Board;

/**
 * Sử dụng thuật toán cắt tỉa Alpha-Beta để chọn nước đi trong trò chơi Tic Tac Toe,
 * đồng thời tính đến độ sâu trong hàm đánh giá.
 *
 * Thuật toán MiniMax cơ bản có thể chơi tối ưu, nhưng đôi khi vẫn
 * chọn nước đi khiến chiến thắng đến chậm hơn hoặc thất bại đến nhanh hơn.
 * Ví dụ, sau khi thực hiện các nước đi tại vị trí 0, 1 rồi 7, AI có cơ hội
 * đánh tại vị trí 6 để giành chiến thắng theo đường chéo.
 * Tuy nhiên, AI có thể không chọn nước đi này mà chọn một nước khác. Dù
 * vẫn chắc chắn thắng, nó lại chọn cách thắng lâu hơn. Khi đưa độ sâu
 * vào hàm đánh giá, AI có thể chọn nước đi giúp nó
 * giành chiến thắng trong thời gian ngắn nhất.
 */
class AlphaBetaAdvanced {

    private static double maxPly;

    /**
     * Không thể tạo đối tượng trực tiếp từ lớp AlphaBetaAdvanced.
     */
    private AlphaBetaAdvanced() {}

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

        AlphaBetaAdvanced.maxPly = maxPly;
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
            return score(player, board, currentPly);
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
     * Tính điểm đánh giá bàn cờ, có xét đến độ sâu tìm kiếm.
     * @param player        ký hiệu người chơi mà AI đại diện.
     * @param board         bàn cờ Tic Tac Toe cần thực hiện nước đi.
     * @param currentPly    độ sâu tìm kiếm hiện tại.
     * @return              điểm đánh giá của trạng thái bàn cờ.
     */
    private static int score (Board.State player, Board board, int currentPly) {

        if (player == Board.State.Blank) {
            throw new IllegalArgumentException("Player must be X or O.");
        }

        Board.State opponent = (player == Board.State.X) ? Board.State.O : Board.State.X;

        if (board.isGameOver() && board.getWinner() == player) {
            return 10 - currentPly;
        } else if (board.isGameOver() && board.getWinner() == opponent) {
            return -10 + currentPly;
        } else {
            return 0;
        }
    }

}