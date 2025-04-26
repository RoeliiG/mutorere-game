package be.kdg.integration2.mvpglobal.model.statistics;

import be.kdg.integration2.mvpglobal.model.HumanPlayer;
import be.kdg.integration2.mvpglobal.view.leaderboard.LeaderboardView;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameStatisticsDatabase {
    private static final String URL = "jdbc:postgresql://10.134.178.6:5432/game";
    private static final String USER = "game";
    private static final String PASSWORD = "7sur7";

    public void savePlayerStats(HumanPlayer player) {
        String query = "INSERT INTO player (username, wins, losses) VALUES (?, ?, ?) " +
                "ON CONFLICT (username) DO UPDATE SET wins = EXCLUDED.wins, losses = EXCLUDED.losses";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, player.getplayerName());
            stmt.setInt(2, player.getWins());
            stmt.setInt(3, player.getLosses());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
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
        String query = "SELECT game_id FROM game ORDER BY end_time DESC LIMIT 1";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("game_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Return -1 if no game found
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

    public static List<LeaderboardView.PlayerStats> getLeaderboardData() {
        List<LeaderboardView.PlayerStats> leaderboard = new ArrayList<>();
        String query = "SELECT player.username, " +
                "COUNT(DISTINCT game.game_id) AS games_played, " +
                "SUM(CASE WHEN game.game_outcome = 'Win' THEN 1 ELSE 0 END) AS wins, " +
                "SUM(CASE WHEN game.game_outcome = 'Loss' THEN 1 ELSE 0 END) AS losses, " +
                "CASE WHEN COUNT(DISTINCT game.game_id) = 0 THEN 0 " +
                "ELSE ROUND(100.0 * SUM(CASE WHEN game.game_outcome = 'Win' THEN 1 ELSE 0 END) / COUNT(DISTINCT game.game_id), 2) " +
                "END AS win_percentage, " +
                "COALESCE(ROUND(AVG(move_count.moves), 2), 0) AS avg_moves, " +
                "COALESCE(ROUND(AVG(duration_avg.avg_duration), 2), 0) AS avg_duration " +
                "FROM player " +
                "LEFT JOIN game ON player.player_id = game.player_id " +
                "LEFT JOIN (SELECT move.player_id, COUNT(move.move_id) AS moves FROM move GROUP BY move.player_id) AS move_count ON player.player_id = move_count.player_id " +
                "LEFT JOIN (SELECT move.player_id, AVG(move.duration) AS avg_duration FROM move GROUP BY move.player_id) AS duration_avg ON player.player_id = duration_avg.player_id " +
                "GROUP BY player.username ORDER BY wins DESC";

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
            e.printStackTrace();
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
        private String username;
        private int wins;
        private int losses;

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
