import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class MovieSelection extends JFrame {
    private JComboBox<String> dateDropdown;
    private JComboBox<String> timeDropdown;
    private JButton selectButton;
    private String selectedMovie;

    public MovieSelection(String movie) {
        this.selectedMovie = movie;
        setTitle("Select Showtime for " + movie);
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(5, 1, 10, 10));

        JLabel dateLabel = new JLabel("Select Date:");
        dateDropdown = new JComboBox<>();

        JLabel timeLabel = new JLabel("Select Time:");
        timeDropdown = new JComboBox<>();

        selectButton = new JButton("Select Screen");

        add(dateLabel);
        add(dateDropdown);
        add(timeLabel);
        add(timeDropdown);
        add(selectButton);

        loadDates();
        selectButton.addActionListener(e -> bookTicket());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadDates() {
        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT DISTINCT date FROM showtimes " +
                 "JOIN movies ON movies.id = showtimes.movie_id " +
                 "WHERE movies.title = ?")) {

            ps.setString(1, selectedMovie);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                dateDropdown.addItem(rs.getString("date"));
            }

            // Load times for first date initially
            if (dateDropdown.getItemCount() > 0) {
                loadTimes((String) dateDropdown.getSelectedItem());
            }

            // When user changes date, load corresponding times
            dateDropdown.addActionListener(e -> {
                String selectedDate = (String) dateDropdown.getSelectedItem();
                loadTimes(selectedDate);
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTimes(String selectedDate) {
        timeDropdown.removeAllItems();
        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT time FROM showtimes " +
                 "JOIN movies ON movies.id = showtimes.movie_id " +
                 "WHERE movies.title = ? AND date = ?")) {

            ps.setString(1, selectedMovie);
            ps.setString(2, selectedDate);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                timeDropdown.addItem(rs.getString("time"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void bookTicket() {
        String date = (String) dateDropdown.getSelectedItem();
        String time = (String) timeDropdown.getSelectedItem();

        if (date != null && time != null) {
           new SeatSelection(selectedMovie, date, time);
dispose();

        } else {
            JOptionPane.showMessageDialog(this, "Please select both date and time.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieSelection("Inception"));
    }
}
