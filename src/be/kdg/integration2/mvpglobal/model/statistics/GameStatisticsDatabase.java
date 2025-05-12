package be.kdg.integration2.mvpglobal.model.statistics;

import be.kdg.integration2.mvpglobal.model.HumanPlayer;
import be.kdg.integration2.mvpglobal.view.OptionsScreen.OptionsScreenPresenter;
import be.kdg.integration2.mvpglobal.view.leaderboard.LeaderboardView;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles all database operations for game statistics including:
 * - Game session tracking
 * - Player management
 * - Move recording
 * - Statistics retrieval
 */
public class GameStatisticsDatabase {
    private static final String URL = "jdbc:postgresql://10.134.178.6:5432/game";
    private static final String USER = "game";
    private static final String PASSWORD = "7sur7";

    private static Integer currentGameId = null;
    private static String startTime;
    private static int playerId;

    public static boolean isDatabaseAvailable() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private static void showDatabaseErrorAlert() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Database Connection Error");
            alert.setHeaderText("Cannot connect to database");
            alert.setContentText("We couldn't connect to the game database.\n\n" + "Please try again later or check your internet connection.");
            alert.showAndWait();
        });
    }

    /**
     * Starts tracking a new game session.
     * @param player The human player starting the game
     */
    public static void startGame(HumanPlayer player) {

        if (!isDatabaseAvailable()) {
            showDatabaseErrorAlert();
            return;
        }

            String query = "INSERT INTO game (player_id, start_time) VALUES (?, ?) RETURNING game_id";

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement stmt = conn.prepareStatement(query)) {

                playerId = findPlayer(player);
                startTime = OptionsScreenPresenter.getCurrentTimestamp();

                stmt.setInt(1, playerId);
                stmt.setTimestamp(2, Timestamp.valueOf(String.valueOf(startTime)));

                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    currentGameId = rs.getInt("game_id");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                currentGameId = null;
            }
    }


    public static void createTables() {
        if (!isDatabaseAvailable()) {
            showDatabaseErrorAlert();
            return;
        }

        String createPlayerTable = """
        CREATE TABLE IF NOT EXISTS player (
            player_id INTEGER GENERATED ALWAYS AS IDENTITY
                CONSTRAINT pk_player_id PRIMARY KEY,
            username VARCHAR(30) NOT NULL,
            password VARCHAR(30) NOT NULL
        )""";

        String createGameTable = """
        CREATE TABLE IF NOT EXISTS game (
            game_id INTEGER GENERATED ALWAYS AS IDENTITY
                CONSTRAINT pk_game_id PRIMARY KEY,
            player_id INTEGER
                CONSTRAINT fk_game_player_id
                REFERENCES player (player_id),
            start_time TIMESTAMP NOT NULL,
            end_time TIMESTAMP,
            game_outcome VARCHAR(10),
            xp INTEGER
        )""";

        String createMoveTable = """
        CREATE TABLE IF NOT EXISTS move (
            move_id INTEGER GENERATED ALWAYS AS IDENTITY
                CONSTRAINT pk_move_id PRIMARY KEY,
            game_id INTEGER
                CONSTRAINT fk_move_game_id
                REFERENCES game (game_id)
                ON DELETE CASCADE,
            duration INTEGER NOT NULL,
            player_id INTEGER
                CONSTRAINT fk_move_player_id
                REFERENCES player (player_id)
        )""";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            // Execute table creation statements
            stmt.execute(createPlayerTable);
            stmt.execute(createGameTable);
            stmt.execute(createMoveTable);

        } catch (SQLException e) {
            System.err.println("Error creating tables: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Ends the current game session and records outcome.
     * @param didHumanWin Whether the human player won
     */
    public static void endGame(boolean didHumanWin) {

        if (currentGameId == null) {
            //System.err.println("No active game session to end");
            return;
        }

        String query = "UPDATE game SET end_time = ?, game_outcome = ?, xp = ? WHERE game_id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            String endTime = OptionsScreenPresenter.getCurrentTimestamp();
            int xp = xpamount(didHumanWin);

            stmt.setTimestamp(1, Timestamp.valueOf(endTime));
            stmt.setString(2, didHumanWin ? "Win" : "Lose");
            stmt.setInt(3, xp);
            stmt.setInt(4, currentGameId);

            stmt.executeUpdate();
            currentGameId = null; // Reset session
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Calculates XP earned based on game outcome
     * @param didHumanWin Whether the human player won
     * @return XP amount (100 for win, 25 for loss)
     */
    protected static int xpamount(boolean didHumanWin){
        int xp=0;
        if(didHumanWin){
            xp+=100;
        } else {
            xp+=25;
        }
        return xp;
    }

    public static boolean findPlayerByName(String name){
        String query = "SELECT player_id FROM player WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, name);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();  // Return actual player_id if found
// Player not found
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static int findPlayer(HumanPlayer player) {

        String query = "SELECT player_id FROM player WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, player.getplayerName());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("player_id");  // Return actual player_id if found
                }
                return -1;  // Player not found
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -2;  // Error occurred
        }
    }

    public static void addPlayer(String username, String password){

        String query = "INSERT INTO player (username, password) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void addMove(HumanPlayer player, int timeRemaining){
            System.out.println(player.getplayerName());
            String query = "INSERT INTO move (game_id,duration,player_id) VALUES (?, ?, ?)";
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement stmt = conn.prepareStatement(query)) {

                stmt.setInt(1, currentGameId);
                stmt.setInt(2, 90 - timeRemaining);
                stmt.setInt(3, findPlayer(player));
                stmt.executeUpdate();

            } catch (SQLException e) {
                e.printStackTrace();
            }

    }

    public static boolean LogPlayerIn(String username, String password) {
        String query = "SELECT 1 FROM player WHERE username = ? AND password = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            // Set parameters
            stmt.setString(1, username);
            stmt.setString(2, password);

            // Execute query and check if any rows were returned
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next(); // Returns true if credentials match, false otherwise
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static int getLatestGameId() {
        // Modified query to handle cases where end_time might be null
        String query = "SELECT game_id FROM game " +
                "WHERE end_time IS NOT NULL " +
                "ORDER BY COALESCE(end_time, start_time) DESC, game_id DESC " +
                "LIMIT 1";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("game_id");
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving latest game ID: " + e.getMessage());
            return -1;
        }
        return 0;
    }

    public static String getGameWinner(int gameId) {
        String query = "SELECT player.username FROM move " +
                "JOIN player ON move.player_id = player.player_id " +
                "WHERE move.game_id = ? " +
                "GROUP BY player.username " +
                "ORDER BY COUNT(move.move_id) DESC LIMIT 1";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, gameId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("username");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "No Winner Found";
    }

    public static String getTrimmedPlayTime(int gameId) {
        String rawTime = getTotalPlayTime(gameId);
        if (rawTime.equals("No Play Time Found")) {
            return rawTime;
        }
        // Trim to 2 decimal places
        int dotIndex = rawTime.indexOf('.');
        if (dotIndex != -1 && dotIndex + 3 < rawTime.length()) {
            return rawTime.substring(0, dotIndex + 3);
        }
        return rawTime; // Return as-is if no decimal point found
    }

    public static String getTotalPlayTime(int gameId) {
        String query = "SELECT (end_time - start_time) AS total_play_time FROM game WHERE game_id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, gameId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("total_play_time");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "No Play Time Found";
    }

    public static String getTotalMovesPerPlayer(int gameId) {
        String query = "SELECT player.username, COUNT(move.move_id) as moves FROM move JOIN player ON move.player_id = player.player_id WHERE move.game_id = ? GROUP BY player.username";
        StringBuilder result = new StringBuilder();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, gameId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.append(rs.getString("username"))
                            .append(": ").append(rs.getInt("moves")).append(" moves\n");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return result.toString();
    }

    public static String getAverageDurationPerPlayer(int gameId) {
        String query = "SELECT player.username, AVG(move.duration) as avg_duration FROM move JOIN player ON move.player_id = player.player_id WHERE move.game_id = ? GROUP BY player.username";
        StringBuilder result = new StringBuilder();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, gameId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.append(rs.getString("username"))
                            .append(": ").append(rs.getDouble("avg_duration")).append(" sec avg\n");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return result.toString();
    }

    public static String getTrimmedAverageDurationPerPlayer(int gameId) {
        String rawResults = getAverageDurationPerPlayer(gameId);
        if (rawResults.isEmpty()) {
            return rawResults;
        }

        StringBuilder trimmedResult = new StringBuilder();
        String[] lines = rawResults.split("\n");

        for (String line : lines) {
            if (line.contains(" sec avg")) {
                String[] parts = line.split(": ");
                String username = parts[0];
                double duration = Double.parseDouble(parts[1].replace(" sec avg", ""));
                trimmedResult.append(username)
                        .append(": ")
                        .append(String.format("%.2f", duration))
                        .append(" sec avg\n");
            } else {
                trimmedResult.append(line).append("\n");
            }
        }

        return trimmedResult.toString();
    }


    /**
     * Retrieves leaderboard data sorted by win count.
     * @return List of PlayerStats objects containing ranking information
     */
    public static List<LeaderboardView.PlayerStats> getLeaderboardData() {
        List<LeaderboardView.PlayerStats> leaderboard = new ArrayList<>();
        String query =
                "SELECT player.username, " +
                        "COUNT(DISTINCT game.game_id) AS games_played, " +
                        "SUM(CASE WHEN game.game_outcome = 'Win' THEN 1 ELSE 0 END) AS wins, " +
                        "SUM(CASE WHEN game.game_outcome = 'Lose' THEN 1 ELSE 0 END) AS losses, " +
                        "CASE WHEN COUNT(DISTINCT game.game_id) = 0 THEN 0 " +
                        "ELSE ROUND(100.0 * SUM(CASE WHEN game.game_outcome = 'Win' THEN 1 ELSE 0 END) / COUNT(DISTINCT game.game_id), 2) " +
                        "END AS win_percentage, " +
                        "CASE WHEN COUNT(DISTINCT game.game_id) = 0 THEN 0 " +
                        "ELSE ROUND((SELECT COUNT(*) FROM move WHERE move.game_id IN " +
                        "(SELECT game_id FROM game WHERE game.player_id = player.player_id)) * 1.0 / COUNT(DISTINCT game.game_id), 2) " +
                        "END AS avg_moves, " +
                        "CASE WHEN (SELECT COUNT(*) FROM move WHERE move.game_id IN " +
                        "(SELECT game_id FROM game WHERE game.player_id = player.player_id)) = 0 THEN 0 " +
                        "ELSE ROUND((SELECT AVG(duration) FROM move WHERE move.game_id IN " +
                        "(SELECT game_id FROM game WHERE game.player_id = player.player_id)), 2) " +
                        "END AS avg_duration " +
                        "FROM player " +
                        "LEFT JOIN game ON player.player_id = game.player_id " +
                        "WHERE game.end_time IS NOT NULL " +  // Only count completed games
                        "GROUP BY player.player_id, player.username " +
                        "ORDER BY wins DESC, games_played DESC";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            int rankCounter = 1;
            while (rs.next()) {
                leaderboard.add(new LeaderboardView.PlayerStats(
                        rankCounter++,
                        rs.getString("username"),
                        rs.getInt("games_played"),
                        rs.getInt("wins"),
                        rs.getInt("losses"),
                        rs.getDouble("win_percentage"),
                        rs.getDouble("avg_moves"),
                        rs.getDouble("avg_duration")
                ));
            }
        } catch (SQLException e) {
            showDatabaseErrorAlert();
            return null;
        }
        return leaderboard;
    }

    public static Map<String, Double> getMoveDurationData() {
        Map<String, Double> moveDurations = new HashMap<>();
        String query = "SELECT player.username, AVG(move.duration) AS avg_duration " +
                "FROM move JOIN player ON move.player_id = player.player_id GROUP BY player.username";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                moveDurations.put(rs.getString("username"), rs.getDouble("avg_duration"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return moveDurations;
    }


    public static class PlayerStats {
        private final String username;
        private final int wins;
        private final int losses;

        public PlayerStats(String username, int wins, int losses) {
            this.username = username;
            this.wins = wins;
            this.losses = losses;
        }

        public String getUsername() {
            return username;
        }

        public int getWins() {
            return wins;
        }

        public int getLosses() {
            return losses;
        }
    }
}
