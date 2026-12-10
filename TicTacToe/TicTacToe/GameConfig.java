package TicTacToe;

/** Lưu cấu hình chế độ và tên hai bên của một ván Tic Tac Toe. */
public class GameConfig {
    private final boolean aiMode;
    private final String playerXName;
    private final String playerOName;

    public GameConfig(boolean aiMode, String playerXName, String playerOName) {
        this.aiMode = aiMode;
        this.playerXName = normalizeName(playerXName, aiMode ? "Player" : "Player 1");
        this.playerOName = normalizeName(playerOName, aiMode ? "Computer" : "Player 2");
    }

    private static String normalizeName(String name, String defaultName) {
        return name == null || name.trim().isEmpty() ? defaultName : name.trim();
    }

    public boolean isAiMode() { return aiMode; }
    public String getPlayerXName() { return playerXName; }
    public String getPlayerOName() { return playerOName; }
}