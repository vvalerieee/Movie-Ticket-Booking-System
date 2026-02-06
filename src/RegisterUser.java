import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class RegisterUser {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.connect();
             Scanner scanner = new Scanner(System.in)) {

            System.out.print("Enter Username: ");
            String username = scanner.nextLine();

            System.out.print("Enter Email: ");
            String email = scanner.nextLine();

            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            String query = "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, password);

            int rowsInserted = ps.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println("User registered successfully!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
