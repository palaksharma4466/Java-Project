import java.sql.*;
import java.util.Scanner;

public class Admin{
   public static Scanner sc=new Scanner(System.in);
     public static Connection getConnection() throws SQLException, ClassNotFoundException {
        String URL = "jdbc:mysql://localhost:3306/agriculture_db";
        String USER = "root";
        String PASS = "Palak@1234567";
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    void manageUserRoles() {
        System.out.println("\n>> Manage All User Roles");
        System.out.print("Enter User ID to update role: ");
        String userIdInput = sc.nextLine();
        if (Validation.isBack(userIdInput)) return;
        int userId=Integer.parseInt(userIdInput);

        System.out.println("Select new Role:");
        System.out.println("1. Farmer");
        System.out.println("2. Market Agent");
        System.out.println("3. Government Officer");
        System.out.println("4. Admin");
        System.out.print("Enter choice: ");
        String roleChoiceInput = sc.nextLine();
        if (Validation.isBack(roleChoiceInput)) return;
        int roleChoice=Integer.parseInt(roleChoiceInput);

       String newRole = "Farmer";

switch (roleChoice) {
    case 1:
        newRole = "Farmer";
        break;
    case 2:
        newRole = "Market Agent";
        break;
    case 3:
        newRole = "Government Officer";
        break;
    case 4:
        newRole = "Admin";
        break;
    default:
        System.out.println("Invalid choice! Default role set to Farmer.");
        break;
}
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "UPDATE users SET role=? WHERE user_id=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, newRole);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println(" User role updated to " + newRole);
            else System.out.println(" User not found!");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void monitorFraudulentData() {
        System.out.println("\n Monitoring Fraud / False Data Entries...");

        try (Connection con = DatabaseConnection.getConnection()) {
            String query = """
                    SELECT log_id, user_id, description, date_flagged
                    FROM fraud_log
                    """;

            ResultSet rs = con.createStatement().executeQuery(query);

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("  Fraud Log - LogID: %d | UserID: %d | Description: %s | Date: %s%n",
                        rs.getInt("log_id"),
                        rs.getInt("user_id"),
                        rs.getString("description"),
                        rs.getDate("date_flagged").toString());
            }

            if (!found) System.out.println(" No fraudulent data found.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void analyzeSubsidyUtilization() {
        System.out.println("\nAnalyzing Subsidy Utilization...");

        try (Connection con = DatabaseConnection.getConnection()) {
            String query = """
                    SELECT s.title, SUM(su.amount_used) AS total_used, COUNT(su.farmer_id) AS total_farmers
                    FROM subsidy_utilization su
                    JOIN schemes s ON su.scheme_id = s.scheme_id
                    GROUP BY s.title
                    """;

            ResultSet rs = con.createStatement().executeQuery(query);

            System.out.printf("%-30s %-15s %-15s%n", "Scheme Title", "Farmers", "Total Used");
            System.out.println("-----------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-30s %-15d %-15.2f%n",
                        rs.getString("title"),
                        rs.getInt("total_farmers"),
                        rs.getDouble("total_used"));
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    static void adminMenu() {
        Admin admin= new Admin();
    while (true) {
        System.out.println("-----------------------------------------");
        System.out.println("            Admin Menu ");
        System.out.println("-----------------------------------------");
        System.out.println("1. Manage All Users Roles");
        System.out.println("2. Monitor Fraud/ False Data");
        System.out.println("3. Analyze subsidy Utilization");
        System.out.println("4. Go Back");
        System.out.print("Select Option: "); 
        String choiceInput = sc.nextLine(); 
        if (Validation.isBack(choiceInput)) return;
        int choice=Integer.parseInt(choiceInput);

        switch (choice) {
            case 1:
                System.out.println("Admin selected option: Manage All Users Roles");
                admin.manageUserRoles();
                break;
            case 2:
                System.out.println("Admin selected option: Monitor Fraud/ False Data");
                admin.monitorFraudulentData();
                break;
            case 3 :
                System.out.println("Admin selected option:Analyze subsidy Utilization");
                admin.analyzeSubsidyUtilization();
                break;
            case 4:
                System.out.println("Returning to main menu...");
                return;
            default:
                System.out.println("Invalid Option! Try again.");
        }
    }
}
}