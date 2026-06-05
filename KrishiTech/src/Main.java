import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

    private static final String URL = "jdbc:sqlite:krishitech.db";

    public static void main(String[] args) {

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS farmers (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "crop_type TEXT NOT NULL, " +
                    "quantity REAL NOT NULL" +
                    ");";
            stmt.execute(sql);
        } catch (Exception e) {
            System.out.println("ডাটাবেজ সেটআপে সমস্যা: " + e.getMessage());
        }

        Scanner scanner = new Scanner(System.in);


        while (true) {
            System.out.println("\n==================================");
            System.out.println("      🌾 KrishiTech System 🌾     ");
            System.out.println("==================================");
            System.out.println("1. নতুন কৃষকের তথ্য যুক্ত করুন (Insert)");
            System.out.println("2. কৃষকদের তালিকা দেখুন (Read)");
            System.out.println("3. ফসলের পরিমাণ আপডেট করুন (Update)");
            System.out.println("4. কৃষকের তথ্য মুছে ফেলুন (Delete)");
            System.out.println("5. প্রজেক্ট বন্ধ করুন (Exit)");
            System.out.print("যেকোনো একটি অপশন বেছে নিন (1-5): ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // এন্টার (Enter) বাটন স্কিপ করার জন্য

            if (choice == 1) {

                System.out.print("কৃষকের নাম লিখুন: ");
                String name = scanner.nextLine();
                System.out.print("ফসলের নাম লিখুন: ");
                String cropType = scanner.nextLine();
                System.out.print("পরিমাণ (কেজিতে) লিখুন: ");
                double quantity = scanner.nextDouble();

                String insertSQL = "INSERT INTO farmers (name, crop_type, quantity) VALUES (?, ?, ?)";
                try (Connection conn = DriverManager.getConnection(URL);
                     PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                    pstmt.setString(1, name);
                    pstmt.setString(2, cropType);
                    pstmt.setDouble(3, quantity);
                    pstmt.executeUpdate();
                    System.out.println("✅ সফলভাবে ডাটাবেজে যুক্ত হয়েছে!");
                } catch (Exception e) {
                    System.out.println("ত্রুটি: " + e.getMessage());
                }

            } else if (choice == 2) {

                String selectSQL = "SELECT * FROM farmers";
                try (Connection conn = DriverManager.getConnection(URL);
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(selectSQL)) {
                    System.out.println("\n--- কৃষকদের বর্তমান তালিকা ---");
                    boolean hasData = false;
                    while (rs.next()) {
                        hasData = true;
                        System.out.println("ID: " + rs.getInt("id") +
                                " | নাম: " + rs.getString("name") +
                                " | ফসল: " + rs.getString("crop_type") +
                                " | পরিমাণ: " + rs.getDouble("quantity") + " কেজি");
                    }
                    if (!hasData) System.out.println("ডাটাবেজ এখন একদম খালি!");
                } catch (Exception e) {
                    System.out.println("ত্রুটি: " + e.getMessage());
                }

            } else if (choice == 3) {

                System.out.print("যার তথ্য আপডেট করবেন, তার ID নম্বর লিখুন: ");
                int id = scanner.nextInt();
                System.out.print("ফসলের নতুন পরিমাণ (কেজিতে) লিখুন: ");
                double newQuantity = scanner.nextDouble();

                String updateSQL = "UPDATE farmers SET quantity = ? WHERE id = ?";
                try (Connection conn = DriverManager.getConnection(URL);
                     PreparedStatement pstmt = conn.prepareStatement(updateSQL)) {
                    pstmt.setDouble(1, newQuantity);
                    pstmt.setInt(2, id);
                    int updated = pstmt.executeUpdate();
                    if (updated > 0) System.out.println("✅ সফলভাবে আপডেট হয়েছে!");
                    else System.out.println("❌ এই ID এর কোনো কৃষক পাওয়া যায়নি!");
                } catch (Exception e) {
                    System.out.println("ত্রুটি: " + e.getMessage());
                }

            } else if (choice == 4) {

                System.out.print("যাকে মুছে ফেলতে চান, তার ID নম্বর লিখুন: ");
                int id = scanner.nextInt();

                String deleteSQL = "DELETE FROM farmers WHERE id = ?";
                try (Connection conn = DriverManager.getConnection(URL);
                     PreparedStatement pstmt = conn.prepareStatement(deleteSQL)) {
                    pstmt.setInt(1, id);
                    int deleted = pstmt.executeUpdate();
                    if (deleted > 0) System.out.println("🗑️ তথ্য চিরতরে মুছে ফেলা হয়েছে!");
                    else System.out.println("❌ এই ID এর কোনো কৃষক পাওয়া যায়নি!");
                } catch (Exception e) {
                    System.out.println("ত্রুটি: " + e.getMessage());
                }

            } else if (choice == 5) {

                System.out.println("KrishiTech সিস্টেম বন্ধ করা হচ্ছে। ধন্যবাদ! 👋");
                break;
            } else {
                System.out.println("⚠️ ভুল অপশন! দয়া করে ১ থেকে ৫ এর মধ্যে টাইপ করুন।");
            }
        }
        scanner.close();
    }
}