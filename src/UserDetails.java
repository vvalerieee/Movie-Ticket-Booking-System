import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class UserDetails extends JFrame {
    private String username;

    public UserDetails(String username) {
        this.username = username;
        setTitle("My Bookings - " + username);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel bookingsPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        bookingsPanel.setBackground(Color.BLACK);

        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM bookings WHERE username = ?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int bookingId = rs.getInt("id");
                String movie = rs.getString("movie_title");
                String date = rs.getString("booking_date");
                String time = rs.getString("show_time");
                String seat = rs.getString("seat_number");

                JPanel card = new JPanel(new GridLayout(5, 1));
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createLineBorder(Color.WHITE));

                card.add(new JLabel("🎬 Movie: " + movie));
                card.add(new JLabel("📅 Date: " + date));
                card.add(new JLabel("⏰ Time: " + time));
                card.add(new JLabel("💺 Seat: " + seat));

                JPanel btnPanel = new JPanel();
                JButton updateBtn = new JButton("Update");
                JButton deleteBtn = new JButton("Delete");

                updateBtn.setBackground(Color.YELLOW);
                updateBtn.addActionListener(e -> {
                    new ShowtimeAndSeatSelection(movie); // You can make this more specific if needed
                    JOptionPane.showMessageDialog(null, "Please select updated seat and confirm booking.");
                    dispose();
                });

                deleteBtn.setBackground(Color.RED);
                deleteBtn.setForeground(Color.WHITE);
                deleteBtn.addActionListener(e -> {
                    deleteBooking(bookingId);
                    JOptionPane.showMessageDialog(null, "Booking deleted!");
                    dispose();
                    new UserDetails(username); // Refresh page
                });

                btnPanel.add(updateBtn);
                btnPanel.add(deleteBtn);
                card.add(btnPanel);

                bookingsPanel.add(card);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(bookingsPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private void deleteBooking(int id) {
        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM bookings WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
