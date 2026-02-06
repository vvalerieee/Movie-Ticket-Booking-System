import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginForm extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;

    public LoginForm() {
        setTitle("Movie Booking - Login");
        setSize(400, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        //  Background image
        ImageIcon icon = new ImageIcon("C:\\Users\\valer\\OneDrive\\Documents\\NetBeansProjects\\MovieBookingGUI\\src\\assets\\logg.png");
        Image img = icon.getImage().getScaledInstance(400, 400, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(img));
        background.setBounds(0, 0, 400, 350);

        //  Overlay panel
        JPanel overlay = new JPanel();
        overlay.setLayout(null);
        overlay.setBounds(0, 350, 400, 600);
        overlay.setBackground(new Color(0, 0, 0, 200));

        // Email label + field
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, 10, 300, 20);
        emailLabel.setForeground(Color.WHITE);
        overlay.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(50, 30, 300, 40);
        styleField(emailField);
        overlay.add(emailField);

        //  Password label + field
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(50, 80, 300, 20);
        passwordLabel.setForeground(Color.WHITE);
        overlay.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(50, 100, 300, 40);
        styleField(passwordField);
        overlay.add(passwordField);

        //  Login button
        loginButton = new JButton("Login");
        loginButton.setBounds(50, 190, 300, 40);
        loginButton.setBackground(Color.RED.darker());
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        overlay.add(loginButton);

        //  Register button
        registerButton = new JButton("Register");
        registerButton.setBounds(150, 250, 100, 30);
        registerButton.setBackground(Color.BLACK);
        registerButton.setForeground(Color.WHITE);
        registerButton.setBorder(null);
        registerButton.setFocusPainted(false);
        overlay.add(registerButton);

        //  LayeredPane for background and overlay
        JLayeredPane layeredPane = getLayeredPane();
        layeredPane.add(background, Integer.valueOf(0));
        layeredPane.add(overlay, Integer.valueOf(1));

        //  Action listeners
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> new RegisterForm());

        //  Press Enter to login from both fields
        emailField.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());

        setVisible(true);
    }

    private void styleField(JTextField field) {
        field.setBackground(Color.BLACK);
        field.setForeground(Color.WHITE);
        field.setBorder(BorderFactory.createLineBorder(Color.WHITE));
        field.setCaretColor(Color.WHITE);
    }

    private void login() {
        try (Connection conn = DBConnection.connect()) {
            String sql = "SELECT * FROM users WHERE email=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, emailField.getText());
            ps.setString(2, new String(passwordField.getPassword()));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String username = rs.getString("username");
                JOptionPane.showMessageDialog(this, "Login Successful!");
                new HomePage(username);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginForm::new);
    }
}
