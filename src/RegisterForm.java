import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class RegisterForm extends JFrame {
    private JTextField usernameField, emailField;
    private JPasswordField passwordField;
    private JButton registerButton;

    public RegisterForm() {
        setTitle("Register User");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Load background image
        setContentPane(new JLabel(new ImageIcon("C:\\Users\\valer\\OneDrive\\Documents\\NetBeansProjects\\MovieBookingGUI\\src\\assets\\loginimg.jpg"))); // Replace with actual path
        setLayout(new BorderLayout());

        
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(0, 0, 0, 200));
        formPanel.setLayout(new GridLayout(4, 1, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        

        usernameField = new JTextField();
        usernameField.setBackground(Color.BLACK);
        emailField = new JTextField();
        emailField.setBackground(Color.BLACK);
        passwordField = new JPasswordField();
        passwordField.setBackground(Color.BLACK);
        registerButton = new JButton("Register");

        formPanel.add(createLabeledField("Username:", usernameField));
        formPanel.add(createLabeledField("Email:", emailField));
        formPanel.add(createLabeledField("Password:", passwordField));

        registerButton.setBackground(Color.red.darker());
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        registerButton.addActionListener(e -> register());
        formPanel.add(registerButton);

        add(formPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel createLabeledField(String labelText, JComponent input) {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setOpaque(false);
    JLabel label = new JLabel(labelText);
    label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    label.setForeground(Color.WHITE); // Set label text color to white
    panel.add(label, BorderLayout.NORTH);
    panel.add(input, BorderLayout.CENTER);
    return panel;
}



    private void register() {
        try (Connection conn = DBConnection.connect()) {
            String sql = "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, usernameField.getText());
            ps.setString(2, emailField.getText());
            ps.setString(3, new String(passwordField.getPassword()));

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Registration Successful! Please Login.");
            dispose();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Registration failed. Try again.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RegisterForm::new);
    }
}
