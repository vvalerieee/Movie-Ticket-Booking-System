import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class HomePage extends JFrame {
    public HomePage(String userName) {
        setTitle("Welcome " + userName);
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Welcome Label
        JLabel welcomeLabel = new JLabel("Welcome " + userName + "!", SwingConstants.LEFT);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 0));
        welcomeLabel.setOpaque(true);
        welcomeLabel.setBackground(Color.RED.darker());

        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(Color.BLACK);
        welcomePanel.add(welcomeLabel, BorderLayout.CENTER);
        JButton myBookingsButton = new JButton("My Bookings");
        
myBookingsButton.setFocusPainted(false);
myBookingsButton.setBackground(Color.RED);
myBookingsButton.setForeground(Color.WHITE);
myBookingsButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
myBookingsButton.addActionListener(e -> new UserDetails(userName));
welcomePanel.add(myBookingsButton, BorderLayout.EAST);  // You can position it as needed


        // Header Image
        ImageIcon headerIcon = new ImageIcon(getClass().getResource("/assets/logg.png"));
        Image headerImg = headerIcon.getImage().getScaledInstance(400, 200, Image.SCALE_SMOOTH);
        JLabel headerLabel = new JLabel(new ImageIcon(headerImg));
        headerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.BLACK.brighter());
        headerPanel.add(headerLabel, BorderLayout.CENTER);

        // "Now Showing" Label Panel
        JLabel nowShowingLabel = new JLabel("NOW SHOWING", SwingConstants.CENTER);
        nowShowingLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nowShowingLabel.setForeground(Color.RED.darker());
        nowShowingLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));

        JPanel nowShowingPanel = new JPanel(new BorderLayout());
        nowShowingPanel.setBackground(Color.BLACK);
        nowShowingPanel.add(nowShowingLabel, BorderLayout.CENTER);

        // Movie Panel
        JPanel moviePanel = new JPanel(new GridLayout(0, 3, 20, 20));
        moviePanel.setBackground(Color.BLACK);
        moviePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        loadMovies(moviePanel);

        JScrollPane scrollPane = new JScrollPane(moviePanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Top layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(welcomePanel, BorderLayout.NORTH);
        topPanel.add(headerPanel, BorderLayout.CENTER);
        topPanel.add(nowShowingPanel, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private void loadMovies(JPanel moviePanel) {
        try (Connection conn = DBConnection.connect();
             Statement stmt = conn.createStatement()) {

            String sql = "SELECT title, image_url, language, rating FROM movies";
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                String title = rs.getString("title");
                String imagePath = rs.getString("image_url");
                String language = rs.getString("language");
                int rating = rs.getInt("rating");

                ImageIcon icon = new ImageIcon(imagePath);
                Image img = icon.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
                JLabel picLabel = new JLabel(new ImageIcon(img));
                picLabel.setHorizontalAlignment(SwingConstants.CENTER);

                JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
                titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                titleLabel.setForeground(Color.WHITE);

                JLabel languageLabel = new JLabel(language, SwingConstants.CENTER);
                languageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                languageLabel.setForeground(Color.LIGHT_GRAY);

                StringBuilder stars = new StringBuilder();
                for (int i = 0; i < rating; i++) stars.append("★");
                for (int i = rating; i < 5; i++) stars.append("☆");

                JLabel ratingLabel = new JLabel(stars.toString(), SwingConstants.CENTER);
                ratingLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
                ratingLabel.setForeground(new Color(255, 215, 0));

                JPanel infoPanel = new JPanel(new GridLayout(3, 1));
                infoPanel.setBackground(Color.BLACK);
                infoPanel.add(titleLabel);
                infoPanel.add(languageLabel);
                infoPanel.add(ratingLabel);

                JPanel card = new JPanel(new BorderLayout());
                card.setBackground(Color.BLACK);
                card.add(picLabel, BorderLayout.CENTER);
                card.add(infoPanel, BorderLayout.SOUTH);
                card.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));

                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
                card.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseClicked(java.awt.event.MouseEvent evt) {
                        new MovieDetails(title);
                    }
                });

                moviePanel.add(card);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HomePage("Valerie"));
    }
}
