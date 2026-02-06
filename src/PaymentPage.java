import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Set;

public class PaymentPage extends JFrame {
    public PaymentPage(String movieTitle, String date, String time, Set<String> selectedSeats) {
        setTitle("Payment");
        setSize(450, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(Color.BLACK);

        // 🔎 Fetch image path from DB
        String imagePath = "";
        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT image_url FROM movies WHERE title = ?")) {
            ps.setString(1, movieTitle);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                imagePath = rs.getString("image_url");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Poster
        if (!imagePath.isEmpty()) {
            ImageIcon icon = new ImageIcon(imagePath);
            Image img = icon.getImage().getScaledInstance(100, 140, Image.SCALE_SMOOTH);
            JLabel poster = new JLabel(new ImageIcon(img));
            poster.setBounds(30, 30, 100, 140);
            add(poster);
        }

        // Info
        JLabel titleLabel = new JLabel("<html><b>" + movieTitle + "</b></html>");
        titleLabel.setBounds(150, 30, 250, 30);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        add(titleLabel);

        JLabel dateLabel = new JLabel("Date: " + date);
        dateLabel.setBounds(150, 65, 250, 20);
        dateLabel.setForeground(Color.WHITE);
        add(dateLabel);

        JLabel timeLabel = new JLabel("Time: " + time);
        timeLabel.setBounds(150, 90, 250, 20);
        timeLabel.setForeground(Color.WHITE);
        add(timeLabel);

        JLabel seatLabel = new JLabel("Seat: " + String.join(", ", selectedSeats));
        seatLabel.setBounds(150, 115, 250, 20);
        seatLabel.setForeground(Color.WHITE);
        add(seatLabel);

        // Divider
        JSeparator separator = new JSeparator();
        separator.setBounds(30, 190, 380, 1);
        separator.setForeground(Color.WHITE);
        add(separator);

        // Pricing
        double pricePerSeat = 10.0;
        double total = pricePerSeat * selectedSeats.size();

        JLabel subtotalLabel = new JLabel("Sub-total:");
        subtotalLabel.setBounds(250, 220, 100, 20);
        subtotalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        subtotalLabel.setForeground(Color.WHITE);
        add(subtotalLabel);

        JLabel subtotalAmount = new JLabel(String.format("$%.2f", total));
        subtotalAmount.setBounds(350, 220, 60, 20);
        subtotalAmount.setForeground(Color.WHITE);
        add(subtotalAmount);

        JLabel totalLabel = new JLabel("<html><b>Total:</b></html>");
        totalLabel.setBounds(250, 250, 100, 20);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalLabel.setForeground(Color.WHITE);
        add(totalLabel);

        JLabel totalAmount = new JLabel(String.format("<html><b>$%.2f</b></html>", total));
        totalAmount.setBounds(350, 250, 60, 20);
        totalAmount.setForeground(Color.WHITE);
        add(totalAmount);

        // Modify Booking Button
        JButton modifyButton = new JButton("Modify Booking");
        modifyButton.setBounds(150, 300, 150, 40);
        modifyButton.setBackground(Color.GRAY);
        modifyButton.setForeground(Color.WHITE);
        modifyButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        modifyButton.setFocusPainted(false);
        modifyButton.addActionListener(e -> {
            new ShowtimeAndSeatSelection(movieTitle, date, time, selectedSeats);
            dispose();
        });
        add(modifyButton);

        // Pay button
        JButton payButton = new JButton("Proceed to Pay");
        payButton.setBounds(150, 350, 150, 40);
        payButton.setBackground(Color.RED);
        payButton.setForeground(Color.WHITE);
        payButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        payButton.setFocusPainted(false);
        payButton.addActionListener(e -> {
            new PaymentForm(movieTitle, date, time, selectedSeats, total);
            dispose();
        });
        add(payButton);

        setVisible(true);
    }

    // Test
    public static void main(String[] args) {
        Set<String> testSeats = Set.of("C5", "C6");
        new PaymentPage("The Rise of Skywalker", "Friday 17th, 2021", "13:00", testSeats);
    }
}
