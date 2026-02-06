import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.sql.*;

public class MovieDetails extends JFrame {
    private String movieTitle;
    private String imagePath;

    public MovieDetails(String movieTitle) {
        this.movieTitle = movieTitle;
        setTitle("Movie Details - " + movieTitle);
        setSize(600, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(Color.BLACK); // Set dark background

        // Load details from DB
        String genre = "", description = "";
        imagePath = "";

        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM movies WHERE title = ?")) {

            ps.setString(1, movieTitle);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                genre = rs.getString("genre");
                description = rs.getString("description");
                imagePath = rs.getString("image_url");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Dummy values for additional data
        String duration = "2h 28m";
        String releaseDate = "16 July 2010";
        String language = "English";

        // Poster
        File imgFile = new File(imagePath);
        if (imgFile.exists()) {
            ImageIcon icon = new ImageIcon(imagePath);
            Image img = icon.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
            JLabel poster = new JLabel(new ImageIcon(img));
            poster.setBounds(30, 30, 150, 200);
            add(poster);
        } else {
            JLabel errorLabel = new JLabel("Image not found");
            errorLabel.setBounds(30, 100, 150, 30);
            errorLabel.setForeground(Color.RED);
            add(errorLabel);
        }

        // Title
        JLabel titleLabel = new JLabel("<html><b>" + movieTitle + "</b></html>");
        titleLabel.setBounds(200, 30, 350, 30);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        add(titleLabel);

        // Genre
        JLabel genreLabel = new JLabel("Genre: " + genre);
        genreLabel.setBounds(200, 65, 300, 20);
        genreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        genreLabel.setForeground(Color.WHITE);
        add(genreLabel);

        // Duration
        JLabel durationLabel = new JLabel("Duration: " + duration);
        durationLabel.setBounds(200, 90, 300, 20);
        durationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        durationLabel.setForeground(Color.WHITE);
        add(durationLabel);

        // Release date
        JLabel releaseLabel = new JLabel("Release Date: " + releaseDate);
        releaseLabel.setBounds(200, 115, 300, 20);
        releaseLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        releaseLabel.setForeground(Color.WHITE);
        add(releaseLabel);

        // Language
        JLabel langLabel = new JLabel("Language: " + language);
        langLabel.setBounds(200, 140, 300, 20);
        langLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        langLabel.setForeground(Color.WHITE);
        add(langLabel);

        // Description
        JTextArea descArea = new JTextArea(description);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setEditable(false);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descArea.setForeground(Color.WHITE);
        descArea.setBackground(Color.BLACK);
        descArea.setCaretColor(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(descArea);
        scrollPane.setBounds(200, 170, 350, 110);
        scrollPane.getViewport().setBackground(Color.BLACK);
        add(scrollPane);

        // Next button
        JButton nextButton = new JButton("Next");
        nextButton.setBounds(230, 380, 120, 40);
        nextButton.setBackground(Color.RED);
        nextButton.setForeground(Color.WHITE);
        nextButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nextButton.setFocusPainted(false);
        nextButton.addActionListener(e -> {
            new ShowtimeAndSeatSelection(movieTitle);
            dispose();
        });
        add(nextButton);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieDetails("Inception"));
    }
}