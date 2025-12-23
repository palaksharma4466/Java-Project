import java.sql.*;

public class FraudDetection {

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        String URL = "jdbc:mysql://localhost:3306/agriculture_db";
        String USER = "root";
        String PASS = "Palak@1234567";
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static boolean isUserExists(int userId) {
        String sql = "SELECT COUNT(*) FROM users WHERE user_id = ?";
        try (Connection con = getConnection();   
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            System.out.println("Error checking user existence: " + e.getMessage());
        }
        return false;
    }

    public static void logFraud(Integer userId, String description) {
        String sql = "INSERT INTO fraud_log (user_id, description, date_flagged) VALUES (?, ?, CURDATE())";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (userId == null) {
                ps.setNull(1, java.sql.Types.INTEGER);
            } else {
                ps.setInt(1, userId);
            }
            ps.setString(2, description);
            ps.executeUpdate();

            System.out.println(" Fraud data detected — complaint sent to Admin.");

        } catch (SQLException e) {
            System.out.println("Error inserting fraud record: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Database driver not found: " + e.getMessage());
        }
    }

    public static boolean validateUser(int userId, String context) {
        if (!isUserExists(userId)) {
            logFraud(null, "Invalid User ID (" + userId + ") detected during: " + context);
            return false;
        }
        return true;
    }
}

