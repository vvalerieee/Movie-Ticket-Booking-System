import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PaymentSuccess extends JFrame {
    public PaymentSuccess(String movieTitle) {
        setTitle("Payment Successful");
        setSize(300, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel status = new JLabel("Successful", SwingConstants.CENTER);
        status.setFont(new Font("Segoe UI", Font.BOLD, 22));
        status.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(status, BorderLayout.NORTH);

        // Success icon
        ImageIcon icon = new ImageIcon(getClass().getResource("assets/lala.png")); // ✅ Add a green checkmark image here
        Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        JLabel check = new JLabel(new ImageIcon(img), SwingConstants.CENTER);
        add(check, BorderLayout.CENTER);

        JButton returnButton = new JButton("Return Home");
        returnButton.setBackground(Color.GRAY);
        returnButton.setForeground(Color.WHITE);
        returnButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        returnButton.setFocusPainted(false);
        returnButton.addActionListener(e -> {
            new HomePage("Valerie"); // Or dynamic username
            dispose();
        });

        JPanel south = new JPanel();
        south.add(returnButton);
        add(south, BorderLayout.SOUTH);

        setVisible(true);
    }
}
