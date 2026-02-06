import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class MovieList extends JFrame {
    public MovieList(String userName) {
        setTitle("Welcome " + userName);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Welcome text at the top
        JLabel welcomeLabel = new JLabel("Welcome " + userName + "!", SwingConstants.LEFT);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 0));

        // Panel to hold all movie cards
        JPanel moviePanel = new JPanel(new GridLayout(0, 3, 20, 20));
        moviePanel.setBackground(Color.WHITE);
        moviePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Load movie cards from database
        loadMovies(moviePanel);

        // Scrollable view
        JScrollPane scrollPane = new JScrollPane(moviePanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // smoother scroll

        add(welcomeLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private void loadMovies(JPanel moviePanel) {
        try (Connection conn = DBConnection.connect();
             Statement stmt = conn.createStatement()) {

            String query = "SELECT title, image_url FROM movies";
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                String title = rs.getString("title");
                String imagePath = rs.getString("image_url"); // e.g., assets/inception.jpg

                // Load and scale image
                ImageIcon icon = new ImageIcon(imagePath);
                Image img = icon.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(img));
                imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

                // Movie title label
                JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
                titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

                // Card panel
                JPanel card = new JPanel(new BorderLayout());
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                card.add(imageLabel, BorderLayout.CENTER);
                card.add(titleLabel, BorderLayout.SOUTH);
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));

                // Click action
                card.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        new MovieDetails(title);

                    }
                });

                moviePanel.add(card);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // For standalone testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieList("Valerie"));
    }
}