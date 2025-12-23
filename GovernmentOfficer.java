import java.sql.*;
import java.util.Scanner;

public class GovernmentOfficer {

    public static Scanner sc = new Scanner(System.in);

    public static void addScheme(Connection con, Scanner sc) {
        try {
            String title;
            while (true) {
                System.out.print("Enter scheme title: ");
                title = sc.nextLine();
                if (Validation.isBack(title)) return;

                if (!Validation.isValidName(title)) {
                    System.out.println("Invalid title! It should start with a capital letter and contain only alphabets.");
                    continue;
                }

                String check = "SELECT * FROM schemes WHERE title = ?";
                PreparedStatement ps = con.prepareStatement(check);
                ps.setString(1, title);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    System.out.println("Scheme already exists with this title! Please enter a different title.");
                    continue;
                }
                break;
            }

            String desc;
            while (true) {
                System.out.print("Enter scheme description: ");
                desc = sc.nextLine();
                if (Validation.isBack(desc)) return;

                if (desc.trim().length() < 5) {
                    System.out.println("Description should be at least 5 characters long!");
                    continue;
                }
                break;
            }

            String eligibility;
            while (true) {
                System.out.print("Enter eligibility criteria: ");
                eligibility = sc.nextLine();
                if (Validation.isBack(eligibility)) return;

                if (eligibility.trim().length() < 5) {
                    System.out.println("Eligibility criteria should be at least 5 characters long!");
                    continue;
                }
                break;
            }

            double subsidy;
            while (true) {
                System.out.print("Enter subsidy amount: ");
                String subsidyInput = sc.nextLine();
                if (Validation.isBack(subsidyInput)) return;

                if (!Validation.isValidNumeric(subsidyInput)) {
                    System.out.println("Invalid input! Please enter a valid numeric subsidy amount.");
                    continue;
                }

                subsidy = Double.parseDouble(subsidyInput);
                if (subsidy <= 0) {
                    System.out.println("Subsidy amount must be greater than zero!");
                    continue;
                }
                break;
            }

            String insert = "INSERT INTO schemes (title, description, eligibility_criteria, subsidy_amount) VALUES (?, ?, ?, ?)";
            PreparedStatement ps2 = con.prepareStatement(insert);
            ps2.setString(1, title);
            ps2.setString(2, desc);
            ps2.setString(3, eligibility);
            ps2.setDouble(4, subsidy);
            int rows = ps2.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error in addScheme: " + e.getMessage());
        }
    }

    public void updateScheme() {
        try (Connection con = DatabaseConnection.getConnection()) {

            String title;
            while (true) {
                System.out.print("Enter scheme title to update: ");
                title = sc.nextLine();
                if (Validation.isBack(title)) return;

                if (!Validation.isValidName(title)) {
                    System.out.println("Invalid title! Please enter a proper scheme title (start with capital letter, alphabets only).");
                    continue;
                }
                String check = "SELECT * FROM schemes WHERE title = ?";
                PreparedStatement ps = con.prepareStatement(check);
                ps.setString(1, title);
                ResultSet rs = ps.executeQuery();

                if (!rs.next()) {
                    System.out.println("No scheme found with this title! Please enter a valid existing title.");
                    continue;
                }
                break;
            }

            String desc;
            while (true) {
                System.out.print("Enter new description: ");
                desc = sc.nextLine();
                if (Validation.isBack(desc)) return;

                if (desc.trim().length() < 5) {
                    System.out.println("Description should be at least 5 characters long!");
                    continue;
                }
                break;
            }

            String eligibility;
            while (true) {
                System.out.print("Enter new eligibility criteria: ");
                eligibility = sc.nextLine();
                if (Validation.isBack(eligibility)) return;

                if (eligibility.trim().length() < 5) {
                    System.out.println("Eligibility criteria should be at least 5 characters long!");
                    continue;
                }
                break;
            }

            double subsidy;
            while (true) {
                System.out.print("Enter new subsidy amount: ");
                String subsidyInput = sc.nextLine();
                if (Validation.isBack(subsidyInput)) return;

                if (!Validation.isValidNumeric(subsidyInput)) {
                    System.out.println("Invalid input! Please enter a valid numeric subsidy amount.");
                    continue;
                }

                subsidy = Double.parseDouble(subsidyInput);
                if (subsidy <= 0) {
                    System.out.println("Subsidy amount must be greater than zero!");
                    continue;
                }
                break;
            }

            String update = "UPDATE schemes SET description = ?, eligibility_criteria = ?, subsidy_amount = ? WHERE title = ?";
            PreparedStatement ps2 = con.prepareStatement(update);
            ps2.setString(1, desc);
            ps2.setString(2, eligibility);
            ps2.setDouble(3, subsidy);
            ps2.setString(4, title);

            int rows = ps2.executeUpdate();
            System.out.println(rows > 0 ? "Scheme updated successfully!" : "Failed to update scheme.");

        } catch (Exception e) {
            System.out.println("Error in updateScheme: " + e.getMessage());
        }
    }

    public void manageSchemeRegistrations(int officerId) {
        try (Connection con = DatabaseConnection.getConnection()) {
            System.out.println("\n-------------------------------------------------------------------------------------------");
            System.out.println("| Scheme Reg ID | Farmer ID | Farmer Name     | Scheme ID | Status   | Apply Date  |");
            System.out.println("-------------------------------------------------------------------------------------------");

            String query = """
                    SELECT sr.scheme_reg_id, f.farmer_id, u.name AS farmer_name, 
                           sr.scheme_id, sr.status, sr.apply_date
                    FROM scheme_registrations sr
                    JOIN farmers f ON sr.farmer_id = f.farmer_id
                    JOIN users u ON f.user_id = u.user_id
                    WHERE sr.status = 'Pending'
                    order by sr.scheme_reg_id
                    """;

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("| %-13d | %-9d | %-15s | %-9d | %-8s | %-11s |\n",
                        rs.getInt("scheme_reg_id"),
                        rs.getInt("farmer_id"),
                        rs.getString("farmer_name"),
                        rs.getInt("scheme_id"),
                        rs.getString("status"),
                        rs.getString("apply_date"));
            }

            if (!found) {
                System.out.println("|                No pending scheme registrations found.                |");
                System.out.println("-----------------------------------------------------------------------");
                return;
            }

            System.out.println("-----------------------------------------------------------------------");

            while (true) {
                System.out.print("\nEnter Scheme Registration ID to process: ");
                String schemeRegIdInput = sc.nextLine();
                if (Validation.isBack(schemeRegIdInput)) return;
                if (!Validation.isValidNumeric(schemeRegIdInput)) {
                    System.out.println("Invalid input! Please enter a numeric Scheme Registration ID.");
                    continue;
                }
                int schemeRegId = Integer.parseInt(schemeRegIdInput);
                String checkId = "SELECT * FROM scheme_registrations WHERE scheme_reg_id = ?";
                PreparedStatement checkPs = con.prepareStatement(checkId);
                checkPs.setInt(1, schemeRegId);
                ResultSet checkRs = checkPs.executeQuery();
                if (!checkRs.next()) {
                    System.out.println("No scheme registration found with this ID! Please enter a valid one.");
                    continue;
                }

                System.out.print("Approve or Reject (A/R): ");
                String choice = sc.nextLine().trim().toUpperCase();
                if (Validation.isBack(choice)) return;
                if (!choice.equals("A") && !choice.equals("R")) {
                    System.out.println("Invalid choice! Please enter 'A' to Approve or 'R' to Reject.");
                    continue;
                }

                String status = choice.equals("A") ? "Approved" : "Rejected";

                String update = """
                        UPDATE scheme_registrations 
                        SET status = ? 
                        WHERE scheme_reg_id = ?
                        """;

                PreparedStatement ps2 = con.prepareStatement(update);
                ps2.setString(1, status);
                ps2.setInt(2, schemeRegId);
                int rows = ps2.executeUpdate();

                if (rows > 0) {
                    System.out.println("Scheme Registration " + status + " successfully!");

                    if (status.equals("Approved")) {
                        String getInfo = """
                                SELECT scheme_id, farmer_id 
                                FROM scheme_registrations 
                                WHERE scheme_reg_id = ?
                                """;
                        PreparedStatement ps3 = con.prepareStatement(getInfo);
                        ps3.setInt(1, schemeRegId);
                        ResultSet rs2 = ps3.executeQuery();

                        if (rs2.next()) {
                            int schemeId = rs2.getInt("scheme_id");
                            int farmerId = rs2.getInt("farmer_id");

                            String getScheme = "SELECT subsidy_amount FROM schemes WHERE scheme_id = ?";
                            PreparedStatement ps4 = con.prepareStatement(getScheme);
                            ps4.setInt(1, schemeId);
                            ResultSet rs3 = ps4.executeQuery();

                            if (rs3.next()) {
                                double amount = rs3.getDouble("subsidy_amount");

                                String insertSubsidy = """
                                        INSERT INTO subsidy_utilization 
                                        (scheme_id, farmer_id, amount_used, date) 
                                        VALUES (?, ?, ?, CURDATE())
                                        """;
                                PreparedStatement ps5 = con.prepareStatement(insertSubsidy);
                                ps5.setInt(1, schemeId);
                                ps5.setInt(2, farmerId);
                                ps5.setDouble(3, amount);
                                ps5.executeUpdate();

                                System.out.println("Subsidy of Rs." + amount + " assigned to farmer!");
                            }
                        }
                    }
                } else {
                    System.out.println("Update failed!");
                }

                break;
            }

        } catch (Exception e) {
            System.out.println("Error in manageSchemeRegistrations: " + e.getMessage());
        }
    }

    public void generateReport(int officerId) {
        System.out.print("Enter Farmer ID to generate PDF: ");
        String farmerIdInput = sc.nextLine();
        if (Validation.isBack(farmerIdInput)) return;
        if (!Validation.isValidNumeric(farmerIdInput)) {
            System.out.println("Invalid input! Please enter numeric Farmer ID.");
            return;
        }
        int farmerId = Integer.parseInt(farmerIdInput);
        FarmerPdf.generateFarmerPDF(farmerId);
    }

    static void officerMenu(int officerId) {
        try (Connection con = DatabaseConnection.getConnection()) {
            while (true) {
                GovernmentOfficer officer = new GovernmentOfficer();
                System.out.println("-----------------------------------------");
                System.out.println("      Government Officer Menu");
                System.out.println("-----------------------------------------");
                System.out.println("1. Add Scheme");
                System.out.println("2. Update Scheme");
                System.out.println("3. Approve Scheme Registration");
                System.out.println("4. Generate PDF Reports");
                System.out.println("5. Go Back");
                System.out.print("Select Option: ");

                String choiceInput = sc.nextLine();
                if (Validation.isBack(choiceInput)) return;
                if (!Validation.isValidNumeric(choiceInput)) {
                    System.out.println("Invalid input! Please enter numbers only (1-5).");
                    continue;
                }

                int choice = Integer.parseInt(choiceInput);

                switch (choice) {
                    case 1 -> {
                        System.out.println("\nOfficer selected: Add Scheme");
                        addScheme(con, sc);
                    }
                    case 2 -> {
                        System.out.println("\nOfficer selected: Update Scheme");
                        officer.updateScheme();
                    }
                    case 3 -> {
                        System.out.println("\nOfficer selected: Approve Farmers");
                        officer.manageSchemeRegistrations(officerId);
                    }
                    case 4 -> {
                        System.out.println("\nOfficer selected: Generate PDF Reports");
                        officer.generateReport(officerId);
                    }
                    case 5 -> {
                        System.out.println("Returning to main menu...");
                        return;
                    }
                    default -> System.out.println("Invalid Option! Try again.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error in officerMenu: " + e.getMessage());
        }
    }
}
