import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class MovieBooking {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.connect();
             Scanner scanner = new Scanner(System.in)) {

            System.out.print("Enter your User ID: ");
            int userId = scanner.nextInt();

            System.out.print("Enter Movie ID to book: ");
            int movieId = scanner.nextInt();

            String query = "SELECT * FROM showtimes WHERE movie_id=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, movieId);
            ResultSet rs = ps.executeQuery();

            System.out.println("Available Showtimes:");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " - " + rs.getString("date") + " " + rs.getString("time"));
            }

            System.out.print("Enter Showtime ID to book: ");
            int showtimeId = scanner.nextInt();

            System.out.print("Enter Number of Seats: ");
            int seats = scanner.nextInt();

            String bookingQuery = "INSERT INTO bookings (user_id, showtime_id, number_of_seats, status) VALUES (?, ?, ?, 'Confirmed')";
            PreparedStatement bookingPs = conn.prepareStatement(bookingQuery);
            bookingPs.setInt(1, userId);
            bookingPs.setInt(2, showtimeId);
            bookingPs.setInt(3, seats);

            int rowsInserted = bookingPs.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println("Booking Confirmed!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
