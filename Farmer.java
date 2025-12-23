import java.sql.*;
import java.util.Random;
import java.util.Scanner;

public class Farmer {
    private int userId;
    public static Scanner sc = new Scanner(System.in);

    public Farmer() {}
    public Farmer(int userId) {
        this.userId = userId;
    }

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        String URL = "jdbc:mysql://localhost:3306/agriculture_db";
        String USER = "root";
        String PASS = "Palak@1234567";
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private int getFarmerIdFromUserId(int userId) {
    try (Connection con = DatabaseConnection.getConnection()) {
        String query = "SELECT farmer_id FROM farmers WHERE user_id = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt("farmer_id");
        }
    } catch (Exception e) {
        System.out.println("Error fetching farmer ID: " + e.getMessage());
    }
    return 0;
}
    private int generateUniquePlotId(Connection con) throws SQLException {
    Random random = new Random();
    int plotId;
    boolean exists;

    do {
        plotId = 100 + random.nextInt(900);
        String checkSql = "SELECT COUNT(*) FROM plots WHERE plot_id = ?";
        PreparedStatement ps = con.prepareStatement(checkSql);
        ps.setInt(1, plotId);
        ResultSet rs = ps.executeQuery();
        rs.next();
        exists = rs.getInt(1) > 0; 
    } while (exists);

    return plotId;
}

     public int registerPlot() {
    try (Connection con = DatabaseConnection.getConnection()) {
        System.out.print("Enter Plot Location: ");
        String location = sc.nextLine();
        if (Validation.isBack(location)) return -1;

        System.out.print("Enter Plot Size (in acres): ");
        String sizeInput = sc.nextLine();
        if (Validation.isBack(sizeInput)) return -1;
        double size= Double.parseDouble(sizeInput);

        int farmerId = 0;
        String query = "SELECT farmer_id FROM farmers WHERE user_id = ?";
        PreparedStatement ps1 = con.prepareStatement(query);
        ps1.setInt(1, userId);
        ResultSet rs = ps1.executeQuery();
        if (rs.next()) {
            farmerId = rs.getInt("farmer_id");
        } else {
            System.out.println("Farmer not found for this user!");
            return -1;
        }

        int plotId = generateUniquePlotId(con);

        String sql = "INSERT INTO plots (plot_id, farmer_id, location, size) VALUES (?,?,?,?)";
        PreparedStatement ps2 = con.prepareStatement(sql);
        ps2.setInt(1, plotId);
        ps2.setInt(2, farmerId);
        ps2.setString(3, location);
        ps2.setString(4, sizeInput);
        ps2.executeUpdate();

        System.out.println("Plot Registered Successfully! Plot ID: " + plotId);
        return plotId;

    } catch (Exception e) {
        System.out.println("Error in plot registration: " + e.getMessage());
        e.printStackTrace();
    }
    return -1;
}

   public void registerCrop() {
    try (Connection con = getConnection()) {
        FarmerPdf farmerPdf= new FarmerPdf();

        String sqlPlots = "SELECT plot_id, location, size FROM plots WHERE farmer_id=?";
        PreparedStatement psPlots = con.prepareStatement(sqlPlots);
        psPlots.setInt(1, getFarmerIdFromUserId(userId));
        ResultSet rsPlots = psPlots.executeQuery();

        System.out.println("========== Your Plots ==========");
        while (rsPlots.next()) {
            System.out.println("Plot ID: " + rsPlots.getInt("plot_id") +
                               " | Location: " + rsPlots.getString("location") +
                               " | Size: " + rsPlots.getDouble("size") + " acres");
        }
        System.out.println("================================");

        System.out.print("Enter Plot ID to register crop in: ");
        String plotInput = sc.nextLine();
        if (Validation.isBack(plotInput)) return;
        int plotId=Integer.parseInt(plotInput);

        String sqlPlotSize = "SELECT size FROM plots WHERE plot_id=?";
        PreparedStatement psPlotSize = con.prepareStatement(sqlPlotSize);
        psPlotSize.setInt(1, plotId);
        ResultSet rsPlotSize = psPlotSize.executeQuery();
        double plotSize = 0;
        if (rsPlotSize.next()) {
            plotSize = rsPlotSize.getDouble("size");
        } else {
            System.out.println("Invalid Plot ID!");
            return;
        }

        double remainingSize = plotSize;

        System.out.println("\nTotal plot size: " + plotSize + " acres");

        while (remainingSize > 0) {
            System.out.println("\n========= Crop Registration Menu =========");
            System.out.println("1. Wheat");
            System.out.println("2. Corn");
            System.out.println("3. Rice");
            System.out.println("4. Gram");
            System.out.println("5. Soyabean");
            System.out.println("6. Stop registering crops (leave remaining land empty)");
            System.out.println("Remaining plot size: " + remainingSize + " acres");
            System.out.print("Choose an option (1-6): ");

            String choiceInput=sc.nextLine();
            if (Validation.isBack(choiceInput)) return ;
            if (!Validation.isValidNumeric(choiceInput)) {
           System.out.println("Invalid input! Please enter numbers only.");
           continue;
}
            int choice = Integer.parseInt(choiceInput);
            
            if (choice == 6) {
                System.out.println("Registration stopped. " + remainingSize + " acres left unused.");
                break;
            }

            String cropName = "";
            switch (choice) {
                case 1 -> cropName = "Wheat";
                case 2 -> cropName = "Corn";
                case 3 -> cropName = "Rice";
                case 4 -> cropName = "Gram";
                case 5 -> cropName = "Soyabean";
                default -> {
                    System.out.println("Invalid choice!");
                    continue;
                }
            }

            System.out.print("Enter size for " + cropName + " (in acres): ");
                String cropSizeInput = sc.nextLine();
                if (Validation.isBack(cropSizeInput)) return;
                if (!Validation.isValidNumeric(choiceInput)) {
                System.out.println("Invalid input! Please enter numbers only.");
                continue;
}
                double cropSize = Double.parseDouble(cropSizeInput);

            if (cropSize > remainingSize) {
                System.out.println("You can't allocate more than remaining plot size!");
                continue;
            }

            String sql = "INSERT INTO crops (plot_id, user_id, crop_name, crop_size, registration_date) " +
                         "VALUES (?, ?, ?, ?, CURDATE())";
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, plotId);
            ps.setInt(2, userId);
            ps.setString(3, cropName);
            ps.setDouble(4, cropSize);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int cropId = rs.getInt(1);
                System.out.println("Crop Registered Successfully!");
                System.out.println("Crop ID: " + cropId + " | Crop: " + cropName + " | Size: " + cropSize + " acres");
            }

            remainingSize -= cropSize;
        }

        System.out.println("\nCrop registration completed for Plot ID: " + plotId);
        System.out.println("==============================================");

        String sqlShowCrops = "SELECT crop_id, crop_name, crop_size, registration_date FROM crops WHERE plot_id=?";
        PreparedStatement psShow = con.prepareStatement(sqlShowCrops);
        psShow.setInt(1, plotId);
        ResultSet rsShow = psShow.executeQuery();

        System.out.println("\nRegistered Crops for Plot ID " + plotId + ":");
        while (rsShow.next()) {
            System.out.println("Crop ID: " + rsShow.getInt("crop_id") +
                               " | Crop: " + rsShow.getString("crop_name") +
                               " | Size: " + rsShow.getDouble("crop_size") + " acres" +
                               " | Date: " + rsShow.getDate("registration_date"));
        }

    } catch (Exception e) {
        System.out.println("Error in crop registration: " + e.getMessage());
        e.printStackTrace();
    }     int farmerId = getFarmerIdFromUserId(userId);
          FarmerPdf pdf = new FarmerPdf();
          pdf.viewFarmerPlotsAndCrops(userId);
}

    public void viewFarmerPlotsAndCropsDetails() {
    try (Connection con = DatabaseConnection.getConnection()) {

        String sqlFarmer = "SELECT farmer_id FROM farmers WHERE user_id = ?";
        PreparedStatement psFarmer = con.prepareStatement(sqlFarmer);
        psFarmer.setInt(1, userId);
        ResultSet rsFarmer = psFarmer.executeQuery();

        if (!rsFarmer.next()) {
            System.out.println("Farmer not found for this user!");
            return;
        }
        int farmerId = rsFarmer.getInt("farmer_id");

        String sqlPlots = "SELECT plot_id, location, size FROM plots WHERE farmer_id = ?";
        PreparedStatement psPlots = con.prepareStatement(sqlPlots);
        psPlots.setInt(1, farmerId);
        ResultSet rsPlots = psPlots.executeQuery();

        System.out.println("\nYour Plots and Crops Information");

        boolean hasPlots = false;
        while (rsPlots.next()) {
            hasPlots = true;
            int plotId = rsPlots.getInt("plot_id");
            String location = rsPlots.getString("location");
            double size = rsPlots.getDouble("size");

            System.out.println("\n============================================================");
            System.out.printf("Plot ID: %-5d | Location: %-15s | Size: %.2f acres%n",
                    plotId, location, size);
            System.out.println("------------------------------------------------------------");
            System.out.printf("%-10s %-15s %-15s %-15s%n",
                    "Crop ID", "Crop Name", "Crop Size(ac)", "Registered On");
            System.out.println("------------------------------------------------------------");

            String sqlCrops = "SELECT crop_id, crop_name, crop_size, registration_date " +
                              "FROM crops WHERE plot_id = ?";
            PreparedStatement psCrops = con.prepareStatement(sqlCrops);
            psCrops.setInt(1, plotId);
            ResultSet rsCrops = psCrops.executeQuery();

            boolean hasCrops = false;
            while (rsCrops.next()) {
                hasCrops = true;
                System.out.printf("%-10d %-15s %-15.2f %-15s%n",
                        rsCrops.getInt("crop_id"),
                        rsCrops.getString("crop_name"),
                        rsCrops.getDouble("crop_size"),
                        rsCrops.getDate("registration_date"));
            }

            if (!hasCrops) {
                System.out.println("No crops registered in remaining plot.");
            }
            System.out.println("============================================================");
        }

        if (!hasPlots) {
            System.out.println("You don't have any registered plots yet!");
        }

    } catch (Exception e) {
        System.out.println("Error fetching plots and crops: " + e.getMessage());
        e.printStackTrace();
    }
}

    public void uploadHarvest() {
    try (Connection con = getConnection()) {
        boolean more = true;

        System.out.println("-----------------------------------");
        System.out.println("         HARVEST UPLOAD ");
        System.out.println("------------------------------------");

        String showQuery = "SELECT crop_id, crop_name, crop_size FROM crops WHERE user_id = ?";
        PreparedStatement psShow = con.prepareStatement(showQuery);
        psShow.setInt(1, userId);
        ResultSet rs = psShow.executeQuery();

        System.out.println("\nYour Registered Crops:");
        boolean hasCrop = false;
        while (rs.next()) {
            hasCrop = true;
            int cid = rs.getInt("crop_id");
            String cropName = rs.getString("crop_name");
            double size = rs.getDouble("crop_size");

            System.out.printf("Crop ID: %d | Name: %s | Size: %.2f acre%n", cid, cropName, size);
        }

        if (!hasCrop) {
            System.out.println("You don't have any registered crops yet!");
            return;
        }

        while (more) {
            String cropIdInput;
            int cropId;
            while (true) {
                System.out.print("\nEnter Crop ID to upload harvest: ");
                cropIdInput = sc.nextLine();
                if (Validation.isBack(cropIdInput)) return;

                if (!Validation.isValidNumeric(cropIdInput)) {
                    System.out.println("Invalid input! Please enter numbers only.");
                    continue;
                }
                cropId = Integer.parseInt(cropIdInput);
                break;
            }

            String checkSql = "SELECT harvest_data FROM crops WHERE crop_id = ? AND user_id = ?";
            PreparedStatement psCheck = con.prepareStatement(checkSql);
            psCheck.setInt(1, cropId);
            psCheck.setInt(2, userId);
            ResultSet rsCheck = psCheck.executeQuery();

            if (!rsCheck.next()) {
                System.out.println("Invalid Crop ID (not found or not yours). Try again.");
                continue;
            }

            String existingHarvest = rsCheck.getString("harvest_data");
            if (existingHarvest != null && !existingHarvest.trim().isEmpty()) {
                System.out.println("Harvest already uploaded for this crop. Choose another one.");
                continue;
            }

            String harvestData;
            while (true) {
                System.out.print("Enter Harvest Details: ");
                harvestData = sc.nextLine();
                if (Validation.isBack(harvestData)) return;

                if (harvestData.trim().isEmpty()) {
                    System.out.println("Harvest details cannot be empty!");
                    continue;
                }
                break;
            }

            String sql = "UPDATE crops SET harvest_data=? WHERE crop_id=? AND user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, harvestData);
            ps.setInt(2, cropId);
            ps.setInt(3, userId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Harvest Data Uploaded Successfully for Crop ID: " + cropId);
            } else {
                System.out.println("Failed to upload harvest. Please try again.");
            }

            String ans;
            while (true) {
                System.out.print("\nDo you want to upload for another crop? (yes/no): ");
                ans = sc.nextLine();
                if (Validation.isBack(ans)) return;

                if (!Validation.isValidYesNo(ans)) {
                    System.out.println("Invalid input! Please enter only 'yes' or 'no'.");
                    continue;
                }
                break;
            }

            if (!ans.equalsIgnoreCase("yes")) {
                more = false;
                System.out.println("Returning to Farmer Menu...");
            }
        }

    } catch (Exception e) {
        System.out.println("Error while uploading harvest: " + e.getMessage());
    }
}


   public static void checkAndInsertEligibleSchemes(int farmerId) {
    try (Connection con = getConnection()) {

        String deleteOld = "DELETE FROM scheme_eligibility WHERE farmer_id = ?";
        PreparedStatement del = con.prepareStatement(deleteOld);
        del.setInt(1, farmerId);
        del.executeUpdate();

        String getSchemes = "SELECT scheme_id, title, eligibility_criteria, description, subsidy_amount FROM schemes";
        PreparedStatement ps = con.prepareStatement(getSchemes);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            int schemeId = rs.getInt("scheme_id");
            String criteria = rs.getString("eligibility_criteria");
            boolean eligible = false;

            if (criteria == null || criteria.equalsIgnoreCase("All registered farmers.")) {
                eligible = true;
            } else if (criteria.toLowerCase().contains("small") || criteria.toLowerCase().contains("marginal")) {
                eligible = true;
            } else if (criteria.toLowerCase().contains("up to 5 hectares") || criteria.toLowerCase().contains("up to 2 hectares")) {
                eligible = true;
            }

            String insert = "INSERT INTO scheme_eligibility (scheme_id, farmer_id, is_eligible) VALUES (?, ?, ?)";
            PreparedStatement ps2 = con.prepareStatement(insert);
            ps2.setInt(1, schemeId);
            ps2.setInt(2, farmerId);
            ps2.setBoolean(3, eligible);
            ps2.executeUpdate();
        }

        String showEligible = """
            SELECT s.scheme_id, s.title, s.description, s.subsidy_amount
            FROM schemes s
            JOIN scheme_eligibility e ON s.scheme_id = e.scheme_id
            WHERE e.farmer_id = ? AND e.is_eligible = TRUE
        """;
        PreparedStatement psShow = con.prepareStatement(showEligible);
        psShow.setInt(1, farmerId);
        ResultSet rsShow = psShow.executeQuery();

        System.out.println("\n--------------------------------------------------");
        System.out.println("Available Schemes You Are Eligible For:");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("%-10s %-25s %-40s %-10s%n", "Scheme ID", "Scheme Title", "Description", "Subsidy");
        System.out.println("--------------------------------------------------------------------------------");

        boolean found = false;
        while (rsShow.next()) {
            found = true;
            String desc = rsShow.getString("description");
            System.out.printf("%-10d %-25s %-40s %-10.2f%n",
                    rsShow.getInt("scheme_id"),
                    rsShow.getString("title"),
                    desc.length() > 38 ? desc.substring(0, 35) + "..." : desc,
                    rsShow.getDouble("subsidy_amount"));
        }

        if (!found) {
            System.out.println("No eligible schemes found for you.");
        }

        System.out.println("------------------------------------------------------------------------");

    } catch (Exception e) {
        System.out.println("Error checking eligibility: " + e.getMessage());
    }
}
   public void sellCrop() {
    try (Connection con = getConnection()) {
        int farmerId = getFarmerIdFromUserId(userId);

        System.out.println("----------------------------------");
        System.out.println("        SELL YOUR CROPS ");
        System.out.println("----------------------------------");

        String sql = "SELECT crop_id, crop_name, crop_size FROM crops WHERE user_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();

        boolean hasCrop = false;
        System.out.println("\nYour Registered Crops:");
        while (rs.next()) {
            hasCrop = true;
            System.out.printf("Crop ID: %d | Name: %s | Size: %.2f acres%n",
                    rs.getInt("crop_id"),
                    rs.getString("crop_name"),
                    rs.getDouble("crop_size"));
        }

        if (!hasCrop) {
            System.out.println("You don't have any crops registered to sell!");
            return;
        }

        int cropId;
        String cropIdInput;
        while (true) {
            System.out.print("\nEnter Crop ID to sell: ");
            cropIdInput = sc.nextLine();
            if (Validation.isBack(cropIdInput)) return;

            if (!Validation.isValidNumeric(cropIdInput)) {
                System.out.println("Invalid input! Please enter numbers only.");
                continue;
            }
            cropId = Integer.parseInt(cropIdInput);
            break;
        }

        String checkCrop = "SELECT crop_name FROM crops WHERE crop_id = ? AND user_id = ?";
        PreparedStatement psCheck = con.prepareStatement(checkCrop);
        psCheck.setInt(1, cropId);
        psCheck.setInt(2, userId);
        ResultSet rsCheck = psCheck.executeQuery();

        if (!rsCheck.next()) {
            System.out.println("Invalid Crop ID or not your crop!");
            return;
        }

        String cropName = rsCheck.getString("crop_name");

        String qtyInput;
        double quantity;
        while (true) {
            System.out.print("Enter quantity (in quintals or kg): ");
            qtyInput = sc.nextLine();
            if (Validation.isBack(qtyInput)) return;

            try {
                quantity = Double.parseDouble(qtyInput);
                if (quantity <= 0) {
                    System.out.println("Quantity must be greater than 0!");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number! Please enter numeric value only.");
            }
        }

        String insertSql = "INSERT INTO crop_sales_requests (crop_id, farmer_id, crop_name, quantity, status) VALUES (?, ?, ?, ?, 'Pending')";
        PreparedStatement psInsert = con.prepareStatement(insertSql);
        psInsert.setInt(1, cropId);
        psInsert.setInt(2, farmerId);
        psInsert.setString(3, cropName);
        psInsert.setDouble(4, quantity);

        int rows = psInsert.executeUpdate();
        if (rows > 0) {
            System.out.println("Crop sell request sent successfully!");
            System.out.println("Your request is now pending for Market Agent approval.");
        } else {
            System.out.println("Failed to send crop sell request. Try again later.");
        }

    } catch (Exception e) {
        System.out.println("Error while sending crop sell request: " + e.getMessage());
    }
}


static void farmerMenu(int id) {
    Farmer farmer = new Farmer(id);
    
    while (true) {
    System.out.println("-----------------------------------------");
    System.out.println("           Farmer Menu ");
    System.out.println("-----------------------------------------");
    System.out.println("1. Register Plot");
    System.out.println("2. Register Crop");
    System.out.println("3. View your details");
    System.out.println("4. Registration for scheme");
    System.out.println("5. Upload Harvest");
    System.out.println("6. Check Market Prices");
    System.out.println("7. Sell crop");
    System.out.println("8. Go Back");
    System.out.print("Select Option: "); 
    String choiceInput = sc.nextLine();

    if (Validation.isBack(choiceInput)) return;

    if (!Validation.isValidNumeric(choiceInput)) {
    System.out.println("Invalid input! Please enter numbers only (1-8).");
    continue;
}
    int choice = Integer.parseInt(choiceInput);

    switch (choice) {
        case 1:
            System.out.println("Farmer selected option: Register Plot");
            farmer.registerPlot();
            break;
        case 2:
            System.out.println("Farmer selected option: Register Crop");
            farmer.registerCrop();
            break;
        case 3:
            System.out.println("Farmer selected option: View his details");
            farmer.viewFarmerPlotsAndCropsDetails();
            break;
        case 4:
            System.out.println("Farmer selected option: Registration for Scheme");
            Session session = new Session();
            if (session.currentUserId != -1 && "Farmer".equalsIgnoreCase(session.currentRole)) {
                Main.registerForScheme(session.currentUserId);
            } else {
                System.out.println("Please login as a Farmer to register for schemes!");
            }
            break;
        case 5:
            System.out.println("Farmer selected option: Upload Harvest");
            farmer.uploadHarvest();
            break;
        case 6:
            System.out.println("Farmer selected option: Check Market Prices");
            try (Connection con = DatabaseConnection.getConnection()) {
                MarketAgentMenu.viewCurrentPrices(con);
            } catch (Exception e) {
                System.out.println("Error while checking market prices: " + e.getMessage());
            }
            break;
        case 7:
           System.out.println("Farmer selected option: Sell Crop");
           farmer.sellCrop();
           break;
        case 8:
            System.out.println("Returning to main menu...");
            return;
        default:
            System.out.println("Invalid Option! Please select between 1-7.");
    }
}

}
    }
