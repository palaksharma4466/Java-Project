import java.io.FileOutputStream;
import java.sql.*;
import java.io.File;
import java.time.LocalDate;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

 class FarmerPdf {
    private static final String URL = "jdbc:mysql://localhost:3306/agriculture_db";
    private static final String USER = "root";
    private static final String PASS = "Palak@1234567";

    public static void generateFarmerPDF(int farmerId) {
    Document document = new Document();
    try {
        Connection con = DriverManager.getConnection(URL, USER, PASS);

        String query = "SELECT u.name, u.email, u.phone, f.address, f.adharr_no " +
                       "FROM farmers f JOIN users u ON f.user_id = u.user_id WHERE f.farmer_id = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, farmerId);
        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            System.out.println("Farmer not found!");
            return;
        }

        String farmerName = rs.getString("name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String address = rs.getString("address");
        String aadhaar = rs.getString("adharr_no");

        String fileName = "FarmerReport_" + farmerId +  ".pdf";
        PdfWriter.getInstance(document, new FileOutputStream(fileName));
        document.open();

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("FARMER REPORT", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph("Generated on: " + new java.util.Date()));
        document.add(new Paragraph("------------------------------------------------------------"));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("Farmer Name: " + farmerName));
        document.add(new Paragraph("Address: " + address));
        document.add(new Paragraph("Phone: " + phone));
        document.add(new Paragraph("Aadhaar No: " + aadhaar));
        document.add(new Paragraph("Email: " + email));
        document.add(new Paragraph("------------------------------------------------------------"));
        document.add(new Paragraph(" "));

        PreparedStatement psPlots = con.prepareStatement("SELECT * FROM plots WHERE farmer_id = ?");
        psPlots.setInt(1, farmerId);
        ResultSet plotRs = psPlots.executeQuery();

        while (plotRs.next()) {
            int plotId = plotRs.getInt("plot_id");
            document.add(new Paragraph("Plot ID: " + plotId));
            document.add(new Paragraph("Location: " + plotRs.getString("location")));
            document.add(new Paragraph("Size: " + plotRs.getDouble("size") + " acres"));

            PreparedStatement psCrops = con.prepareStatement(
                "SELECT crop_name, crop_size, registration_date " +
                "FROM crops WHERE plot_id = ?");
            psCrops.setInt(1, plotId);
            ResultSet cropRs = psCrops.executeQuery();

            PdfPTable cropTable = new PdfPTable(3);
            cropTable.setWidthPercentage(100);
            cropTable.addCell("Crop Name");
            cropTable.addCell("Crop Size (acres)");
            cropTable.addCell("Registration Date");

            boolean hasCrops = false;
            while (cropRs.next()) {
                hasCrops = true;
                cropTable.addCell(cropRs.getString("crop_name"));
                cropTable.addCell(String.valueOf(cropRs.getDouble("crop_size")));
                cropTable.addCell(String.valueOf(cropRs.getDate("registration_date")));
            }

            if (hasCrops)
                document.add(cropTable);
            else
                document.add(new Paragraph("   No crops registered for this plot."));
            
            document.add(new Paragraph("------------------------------------------------------------"));
        }

        document.add(new Paragraph("\nSchemes Registered:"));

        PreparedStatement psScheme = con.prepareStatement(
            "SELECT s.title, s.description, s.subsidy_amount, sr.status " +
            "FROM scheme_registrations sr " +
            "JOIN schemes s ON sr.scheme_id = s.scheme_id " +
            "WHERE sr.farmer_id = ?");
        psScheme.setInt(1, farmerId);
        ResultSet schemeRs = psScheme.executeQuery();

        PdfPTable schemeTable = new PdfPTable(4);
        schemeTable.setWidthPercentage(100);
        schemeTable.addCell("Scheme Title");
        schemeTable.addCell("Description");
        schemeTable.addCell("Subsidy Amount");
        schemeTable.addCell("Status");

        boolean hasScheme = false;
        while (schemeRs.next()) {
            hasScheme = true;
            schemeTable.addCell(schemeRs.getString("title"));
            schemeTable.addCell(schemeRs.getString("description"));
            schemeTable.addCell(String.valueOf(schemeRs.getDouble("subsidy_amount")));
            schemeTable.addCell(schemeRs.getString("status"));
        }

        if (hasScheme)
            document.add(schemeTable);
        else
            document.add(new Paragraph("This farmer has not registered for any scheme."));

        document.add(new Paragraph("------------------------------------------------------------"));

        document.add(new Paragraph("\nCrop Sales Details:"));

        PreparedStatement psSales = con.prepareStatement(
            "SELECT crop_name, quantity, price_per_quintal, total_amount, sale_location, sale_date " +
            "FROM crop_sales WHERE farmer_id = ?");
        psSales.setInt(1, farmerId);
        ResultSet salesRs = psSales.executeQuery();

        PdfPTable salesTable = new PdfPTable(6);
        salesTable.setWidthPercentage(100);
        salesTable.addCell("Crop Name");
        salesTable.addCell("Quantity (quintal)");
        salesTable.addCell("Price/Quintal");
        salesTable.addCell("Total Amount");
        salesTable.addCell("Sale Location");
        salesTable.addCell("Sale Date");

        boolean hasSales = false;
        while (salesRs.next()) {
            hasSales = true;
            salesTable.addCell(salesRs.getString("crop_name"));
            salesTable.addCell(String.valueOf(salesRs.getDouble("quantity")));
            salesTable.addCell(String.valueOf(salesRs.getDouble("price_per_quintal")));
            salesTable.addCell(String.valueOf(salesRs.getDouble("total_amount")));
            salesTable.addCell(salesRs.getString("sale_location"));
            salesTable.addCell(String.valueOf(salesRs.getTimestamp("sale_date")));
        }

        if (hasSales)
            document.add(salesTable);
        else
            document.add(new Paragraph("No crop sales found for this farmer."));

        document.add(new Paragraph("\nReport Generated Successfully."));
        document.close();
        con.close();

        System.out.println(" Farmer PDF generated successfully: " + fileName);

    } catch (Exception e) {
        e.printStackTrace();
        System.out.println("Error generating PDF report!");
    }
}

    public  void viewFarmerPlotsAndCrops(int userId) {
    Document document = new Document();
    try (Connection con = DatabaseConnection.getConnection()) {

        String sqlFarmer = """
            SELECT f.farmer_id, u.name, u.email, u.phone, f.address, f.adharr_no, f.status
            FROM farmers f
            JOIN users u ON f.user_id = u.user_id
            WHERE f.user_id = ?
        """;

        PreparedStatement psFarmer = con.prepareStatement(sqlFarmer);
        psFarmer.setInt(1, userId);
        ResultSet rsFarmer = psFarmer.executeQuery();

        if (!rsFarmer.next()) {
            System.out.println("Farmer not found for this user!");
            return;
        }

        int farmerId = rsFarmer.getInt("farmer_id");
        String farmerName = rsFarmer.getString("name");
        String email = rsFarmer.getString("email");
        String phone = rsFarmer.getString("phone");
        String address = rsFarmer.getString("address");
        String aadhar = rsFarmer.getString("adharr_no");
        String status = rsFarmer.getString("status");

        String fileName = String.format("FarmerPlotsAndCrops_%s_%s.pdf",
                farmerName.replaceAll("\\s+", "_"), LocalDate.now());
        PdfWriter.getInstance(document, new FileOutputStream(fileName));

        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

        document.add(new Paragraph("Farmer Plots and Crops Report", titleFont));
        document.add(new Paragraph("------------------------------------------------------------"));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Farmer Name: " + farmerName, textFont));
        document.add(new Paragraph("Email: " + (email != null ? email : "N/A"), textFont));
        document.add(new Paragraph("Phone: " + (phone != null ? phone : "N/A"), textFont));
        document.add(new Paragraph("Address: " + (address != null ? address : "N/A"), textFont));
        document.add(new Paragraph("Aadhar No: " + (aadhar != null ? aadhar : "N/A"), textFont));
        document.add(new Paragraph("Status: " + (status != null ? status : "N/A"), textFont));
        document.add(new Paragraph("Report Date: " + LocalDate.now(), textFont));
        document.add(Chunk.NEWLINE);

        String sqlPlots = "SELECT plot_id, location, size FROM plots WHERE farmer_id = ?";
        PreparedStatement psPlots = con.prepareStatement(sqlPlots);
        psPlots.setInt(1, farmerId);
        ResultSet rsPlots = psPlots.executeQuery();

        boolean hasPlots = false;
        int plotCount = 0;

        document.add(new Paragraph("Your Plots and Crops Information", headerFont));
        document.add(Chunk.NEWLINE);

        while (rsPlots.next()) {
            hasPlots = true;
            plotCount++;

            int plotId = rsPlots.getInt("plot_id");
            String location = rsPlots.getString("location");
            double size = rsPlots.getDouble("size");

            document.add(new Paragraph(
                "Plot ID: " + plotId + " | Location: " + location + " | Size: " + size + " acres",
                textFont
            ));
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new int[]{2, 4, 4, 4});

            table.addCell(new PdfPCell(new Phrase("Crop ID", headerFont)));
            table.addCell(new PdfPCell(new Phrase("Crop Name", headerFont)));
            table.addCell(new PdfPCell(new Phrase("Crop Size (ac)", headerFont)));
            table.addCell(new PdfPCell(new Phrase("Registered On", headerFont)));

            String sqlCrops = """
                SELECT crop_id, crop_name, crop_size, registration_date
                FROM crops
                WHERE plot_id = ?
            """;
            PreparedStatement psCrops = con.prepareStatement(sqlCrops);
            psCrops.setInt(1, plotId);
            ResultSet rsCrops = psCrops.executeQuery();

            boolean hasCrops = false;
            while (rsCrops.next()) {
                hasCrops = true;
                table.addCell(String.valueOf(rsCrops.getInt("crop_id")));
                table.addCell(rsCrops.getString("crop_name"));
                table.addCell(String.valueOf(rsCrops.getDouble("crop_size")));
                table.addCell(String.valueOf(rsCrops.getDate("registration_date")));
            }

            if (!hasCrops) {
                PdfPCell emptyCell = new PdfPCell(new Phrase("No crops registered in this plot.", textFont));
                emptyCell.setColspan(4);
                table.addCell(emptyCell);
            }

            document.add(table);
            document.add(new Paragraph("------------------------------------------------------------"));
            document.add(Chunk.NEWLINE);
        }

        if (!hasPlots) {
            document.add(new Paragraph("You don't have any registered plots yet!", textFont));
        }

        document.add(new Paragraph("Total Plots: " + plotCount, textFont));
        document.add(Chunk.NEWLINE);
        document.add(new Paragraph("Report generated successfully!", headerFont));

        document.close();
        System.out.println("\nReport Upload successfully: " + fileName);

    } catch (Exception e) {
        System.out.println("Error generating report: " + e.getMessage());
        e.printStackTrace();
    }
}
}
