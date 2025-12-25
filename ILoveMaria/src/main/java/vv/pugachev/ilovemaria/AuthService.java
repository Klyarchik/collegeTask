package vv.pugachev.ilovemaria;

import java.sql.*;

public class AuthService {

    public static boolean login(String login, String password) {
        String sql = "SELECT id, login, password, full_name, role FROM users WHERE login = ? AND password = ?";

        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, login);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                UserSession session = UserSession.getInstance();
                session.setUserData(
                        rs.getInt("id"),
                        rs.getString("login"),
                        rs.getString("full_name"),
                        rs.getString("role")
                );
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при входе: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public static boolean register(String login, String password, String fullName) {
        // По умолчанию регистрируем как обычного пользователя
        String role = "user";

        // Проверяем, существует ли пользователь
        String checkSql = "SELECT COUNT(*) FROM users WHERE login = ?";
        String insertSql = "INSERT INTO users (login, password, full_name, role) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            checkStmt.setString(1, login);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                return false; // Пользователь уже существует
            }

            insertStmt.setString(1, login);
            insertStmt.setString(2, password);
            insertStmt.setString(3, fullName);
            insertStmt.setString(4, role);

            return insertStmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Ошибка при регистрации: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static void logout() {
        UserSession.getInstance().clear();
    }
}