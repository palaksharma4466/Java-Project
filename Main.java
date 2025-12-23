import java.sql.*;
import java.util.Scanner;

class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/agriculture_db"; 
    private static final String USER = "root";    
    private static final String PASS = "Palak@1234567"; 

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
class Session {
    static int currentUserId = -1;   
    static String currentRole = null; 
}

public class Main {
    
    static Scanner sc = new Scanner(System.in);
    public static void main(String[] args) {
        while(true) {
            System.out.println("===================================================================================================");
            System.out.println("                      .......... WELCOME TO AGRICULTURE CROP SYSTEM.........");
            System.out.println("===================================================================================================");
            System.out.println("1. Signup");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter Choice: "); 

            String choiceInput = sc.nextLine(); 
            if (Validation.isBack(choiceInput)) return;
            int choice;
           try {
          choice = Integer.parseInt(choiceInput);
          } catch (NumberFormatException e) {
          System.out.println("Invalid input! Please enter a valid number (1, 2, or 3).");
          continue; 
          }
            switch(choice) {
                case 1:
                    signup();
                    break;
                case 2:
                    login();
                    break;
                case 3:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }
        static void signup() {
    System.out.println("-----------------------------------------");
    System.out.println("               SIGNUP ");
    System.out.println("-----------------------------------------");

    String role = "";
    while (true) {
        System.out.println("Select Role:");
        System.out.println("1. Farmer");
        System.out.println("2. Market Agent");
        System.out.print("Enter Role (1-2): ");

        String input = sc.nextLine(); 
        if(Validation.isBack(input)) return;
        int r;
        try {
            r = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter a number (1 or 2).");
            continue; 
        }
        if (r == 1) {
            role = "Farmer";
            break;
        } else if (r == 2) {
            role = "Market Agent";
            break;
        } else {
            System.out.println("Invalid choice! Please enter 1 or 2.");
        }
    }
    System.out.println("You selected role: " + role);
 String name;
         while (true) {
         System.out.print("Name: ");
        name = sc.nextLine();
        if (Validation.isBack(name)) return;
        if (Validation.isValidName(name)) break;
        else
        System.out.println("Invalid Name! Each word must start with a capital letter, no numbers allowed, and dots (.) are allowed.");
}

    String email;
    while (true) {
        System.out.print("Email: ");
        email = sc.nextLine();
        if (Validation.isBack(email)) return;
        if (Validation.isValidEmail(email)) break;
        else System.out.println("Invalid Email! It must contain '.' and '@'");
    }

    String phone;
    while (true) {
        System.out.print("Phone: ");
        phone = sc.nextLine();
        if (Validation.isBack(phone)) return;
        if (Validation.isValidPhone(phone)) break;
        else System.out.println("Invalid Phone! Must start with 7, 8, or 9 and be 10 digits long.");
    }

    String pass;
    while (true) {
        System.out.print("Password: ");
        pass = sc.nextLine();
        if (Validation.isBack(pass)) return;
        if (Validation.isValidPassword(pass)) break;
        else System.out.println("Invalid Password! Must be at least 6 characters and contain letters + numbers.");
    }

    String address = null, aadhar_no = null, agencyName = null;

    if (role.equals("Farmer")) {
        
    while (true) {
       System.out.print("Enter Address: ");
       address = sc.nextLine();
       if (Validation.isBack(address)) return;
       if (Validation.isValidAddress(address)) break;
       else System.out.println("Invalid Address. Please enter a valid address (5-100 characters, no special symbols and no numbers aollow only ).");
}
        
     while (true) {
       System.out.print("Enter Aadhar No.: ");
       aadhar_no = sc.nextLine();

      if (Validation.isBack(aadhar_no)) return; 

      if (Validation.isValidAadhaar(aadhar_no)) break;
      else System.out.println("Invalid Aadhaar number. Please enter a 12-digit valid Aadhaar (starting with 2-9).");
}


    } else if (role.equals("Market Agent")) {
        System.out.print("Enter Agency Name (Mandi/Society/Warehouse): ");
        agencyName = sc.nextLine();
        if (Validation.isBack(agencyName)) return;
    }

    try (Connection con = DatabaseConnection.getConnection()) {
        con.setAutoCommit(false);

        String q = "INSERT INTO users (name, email, phone, password, role) VALUES (?,?,?,?,?)";
        PreparedStatement ps = con.prepareStatement(q, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, name);
        ps.setString(2, email);
        ps.setString(3, phone);
        ps.setString(4, pass);
        ps.setString(5, role);
        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();
        int userId = 0;
        if (rs.next()) userId = rs.getInt(1);

        if ("Farmer".equals(role)) {
            String q2 = "INSERT INTO farmers (user_id, address, adharr_no) VALUES (?,?,?)";
            PreparedStatement ps2 = con.prepareStatement(q2);
            ps2.setInt(1, userId);
            ps2.setString(2, address);
            ps2.setString(3, aadhar_no);
            ps2.executeUpdate();
        } else if ("Market Agent".equals(role)) {
            String q3 = "INSERT INTO market_agents (user_id, agency_name) VALUES (?, ?)";
            PreparedStatement ps3 = con.prepareStatement(q3);
            ps3.setInt(1, userId);
            ps3.setString(2, agencyName);
            ps3.executeUpdate();
        }

        con.commit();
        System.out.println("\nSignup Successful as " + role + "!");

        Session.currentUserId = userId;
        Session.currentRole = role;

        switch (role) {
            case "Farmer":
                Farmer.farmerMenu(userId);
                break;
            case "Market Agent":
                MarketAgentMenu.agentMenu(userId);
                break;
            
            default:
                System.out.println("Role Not Recognized");
        }

    } catch (Exception e) {
        System.out.println("Error during signup: " + e.getMessage());
        e.printStackTrace();
    }
}

    static void login() {
    System.out.println("-----------------------------------------");
    System.out.println("               LOGIN ");
    System.out.println("-----------------------------------------");

    String role ;

    while (true) {
        System.out.println("Select Role:");
        System.out.println("1. Farmer");
        System.out.println("2. Market Agent");
        System.out.println("3. Government Officer");
        System.out.println("4. Admin");
        System.out.print("Enter Role (1-4): ");

        String rInput = sc.nextLine();
        if (Validation.isBack(rInput)) return;

        int r;
        try {
            r = Integer.parseInt(rInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter a valid number (1–4).");
            continue;
        }

        switch (r) {
            case 1 -> role = "Farmer";
            case 2 -> role = "Market Agent";
            case 3 -> role = "Government Officer";
            case 4 -> role = "Admin";
            default -> {
                System.out.println("Invalid choice! Please enter 1-4 only.");
                continue; 
            }
        }
        break; 
    }

    System.out.println("You selected role: " + role);
    String email;
    while (true) {
        System.out.print("Email: ");
        email = sc.nextLine();
        if (Validation.isBack(email)) return;
        if (Validation.isValidEmail(email)) {
            break;
        } else {
            System.out.println("Invalid Email! Email should contain '.' and '@'");
        }
    }

    System.out.print("Password: ");
    String pass = sc.nextLine();
    if (Validation.isBack(pass)) return;

    try (Connection con = DatabaseConnection.getConnection()) {
        String q = "SELECT * FROM users WHERE email=? AND password=? AND role=?";
        PreparedStatement ps = con.prepareStatement(q);
        ps.setString(1, email);
        ps.setString(2, pass);
        ps.setString(3, role);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            int id = rs.getInt("user_id");
            System.out.println("\nLogin Success! Role: " + role);

            Session.currentUserId = id;
            Session.currentRole = role;

            switch (role) {
                case "Farmer" : 
                Farmer.farmerMenu(id);
                break;
                case "Market Agent":
                    int agentId = rs.getInt("user_id");
                    MarketAgentMenu.agentMenu(agentId);
                    break;
                case "Government Officer":
                    int officerId = rs.getInt("user_id");
                    GovernmentOfficer.officerMenu(officerId);
                    break;
                case "Admin" :
                 Admin.adminMenu();
                 break;
                default :
                 System.out.println("Role not recognized!");
                 break;
            }
        } else {
            System.out.println("Invalid Email/Password/Role combination!");
        }

    } catch (Exception e) {
        System.out.println("Error during login: " + e.getMessage());
    }
}
    public static void registerForScheme(int userId) {
    
    System.out.println("--------------------------------------------------");
    System.out.println("        SCHEME REGISTRATION PORTAL");
    System.out.println("--------------------------------------------------");

    if (!"Farmer".equalsIgnoreCase(Session.currentRole)) {
        System.out.println("Please login as a Farmer to register for schemes!");
        return;
    }

    try (Connection con = DatabaseConnection.getConnection()) {

        String checkFarmer = "SELECT farmer_id FROM farmers WHERE user_id = ?";
        PreparedStatement ps = con.prepareStatement(checkFarmer);
        ps.setInt(1, Session.currentUserId);
        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            System.out.println("You are not yet registered as a Farmer. Please complete farmer registration first.");
            return;
        }

        int farmerId = rs.getInt("farmer_id");

        Scanner sc = new Scanner(System.in);
        System.out.print("Do you want to see your previous scheme requests? (yes/no): ");
        String seeOld = sc.nextLine();
        if (Validation.isBack(seeOld)) return;

        if (seeOld.equalsIgnoreCase("yes")) {
            String checkOldRequests = """
                SELECT sr.scheme_id, sr.status, sr.apply_date
                FROM scheme_registrations sr
                WHERE sr.farmer_id = ?
            """;

            PreparedStatement oldPs = con.prepareStatement(checkOldRequests);
            oldPs.setInt(1, farmerId);
            ResultSet oldRs = oldPs.executeQuery();

            System.out.println("--------------------------------------------------");
            System.out.println("          YOUR PREVIOUS SCHEME REQUESTS");
            System.out.println("--------------------------------------------------");
            System.out.printf("%-10s %-15s %-20s%n", "Scheme ID", "Status", "Date");
            System.out.println("--------------------------------------------------");

            boolean found = false;
            while (oldRs.next()) {
                found = true;
                System.out.printf("%-10d %-15s %-20s%n",
                        oldRs.getInt("scheme_id"),
                        oldRs.getString("status"),
                        oldRs.getString("apply_date"));
            }

            if (!found) {
                System.out.println("No previous requests found.");
            }
            System.out.println("--------------------------------------------------");
        }

        System.out.println("\nAvailable Schemes You Are Eligible For:");
        Farmer.checkAndInsertEligibleSchemes( farmerId);

        System.out.print("\nDo you want to apply for a new scheme? (yes/no): ");
        String choice = sc.nextLine();
        if (Validation.isBack(choice)) return;

        if (!choice.equalsIgnoreCase("yes")) {
            System.out.println("Returning to Farmer Menu...");
            return;
        }

        System.out.print("Enter Scheme ID to apply for: ");
        String schemeIdInput = sc.nextLine();
        if (Validation.isBack(schemeIdInput)) return;
        int schemeId = Integer.parseInt(schemeIdInput);

        String checkExisting = "SELECT * FROM scheme_registrations WHERE farmer_id=? AND scheme_id=?";
        PreparedStatement check = con.prepareStatement(checkExisting);
        check.setInt(1, farmerId);
        check.setInt(2, schemeId);
        ResultSet exist = check.executeQuery();

        if (exist.next()) {
            System.out.println("You have already applied for this scheme. Please wait for approval.");
            return;
        }

        String checkEligibility = """
            SELECT COALESCE(is_eligible, FALSE) AS is_eligible
            FROM scheme_eligibility 
            WHERE farmer_id=? AND scheme_id=?
        """;
        PreparedStatement psElig = con.prepareStatement(checkEligibility);
        psElig.setInt(1, farmerId);
        psElig.setInt(2, schemeId);
        ResultSet rsElig = psElig.executeQuery();

        boolean isEligible = false;
        if (rsElig.next()) {
            isEligible = rsElig.getBoolean("is_eligible");
        }

        String insertQuery = "INSERT INTO scheme_registrations (farmer_id, scheme_id, status) VALUES (?, ?, ?)";
        PreparedStatement insertPs = con.prepareStatement(insertQuery);
        insertPs.setInt(1, farmerId);
        insertPs.setInt(2, schemeId);

        if (isEligible) {
            insertPs.setString(3, "Pending");
            insertPs.executeUpdate();
            System.out.println("Scheme application submitted successfully! Waiting for approval.");
        } else {
            insertPs.setString(3, "Rejected");
            insertPs.executeUpdate();
            System.out.println("You are not eligible for this scheme. Request automatically rejected.");
        }

    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
        e.printStackTrace();
    }
}
 }