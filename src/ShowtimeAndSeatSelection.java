import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class ShowtimeAndSeatSelection extends JFrame {
    private String selectedMovie;
    private JComboBox<String> dateDropdown, timeDropdown;
    private Set<String> selectedSeats = new HashSet<>();
    private JPanel seatPanel;

    public ShowtimeAndSeatSelection(String movieTitle) {
        this.selectedMovie = movieTitle;
        setupUI();
        loadDates();
    }

    // Overloaded constructor for modifying bookings
    public ShowtimeAndSeatSelection(String movieTitle, String date, String time, Set<String> selectedSeats) {
        this.selectedMovie = movieTitle;
        this.selectedSeats = new HashSet<>(selectedSeats);
        setupUI();
        loadDates();
        dateDropdown.setSelectedItem(date);
        loadTimes(date);
        timeDropdown.setSelectedItem(time);
       Set<String> reservedSeats = fetchBookedSeats(selectedMovie, date, time);
generateSeats();

    }

    private void setupUI() {
        setTitle("Book Seats - " + selectedMovie);
        setSize(650, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(Color.BLACK);

        JLabel title = new JLabel(selectedMovie, SwingConstants.CENTER);
        title.setBounds(0, 15, 650, 40);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        add(title);

        JLabel dateLabel = new JLabel("Select Date:");
        dateLabel.setBounds(50, 60, 120, 25);
        dateLabel.setForeground(Color.WHITE);
        add(dateLabel);

        dateDropdown = new JComboBox<>();
        dateDropdown.setBounds(180, 60, 200, 25);
        add(dateDropdown);

        JLabel timeLabel = new JLabel("Select Time:");
        timeLabel.setBounds(50, 100, 120, 25);
        timeLabel.setForeground(Color.WHITE);
        add(timeLabel);

        timeDropdown = new JComboBox<>();
        timeDropdown.setBounds(180, 100, 200, 25);
        add(timeDropdown);

        dateDropdown.addActionListener(e -> {
            String selectedDate = (String) dateDropdown.getSelectedItem();
            if (selectedDate != null) loadTimes(selectedDate);
        });

        ImageIcon screenIcon = new ImageIcon(getClass().getResource("/assets/screen.png"));
        Image screenImg = screenIcon.getImage().getScaledInstance(300, 40, Image.SCALE_SMOOTH);
        JLabel screenImage = new JLabel(new ImageIcon(screenImg));
        screenImage.setBounds(175, 150, 300, 40);
        add(screenImage);

        seatPanel = new JPanel(new GridLayout(6, 10, 8, 8));
        seatPanel.setBounds(75, 200, 500, 300);
        seatPanel.setBackground(Color.BLACK);
        add(seatPanel);

        JPanel legend = new JPanel(new FlowLayout());
        legend.setBounds(100, 520, 450, 30);
        legend.setBackground(Color.BLACK);
        legend.add(createLegendLabel("Available", Color.LIGHT_GRAY));
        legend.add(createLegendLabel("Reserved", new Color(173, 216, 230)));
        legend.add(createLegendLabel("Selected", Color.RED));
        add(legend);

        JButton continueButton = new JButton("Continue");
        continueButton.setBounds(225, 580, 180, 45);
        continueButton.setBackground(Color.RED);
        continueButton.setForeground(Color.WHITE);
        continueButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        continueButton.setFocusPainted(false);
        continueButton.addActionListener(e -> proceedToPayment());
        add(continueButton);

        setVisible(true);
    }

    private JLabel createLegendLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return label;
    }

   private void generateSeats() {
    seatPanel.removeAll();

Set<String> reservedSeats = fetchBookedSeats(selectedMovie, (String) dateDropdown.getSelectedItem(), (String) timeDropdown.getSelectedItem());

    for (char row = 'A'; row <= 'F'; row++) {
        for (int col = 1; col <= 10; col++) {
            String seatId = row + String.valueOf(col);
            JButton seat = new JButton(seatId);
            seat.setPreferredSize(new Dimension(45, 45));
            seat.setFocusPainted(false);
            seat.setFont(new Font("Segoe UI", Font.BOLD, 12));
            seat.setForeground(Color.BLACK);
            seat.setMargin(new Insets(0, 0, 0, 0));

            // ✅ If seat is booked by someone else, disable it
            if (reservedSeats.contains(seatId) && !selectedSeats.contains(seatId)) {
                seat.setBackground(new Color(173, 216, 230)); // Reserved
                seat.setEnabled(false);
            } else if (selectedSeats.contains(seatId)) {
                // ✅ Allow user to deselect their own previously selected seat
                seat.setBackground(Color.RED);
                seat.addActionListener(e -> toggleSeat(seat));
            } else {
                seat.setBackground(Color.LIGHT_GRAY);
                seat.addActionListener(e -> toggleSeat(seat));
            }

            seatPanel.add(seat);
        }
    }

    seatPanel.revalidate();
    seatPanel.repaint();
}


   private Set<String> fetchBookedSeats(String movieTitle, String date, String time) {
    Set<String> bookedSeats = new HashSet<>();
    try (Connection conn = DBConnection.connect();
         PreparedStatement ps = conn.prepareStatement(
             "SELECT seat_number FROM bookings WHERE movie_title = ? AND booking_date = ? AND show_time = ?")) {
        ps.setString(1, movieTitle);
        ps.setString(2, date);
        ps.setString(3, time);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            bookedSeats.add(rs.getString("seat_number"));
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return bookedSeats;
}


    private void toggleSeat(JButton seat) {
        String seatId = seat.getText();
        if (selectedSeats.contains(seatId)) {
            selectedSeats.remove(seatId);
            seat.setBackground(Color.LIGHT_GRAY);
        } else {
            selectedSeats.add(seatId);
            seat.setBackground(Color.RED);
        }
    }

    private void loadDates() {
        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT DISTINCT date FROM showtimes JOIN movies ON movies.id = showtimes.movie_id WHERE movies.title = ?")) {
            ps.setString(1, selectedMovie);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                dateDropdown.addItem(rs.getString("date"));
            }
            if (dateDropdown.getItemCount() > 0) {
                loadTimes((String) dateDropdown.getSelectedItem());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

  private void loadTimes(String selectedDate) {
    timeDropdown.removeAllItems();

    try (Connection conn = DBConnection.connect();
         PreparedStatement ps = conn.prepareStatement(
                 "SELECT time FROM showtimes JOIN movies ON movies.id = showtimes.movie_id WHERE movies.title = ? AND date = ?")) {

        ps.setString(1, selectedMovie);
        ps.setString(2, selectedDate);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            timeDropdown.addItem(rs.getString("time"));
        }

        // If at least one time is available, auto-select the first and load seats
        if (timeDropdown.getItemCount() > 0) {
            timeDropdown.setSelectedIndex(0); // select first time
            String selectedTime = (String) timeDropdown.getSelectedItem();
            Set<String> reservedSeats = fetchBookedSeats(selectedMovie, selectedDate, selectedTime);
            generateSeats();
        }

        // Add listener to update seats when time is changed
        timeDropdown.addActionListener(e -> {
            String selectedTime = (String) timeDropdown.getSelectedItem();
            if (selectedTime != null) {
                Set<String> reservedSeats = fetchBookedSeats(selectedMovie, selectedDate, selectedTime);
                generateSeats();
            }
        });

    } catch (Exception e) {
        e.printStackTrace();
    }
}


    private void proceedToPayment() {
        String date = (String) dateDropdown.getSelectedItem();
        String time = (String) timeDropdown.getSelectedItem();
        if (date == null || time == null || selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select date, time, and at least one seat.");
        } else {
            new PaymentPage(selectedMovie, date, time, selectedSeats);
            dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ShowtimeAndSeatSelection("Inception"));
    }
}
