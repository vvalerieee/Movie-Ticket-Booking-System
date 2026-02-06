import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;

public class SeatSelection extends JFrame {
    private String movieTitle, date, time;
    private Set<String> selectedSeats = new HashSet<>();

    public SeatSelection(String movieTitle, String date, String time) {
        this.movieTitle = movieTitle;
        this.date = date;
        this.time = time;

        setTitle("Select Seats - " + movieTitle);
        setSize(600, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top label
        JLabel infoLabel = new JLabel(movieTitle + " - " + date + " at " + time, SwingConstants.CENTER);
        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(infoLabel, BorderLayout.NORTH);

        // Seat panel
        JPanel seatPanel = new JPanel(new GridLayout(6, 10, 10, 10));
        seatPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        // Simulate reserved seats
        Set<String> reservedSeats = Set.of("A2", "C5", "D1", "E3", "F2");

        // Generate seat grid (A–F rows)
        for (char row = 'A'; row <= 'F'; row++) {
            for (int col = 1; col <= 10; col++) {
                String seatId = row + String.valueOf(col);
                JButton seat = new JButton(seatId);
                seat.setFocusPainted(false);

                if (reservedSeats.contains(seatId)) {
                    seat.setBackground(Color.decode("#B0C4DE")); // Blue for reserved
                    seat.setEnabled(false);
                } else {
                    seat.setBackground(Color.LIGHT_GRAY);
                    seat.addActionListener(e -> toggleSeat(seat));
                }

                seatPanel.add(seat);
            }
        }

        add(seatPanel, BorderLayout.CENTER);

        // Continue button
        JButton continueButton = new JButton("Continue");
        continueButton.setBackground(Color.RED);
        continueButton.setForeground(Color.WHITE);
        continueButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        continueButton.setFocusPainted(false);
        continueButton.setPreferredSize(new Dimension(100, 50));
        continueButton.addActionListener(e -> {
            if (selectedSeats.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select at least one seat.");
            } else {
                new PaymentPage(movieTitle, date, time, selectedSeats, "assets/skywalker.jpg"); // Replace with actual image path
dispose();
 // Later redirect to payment/confirmation
            }
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(continueButton);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SeatSelection("Star Wars", "2024-06-17", "13:00"));
    }
}
