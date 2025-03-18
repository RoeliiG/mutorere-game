package be.kdg.integration2.mvpglobal.model.statistics;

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

    // Add leaderboard data fetching method
    public static List<LeaderboardView.PlayerStats> getLeaderboardData() {
        List<LeaderboardView.PlayerStats> leaderboard = new ArrayList<>();
        String query = "SELECT player.username, COUNT(game.game_id) AS games, " +
                "SUM(CASE WHEN game.game_outcome = 'Win' THEN 1 ELSE 0 END) AS wins, " +
                "SUM(CASE WHEN game.game_outcome = 'Loss' THEN 1 ELSE 0 END) AS losses, " +
                "ROUND(100.0 * SUM(CASE WHEN game.game_outcome = 'Win' THEN 1 ELSE 0 END) / COUNT(game.game_id), 2) AS win_percentage " +
                "FROM player LEFT JOIN game ON player.player_id = game.player_id " +
                "GROUP BY player.username ORDER BY wins DESC";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                leaderboard.add(new LeaderboardView.PlayerStats(
                        rs.getString("username"),
                        rs.getInt("games"),
                        rs.getInt("wins"),
                        rs.getInt("losses"),
                        rs.getDouble("win_percentage")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }

        return leaderboard;
    }

    // Add move duration data fetching method for the graph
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
}
