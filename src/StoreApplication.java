import java.sql.*;

public class StoreApplication {

    private static final String URL = "jdbc:mysql://localhost:3306/sklep";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static void main(String[] args) {

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

            insertExampleProduct(conn);
            showAllProducts(conn);

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void insertExampleProduct(Connection conn) throws SQLException {
        String sql = "INSERT INTO produkty (nazwa, cena) VALUES ('Coffee', 19.99)";

        try (Statement stmt = conn.createStatement()) {
            int result = stmt.executeUpdate(sql);
            System.out.println("Added " + result + " product(s).");
        }
    }

    private static void showAllProducts(Connection conn) throws SQLException {
        String sql = "SELECT id, nazwa, cena FROM produkty";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- Product List ---");

            while (rs.next()) {
                System.out.println(
                        "ID: " + rs.getInt("id") +
                                " | Name: " + rs.getString("nazwa") +
                                " | Price: " + rs.getDouble("cena"));
            }

            System.out.println("-----------------------");
        }
    }
}
