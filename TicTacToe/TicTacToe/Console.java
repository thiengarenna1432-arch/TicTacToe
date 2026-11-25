package TicTacToe;

import ArtificialIntelligence.Algorithms;

import java.util.Scanner;

/**
 * Dùng để chơi Tic Tac Toe trong cửa sổ dòng lệnh (console).
 */
public class Console {

    private Board board;
    private Scanner sc = new Scanner(System.in);

    /**
     * Khởi tạo đối tượng Console.
     */
    private Console() {
        board = new Board();
    }

    /**
     * Bắt đầu trò chơi.
     */
    private void play () {

        System.out.println("Starting a new game.");

        while (true) {
            printGameStatus();
            playMove();

            if (board.isGameOver()) {
                printWinner();

                if (!tryAgain()) {
                    break;
                }
            }
        }
    }

    /**
     * Xử lý nước đi tiếp theo, do người chơi hoặc trí tuệ nhân tạo (AI) thực hiện.
     */
    private void playMove () {
        if (board.getTurn() == Board.State.X) {
            getPlayerMove();
        } else {
            Algorithms.alphaBetaAdvanced(board);
        }
    }

    /**
     * In bàn cờ và thông tin người đang đến lượt.
     */
    private void printGameStatus () {
        System.out.println("\n" + board + "\n");
        System.out.println(board.getTurn().name() + "'s turn.");
    }

    /**
     * Đọc và xử lý nước đi do người dùng nhập trong cửa sổ console.
     */
    private void getPlayerMove () {
        System.out.print("Index of move: ");

        int move = sc.nextInt();

        if (move < 0 || move >= Board.BOARD_WIDTH* Board.BOARD_WIDTH) {
            System.out.println("\nInvalid move.");
            System.out.println("\nThe index of the move must be between 0 and "
                    + (Board.BOARD_WIDTH * Board.BOARD_WIDTH - 1) + ", inclusive.");
        } else if (!board.move(move)) {
            System.out.println("\nInvalid move.");
            System.out.println("\nThe selected index must be blank.");
        }
    }

    /**
     * In thông tin người chiến thắng.
     */
    private void printWinner () {
        Board.State winner = board.getWinner();

        System.out.println("\n" + board + "\n");

        if (winner == Board.State.Blank) {
            System.out.println("The TicTacToe is a Draw.");
        } else {
            System.out.println("Player " + winner.toString() + " wins!");
        }
    }

    /**
     * Đặt lại trò chơi nếu người chơi muốn chơi ván mới.
     * @return      true nếu người chơi muốn tiếp tục chơi.
     */
    private boolean tryAgain () {
        if (promptTryAgain()) {
            board.reset();
            System.out.println("Started new game.");
            System.out.println("X's turn.");
            return true;
        }

        return false;
    }

    /**
     * Hỏi người chơi có muốn chơi lại hay không.
     * @return      true nếu người chơi muốn tiếp tục chơi.
     */
    private boolean promptTryAgain () {
        while (true) {
            System.out.print("Would you like to start a new game? (Y/N): ");
            String response = sc.next();
            if (response.equalsIgnoreCase("y")) {
                return true;
            } else if (response.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Invalid input.");
        }
    }

    public static void main(String[] args) {
        Console ticTacToe = new Console();
        ticTacToe.play();
    }

}