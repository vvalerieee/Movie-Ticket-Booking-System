import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Set;
import java.sql.ResultSet;

public class PaymentForm extends JFrame {
    private JTextField nameField, numberField, expiryField, cvvField;
    private double total;
    private String movieTitle, date, time;
    private Set<String> seats;

    public PaymentForm(String movieTitle, String date, String time, Set<String> seats, double total) {
        this.movieTitle = movieTitle;
        this.date = date;
        this.time = time;
        this.seats = seats;
        this.total = total;

        setTitle("Payment");
        setSize(400, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        JLabel heading = new JLabel("Payment");
        heading.setBounds(30, 30, 200, 30);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(heading);

        nameField = new JTextField();
        nameField.setBounds(30, 80, 320, 40);
        nameField.setBorder(BorderFactory.createTitledBorder("Card Name"));
        add(nameField);

        numberField = new JTextField();
        numberField.setBounds(30, 130, 320, 40);
        numberField.setBorder(BorderFactory.createTitledBorder("Card Number"));
        add(numberField);

        expiryField = new JTextField();
        expiryField.setBounds(30, 180, 150, 40);
        expiryField.setBorder(BorderFactory.createTitledBorder("Expiring Date"));
        add(expiryField);

        cvvField = new JTextField();
        cvvField.setBounds(200, 180, 150, 40);
        cvvField.setBorder(BorderFactory.createTitledBorder("CVV"));
        add(cvvField);

        JLabel subtotalLabel = new JLabel("Sub-total: ");
        subtotalLabel.setBounds(200, 250, 100, 20);
        add(subtotalLabel);

        JLabel subtotalValue = new JLabel(String.format("$%.2f", total));
        subtotalValue.setBounds(300, 250, 80, 20);
        add(subtotalValue);

        JLabel totalLabel = new JLabel("<html><b>Total:</b></html>");
        totalLabel.setBounds(200, 280, 100, 20);
        add(totalLabel);

        JLabel totalValue = new JLabel(String.format("<html><b>$%.2f</b></html>", total));
        totalValue.setBounds(300, 280, 80, 20);
        add(totalValue);

        JButton payButton = new JButton("Pay");
        payButton.setBounds(120, 350, 150, 40);
        payButton.setBackground(Color.RED);
        payButton.setForeground(Color.WHITE);
        payButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        payButton.setFocusPainted(false);

       payButton.addActionListener(e -> {
    if (nameField.getText().isEmpty() || numberField.getText().isEmpty() ||
        expiryField.getText().isEmpty() || cvvField.getText().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please fill all fields.");
        return;
    }

    try (Connection conn = DBConnection.connect()) {
        for (String seat : seats) {
            PreparedStatement check = conn.prepareStatement(
                "SELECT * FROM bookings WHERE movie_title = ? AND booking_date = ? AND show_time = ? AND seat_number = ?"
            );
            check.setString(1, movieTitle);
            check.setString(2, date);
            check.setString(3, time);
            check.setString(4, seat);

            ResultSet rs = check.executeQuery(); // ✅ This will now work after importing ResultSet

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Seat " + seat + " is already booked. Please choose different seats.");
                rs.close();
                check.close();
                return;
            }

            rs.close();
            check.close();
        }

        PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO bookings (username, movie_title, booking_date, show_time, seat_number, status) VALUES (?, ?, ?, ?, ?, ?)"
        );
        for (String seat : seats) {
            ps.setString(1, "Valerie"); // Replace with dynamic username if needed
            ps.setString(2, movieTitle);
            ps.setString(3, date);
            ps.setString(4, time);
            ps.setString(5, seat);
            ps.setString(6, "confirmed");
            ps.addBatch();
        }

        ps.executeBatch();
        JOptionPane.showMessageDialog(this, "Booking confirmed!");
        new PaymentSuccess(movieTitle);
        dispose();

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error during payment/booking.");
    }
});




        add(payButton);
        setVisible(true);
    }

    public static void main(String[] args) {
        Set<String> demoSeats = Set.of("C5", "C6");
        new PaymentForm("Star Wars", "2025-06-01", "13:00", demoSeats, 40.00);
    }
}
