import java.sql.*;
import java.util.Scanner;
class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/agriculture_db";
    private static final String USER = "root";
    private static final String PASS = "1234";

   public static Connection getConnection() throws SQLException {
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
    } catch (ClassNotFoundException e) {
        System.out.println("MySQL Driver not found!");
    }
    return DriverManager.getConnection(URL, USER, PASS);
}

}

public class MarketAgentMenu {

    public static Scanner sc = new Scanner(System.in);
    public static void agentMenu(int agentId) {
        try (Connection con = DatabaseConnection.getConnection()) {
            while (true) {
                System.out.println("\n=======================================");
                System.out.println("        Welcome to Market Agent Menu ");
                System.out.println("=======================================");
                System.out.println("1. View Current Market Prices");
                System.out.println("2. Post New Market Prices");
                System.out.println("3. Update Market Prices");
                System.out.println("4. Verify / Reject Crop Sale Requests");
                System.out.println("5. Facilitate Sale Orders");
                System.out.println("6. Go Back");
                System.out.print(" Enter your choice: ");
                String choiceInput = sc.nextLine();
                if (Validation.isBack(choiceInput)) return;

                if (!Validation.isValidNumeric(choiceInput)) {
                    System.out.println(" Invalid input! Enter number between 1 and 7.");
                    continue;
                }
                int choice = Integer.parseInt(choiceInput);

                switch (choice) {
                    case 1 -> viewCurrentPrices(con);
                    case 2 -> postMarketPrice(con,sc,agentId);
                    case 3 -> updateMarketPrice(con);
                    case 4 -> verifyAndProcessRequests(con);  
                    case 5 -> facilitateSaleOrder(con);
                    case 6 -> {
                        System.out.println(" Logging out from Market Agent Menu...");
                        return;
                    }
                    default -> System.out.println(" Invalid choice! Try again.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error in agentMenu: " + e.getMessage());
        }
    }

   
    public static void viewCurrentPrices(Connection conn) {
        System.out.println("\n=== CURRENT MARKET PRICES ===");
        String query = "SELECT crop_name, quality, mandi_price, society_price, warehouse_price, date FROM market_prices ORDER BY crop_name, quality";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            System.out.println("---------------------------------------------------------------------");
            System.out.println("Crop Name | Quality | Mandi Price | Society Price | Warehouse Price | Date");
            System.out.println("---------------------------------------------------------------------");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-10s | %-7s | %-11.2f | %-13.2f | %-15.2f | %s%n",
                        rs.getString("crop_name"),
                        rs.getString("quality"),
                        rs.getDouble("mandi_price"),
                        rs.getDouble("society_price"),
                        rs.getDouble("warehouse_price"),
                        rs.getDate("date").toString());
            }
            if (!found) System.out.println("No market prices available.");
            System.out.println("---------------------------------------------------------------------");
        } catch (SQLException e) {
            System.out.println("Error viewing prices: " + e.getMessage());
        }
    }

    public static void postMarketPrice(Connection con, Scanner sc, int agentId) throws SQLException {
    System.out.println("\n=== POST NEW MARKET PRICE ===");

    boolean addMoreCrops = true;

    while (addMoreCrops) {
        System.out.print("\nEnter Crop Name: ");
        String crop = sc.nextLine();
        if (Validation.isBack(crop)) return;

        String[] qualities = {"High", "Medium", "Low"};

        for (String q : qualities) {
            System.out.println("\n--- Enter Prices for " + crop + " (" + q + " Quality) ---");

            System.out.print("Do you want to enter Mandi Price for " + q + "? (yes/no): ");
            String input = sc.nextLine();
            if (Validation.isBack(input)) return;
            while (!Validation.isValidYesNo(input)) {
                System.out.print("Please enter 'yes' or 'no': ");
                input = sc.nextLine();
            }
            double mandi = 0;
            if (input.equalsIgnoreCase("yes")) {
                System.out.print("Enter Mandi Price: ");
                mandi = sc.nextDouble();
                sc.nextLine();
            }

            System.out.print("Do you want to enter Society Price for " + q + "? (yes/no): ");
            input = sc.nextLine();
           if (Validation.isBack(input)) return;
            while (!Validation.isValidYesNo(input)) {
                System.out.print("Please enter 'yes' or 'no': ");
                input = sc.nextLine();
            }
            double society = 0;
            if (input.equalsIgnoreCase("yes")) {
                System.out.print("Enter Society Price: ");
                society = sc.nextDouble();
                sc.nextLine();
            }

            System.out.print("Do you want to enter Warehouse Price for " + q + "? (yes/no): ");
            input = sc.nextLine();
            if (Validation.isBack(input)) return;
            while (!Validation.isValidYesNo(input)) {
                System.out.print("Please enter 'yes' or 'no': ");
                input = sc.nextLine();
            }
            double warehouse = 0;
            if (input.equalsIgnoreCase("yes")) {
                System.out.print("Enter Warehouse Price: ");
                warehouse = sc.nextDouble();
                sc.nextLine();
            }

            String query = "INSERT INTO market_prices (agent_id, crop_name, quality, mandi_price, society_price, warehouse_price, date) VALUES (?,?,?,?,?,?,CURDATE())";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, agentId);
            ps.setString(2, crop);
            ps.setString(3, q);
            ps.setDouble(4, mandi);
            ps.setDouble(5, society);
            ps.setDouble(6, warehouse);

            int row = ps.executeUpdate();
            if (row > 0) {
                System.out.println(" " + crop + " (" + q + ") price added successfully!");
            } else {
                System.out.println(" Failed to add price for " + crop + " (" + q + ")");
            }
        }

        System.out.println("\n All quality prices for " + crop + " added successfully!");

        System.out.print("\nDo you want to add prices for another crop? (yes/no): ");
        String more = sc.nextLine();
        if (Validation.isBack(more)) return;
        while (!Validation.isValidYesNo(more)) {
            System.out.print("Please enter 'yes' or 'no': ");
            more = sc.nextLine();
        }

        if (!more.equalsIgnoreCase("yes")) {
            addMoreCrops = false;
        }
    }

    System.out.println("\n All crop price entries completed successfully!");
}


    public static void updateMarketPrice(Connection con) {
        System.out.println("\n=== UPDATE MARKET PRICE ===");
        try {
            String showSql = "SELECT DISTINCT crop_name FROM market_prices";
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(showSql)) {
                System.out.println("\nAvailable Crops:");
                while (rs.next()) System.out.println("- " + rs.getString("crop_name"));
            }

            System.out.print("\nEnter crop name to update: ");
            String cropName = sc.nextLine();
            if (Validation.isBack(cropName)) return;

            String showQualityQuery = "SELECT crop_name, quality, mandi_price, society_price, warehouse_price FROM market_prices WHERE crop_name = ?";
            try (PreparedStatement psShow = con.prepareStatement(showQualityQuery)) {
                psShow.setString(1, cropName);
                try (ResultSet rsShow = psShow.executeQuery()) {
                    boolean found = false;
                    System.out.println("\n----------------------------------------------------------------");
                    System.out.println("| Crop Name  | Quality | Mandi Price | Society Price | Warehouse Price |");
                    System.out.println("----------------------------------------------------------------");
                    while (rsShow.next()) {
                        found = true;
                        System.out.printf("| %-10s | %-7s | %-11.2f | %-13.2f | %-15.2f |%n",
                                rsShow.getString("crop_name"),
                                rsShow.getString("quality"),
                                rsShow.getDouble("mandi_price"),
                                rsShow.getDouble("society_price"),
                                rsShow.getDouble("warehouse_price"));
                    }
                    System.out.println("----------------------------------------------------------------");
                    if (!found) {
                        System.out.println("No records for this crop.");
                        return;
                    }
                }
            }

            System.out.print("\nEnter quality to update (Low/Medium/High): ");
            String qualityToUpdate = sc.nextLine();
            if (Validation.isBack(qualityToUpdate)) return;

            String selectQuery = "SELECT mandi_price, society_price, warehouse_price FROM market_prices WHERE crop_name = ? AND quality = ?";
            try (PreparedStatement psSelect = con.prepareStatement(selectQuery)) {
                psSelect.setString(1, cropName);
                psSelect.setString(2, qualityToUpdate);
                try (ResultSet rsSelected = psSelect.executeQuery()) {
                    if (!rsSelected.next()) {
                        System.out.println("No record found for this crop+quality.");
                        return;
                    }
                    double mandiPrice = rsSelected.getDouble("mandi_price");
                    double societyPrice = rsSelected.getDouble("society_price");
                    double warehousePrice = rsSelected.getDouble("warehouse_price");

                    if (askYes("Do you want to update Mandi Price? (yes/no): ")) {
                        mandiPrice = askForDouble("Enter new Mandi Price: ");
                    }
                    if (askYes("Do you want to update Society Price? (yes/no): ")) {
                        societyPrice = askForDouble("Enter new Society Price: ");
                    }
                    if (askYes("Do you want to update Warehouse Price? (yes/no): ")) {
                        warehousePrice = askForDouble("Enter new Warehouse Price: ");
                    }

                    String updateQuery = "UPDATE market_prices SET mandi_price=?, society_price=?, warehouse_price=?, date=CURDATE() WHERE crop_name=? AND quality=?";
                    try (PreparedStatement psUpdate = con.prepareStatement(updateQuery)) {
                        psUpdate.setDouble(1, mandiPrice);
                        psUpdate.setDouble(2, societyPrice);
                        psUpdate.setDouble(3, warehousePrice);
                        psUpdate.setString(4, cropName);
                        psUpdate.setString(5, qualityToUpdate);
                        int rows = psUpdate.executeUpdate();
                        if (rows > 0) System.out.println(" Updated successfully!");
                        else System.out.println(" Update failed.");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error updating prices: " + e.getMessage());
        }
    }

    private static boolean askYes(String prompt) {
        System.out.print(prompt);
        String ans = sc.nextLine();
        if (Validation.isBack(ans)) throw new RuntimeException("back");
        return ans.equalsIgnoreCase("yes");
    }

    private static double askForDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine();
            if (Validation.isBack(s)) throw new RuntimeException("back");
            try {
                double d = Double.parseDouble(s);
                if (d < 0) {
                    System.out.println("Value cannot be negative.");
                    continue;
                }
                return d;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

   
    public static void viewFarmerCropRequests(Connection con) {
    System.out.println("\n=== FARMER CROP SALE REQUESTS (Most Recent First) ===");

    String sql = """
        SELECT 
            csr.request_id,
            u.name AS farmer_name,
            csr.crop_name,
            csr.quantity,
            csr.status,
            csr.request_date
        FROM crop_sales_requests csr
        JOIN farmers f ON csr.farmer_id = f.farmer_id
        JOIN users u ON f.user_id = u.user_id
        ORDER BY csr.request_id
    """;

    try (Statement st = con.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

        System.out.println("-------------------------------------------------------------------------------");
        System.out.println("| Req ID | Farmer Name     | Crop Name       | Quantity | Status     | Date           |");
        System.out.println("-------------------------------------------------------------------------------");

        boolean has = false;
        while (rs.next()) {
            has = true;
            System.out.printf("| %-6d | %-15s | %-14s | %-8.2f | %-10s | %s |%n",
                    rs.getInt("request_id"),
                    rs.getString("farmer_name"),
                    rs.getString("crop_name"),
                    rs.getDouble("quantity"),
                    rs.getString("status"),
                    rs.getTimestamp("request_date").toString().split("\\.")[0]);
        }

        if (!has) {
            System.out.println("|                     No crop sale requests found!                          |");
        }
        System.out.println("-------------------------------------------------------------------------------");

    } catch (SQLException e) {
        System.out.println("Error while fetching crop sale requests: " + e.getMessage());
    }
}

public static void verifyAndProcessRequests(Connection con) {
    viewFarmerCropRequests(con);

    try {
        boolean keepProcessing = true;

        while (keepProcessing) {

            String pendingSql = """
                SELECT csr.request_id, f.farmer_id, u.user_id, u.name AS farmer_name,
                       csr.crop_name, csr.quantity, csr.status, csr.request_date
                FROM crop_sales_requests csr
                JOIN farmers f ON csr.farmer_id = f.farmer_id
                JOIN users u ON f.user_id = u.user_id
                WHERE csr.status = 'Pending'
                ORDER BY csr.request_id ASC
            """;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(pendingSql)) {

                System.out.println("\n--- Pending Crop Sale Requests ---");
                boolean hasPending = false;
                while (rs.next()) {
                    hasPending = true;
                    System.out.printf("RequestID: %d | Farmer: %s | Crop: %s | Qty: %.2f | Date: %s%n",
                            rs.getInt("request_id"),
                            rs.getString("farmer_name"),
                            rs.getString("crop_name"),
                            rs.getDouble("quantity"),
                            rs.getTimestamp("request_date").toString().split("\\.")[0]);
                }

                if (!hasPending) {
                    System.out.println("No pending requests at the moment.");
                    System.out.print("Enter 'back' to return or 'all' to view all requests: ");
                    String a = sc.nextLine();
                    if (Validation.isBack(a)) return;
                    if ("all".equalsIgnoreCase(a)) viewFarmerCropRequests(con);
                    return;
                }
            }

            System.out.print("\nEnter Request ID to process (or type 'back' to return): ");
            String requestIdInput = sc.nextLine();
            if (Validation.isBack(requestIdInput)) return;
            if (!Validation.isValidNumeric(requestIdInput)) {
                System.out.println("Invalid Request ID. Try again.");
                continue;
            }

            int requestId = Integer.parseInt(requestIdInput);

            String detailSql = """
                SELECT csr.request_id, f.farmer_id, u.user_id, u.name AS farmer_name,
                       csr.crop_name, csr.quantity, csr.status, csr.request_date
                FROM crop_sales_requests csr
                JOIN farmers f ON csr.farmer_id = f.farmer_id
                JOIN users u ON f.user_id = u.user_id
                WHERE csr.request_id = ?
            """;
            try (PreparedStatement ps = con.prepareStatement(detailSql)) {
                ps.setInt(1, requestId);
                try (ResultSet rsd = ps.executeQuery()) {

                    if (!rsd.next()) {
                        System.out.println("No request found with that Request ID.");

                        String fraudSql = "INSERT INTO fraud_log (user_id, description, date_flagged) VALUES (?, ?, CURDATE())";
                        try (PreparedStatement psFraud = con.prepareStatement(fraudSql)) {
                            psFraud.setInt(1, 0);
                            psFraud.setString(2, "Invalid Farmer ID tried during verify request (Request ID: " + requestId + ")");
                            psFraud.executeUpdate();
                        }

                        System.out.println(" Fraud detected! Logged in fraud_log table.");
                        continue;
                    }

                    int farmerId = rsd.getInt("farmer_id");
                    int userId = rsd.getInt("user_id");

                    System.out.println("\nRequest Details:");
                    System.out.println("Request ID: " + rsd.getInt("request_id"));
                    System.out.println("Farmer ID : " + farmerId);
                    System.out.println("Farmer Name: " + rsd.getString("farmer_name"));
                    System.out.println("Crop Name: " + rsd.getString("crop_name"));
                    System.out.println("Quantity: " + rsd.getDouble("quantity"));
                    System.out.println("Status: " + rsd.getString("status"));
                    System.out.println("Request Date: " + rsd.getTimestamp("request_date").toString().split("\\.")[0]);

                    System.out.print("\nType 'verify' to approve, 'reject' to decline, or 'skip' to skip: ");
                    String action = sc.nextLine();
                    if (Validation.isBack(action)) return;
                    if (action.equalsIgnoreCase("skip")) continue;
                    if (!action.equalsIgnoreCase("verify") && !action.equalsIgnoreCase("reject")) {
                        System.out.println("Invalid action. Use verify/reject/skip.");
                        continue;
                    }

                    String newStatus = action.equalsIgnoreCase("verify") ? "Verified" : "Rejected";

                    String updateSql = "UPDATE crop_sales_requests SET status = ? WHERE request_id = ?";
                    try (PreparedStatement psu = con.prepareStatement(updateSql)) {
                        psu.setString(1, newStatus);
                        psu.setInt(2, requestId);
                        int updated = psu.executeUpdate();
                        if (updated > 0) {
                            System.out.println("Request " + newStatus + " successfully.");
                        } else {
                            System.out.println("Failed to update request status.");
                        }
                    }
                }
            }

            System.out.print("\nDo you want to process next pending request? (yes/no): ");
            String nxt = sc.nextLine();
            if (Validation.isBack(nxt)) return;
            if (!nxt.equalsIgnoreCase("yes")) {
                System.out.println("Returning to previous menu...");
                keepProcessing = false;
            }
        }

    } catch (SQLException e) {
        System.out.println("Error while verifying requests: " + e.getMessage());
    }
}
public static void facilitateSaleOrder(Connection con) {
    try {
        System.out.println("\n=== FACILITATE SALE ORDER ===");

        System.out.print("Enter Farmer ID: ");
        String farmerIdInput = sc.nextLine();
        if (Validation.isBack(farmerIdInput)) return;
        if (!Validation.isValidNumeric(farmerIdInput)) {
            System.out.println("Invalid Farmer ID.");
            return;
        }
        int farmerId = Integer.parseInt(farmerIdInput);

        
        String farmerCheck = "SELECT user_id FROM farmers WHERE farmer_id = ?";
        boolean farmerExists = false;
        int userId = -1;
        try (PreparedStatement psCheck = con.prepareStatement(farmerCheck)) {
            psCheck.setInt(1, farmerId);
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next()) {
                    farmerExists = true;
                    userId = rs.getInt("user_id");
                }
            }
        }

        
        if (!farmerExists) {
            System.out.println("\n Fraud data detected — complaint sent to admin.");

            String fraudSql = "INSERT INTO fraud_log (user_id, description, date_flagged) VALUES (?, ?, CURDATE())";
            try (PreparedStatement psFraud = con.prepareStatement(fraudSql)) {
                psFraud.setNull(1, java.sql.Types.INTEGER); 
                psFraud.setString(2, "Invalid Farmer ID entered: " + farmerId);
                psFraud.executeUpdate();
            }
            return;
        }

        System.out.print("Enter Crop Name to Sell: ");
        String crop = sc.nextLine();
        if (Validation.isBack(crop)) return;

        System.out.print("Enter Crop Quality (Low/Medium/High): ");
        String quality = sc.nextLine();
        if (Validation.isBack(quality)) return;

       
        String verifyCheck = """
            SELECT status
            FROM crop_sales_requests
            WHERE farmer_id = ? AND crop_name = ?
        """;
        boolean cropExists = false;
        try (PreparedStatement psCheck = con.prepareStatement(verifyCheck)) {
            psCheck.setInt(1, farmerId);
            psCheck.setString(2, crop);
            try (ResultSet rsCheck = psCheck.executeQuery()) {
                if (rsCheck.next()) cropExists = true;
            }
        }

        if (!cropExists) {
            System.out.println(" Fraud data detected — complaint sent to admin.");

            String fraudSql = "INSERT INTO fraud_log (user_id, description, date_flagged) VALUES (?, ?, CURDATE())";
            try (PreparedStatement psFraud = con.prepareStatement(fraudSql)) {
                psFraud.setInt(1, userId); 
                psFraud.setString(2, "Unlisted crop entered: " + crop + " (Farmer ID: " + farmerId + ")");
                psFraud.executeUpdate();
            }
            return;
        }

        String priceQuery = "SELECT mandi_price, society_price, warehouse_price FROM market_prices WHERE crop_name = ? AND quality = ?";
        double mandiPrice = 0, societyPrice = 0, warehousePrice = 0;
        try (PreparedStatement ps = con.prepareStatement(priceQuery)) {
            ps.setString(1, crop);
            ps.setString(2, quality);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("No price found for this crop and quality.");
                    return;
                }
                mandiPrice = rs.getDouble("mandi_price");
                societyPrice = rs.getDouble("society_price");
                warehousePrice = rs.getDouble("warehouse_price");
            }
        }

        System.out.println("\nPrices Available:");
        System.out.println("Mandi: " + mandiPrice + " | Society: " + societyPrice + " | Warehouse: " + warehousePrice);

        System.out.print("Enter Buyer Name: ");
        String buyer = sc.nextLine();
        if (Validation.isBack(buyer)) return;

        System.out.print("Enter Quantity (kg): ");
        String qtyInput = sc.nextLine();
        if (Validation.isBack(qtyInput)) return;
        double qty = Double.parseDouble(qtyInput);

        System.out.print("Where do you want to sell? (mandi/society/warehouse): ");
        String sellPlace = sc.nextLine().toLowerCase();
        if (Validation.isBack(sellPlace)) return;

        double pricePerKg = switch (sellPlace) {
            case "mandi" -> mandiPrice;
            case "society" -> societyPrice;
            case "warehouse" -> warehousePrice;
            default -> {
                System.out.println("Invalid selection! Try again.");
                yield 0;
            }
        };
        if (pricePerKg == 0) return;

        double total = qty * pricePerKg;

        String insertSql = """
            INSERT INTO crop_sales (farmer_id, crop_name, quantity, price_per_quintal, total_amount, sale_location)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement psInsert = con.prepareStatement(insertSql)) {
            psInsert.setInt(1, farmerId);
            psInsert.setString(2, crop);
            psInsert.setDouble(3, qty);
            psInsert.setDouble(4, pricePerKg);
            psInsert.setDouble(5, total);
            psInsert.setString(6, sellPlace);
            psInsert.executeUpdate();
        }

        String updateSql = "UPDATE crop_sales_requests SET status = 'Completed' WHERE farmer_id = ? AND crop_name = ?";
        try (PreparedStatement psUpdate = con.prepareStatement(updateSql)) {
            psUpdate.setInt(1, farmerId);
            psUpdate.setString(2, crop);
            psUpdate.executeUpdate();
        }

        System.out.println("\n Sale Order Created Successfully and Recorded in Database!");
        System.out.println("Farmer ID   : " + farmerId);
        System.out.println("Crop        : " + crop);
        System.out.println("Buyer       : " + buyer);
        System.out.println("Quantity    : " + qty + " kg");
        System.out.println("Quality     : " + quality);
        System.out.println("Sold At     : " + sellPlace);
        System.out.println("Rate/kg     : " + pricePerKg);
        System.out.println("Total Amount: " + total);

    } catch (Exception e) {
        System.out.println("Error facilitating sale order: " + e.getMessage());
    }
}
}