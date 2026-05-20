package library;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.net.URL;
import javax.swing.ImageIcon;

public class BookDetailsDialog extends JDialog {
    
    private static final String COVER_IMAGES_PATH = "book_covers/";
    
    public BookDetailsDialog(Homepage parent, int id, String title, String author, String genre, 
                             String publisher, String isbn, String publishDate, 
                             int totalCopies, int availableCopies, String status, String coverImagePath) {
        super(parent, "Book Details", true);
        setSize(500, 620);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(243, 233, 220));
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(94, 48, 35));
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel headerLabel = new JLabel("BOOK DETAILS");
        headerLabel.setFont(new Font("Tahoma", Font.BOLD, 20));
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(headerLabel, BorderLayout.CENTER);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Content Panel with GridBagLayout
        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(new Color(243, 233, 220));
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Helper method to add label-value pairs
        int row = 0;
        
        // Book ID
        row = addField(contentPanel, "Book ID:", String.format("%03d", id), row);
        
        // Title
        row = addField(contentPanel, "Title:", title, row);
        
        // Author
        row = addField(contentPanel, "Author:", author, row);
        
        // Genre
        row = addField(contentPanel, "Genre:", genre != null ? genre : "N/A", row);
        
        // Publisher
        row = addField(contentPanel, "Publisher:", publisher != null ? publisher : "N/A", row);
        
        // Publish Date
        row = addField(contentPanel, "Publish Date:", publishDate != null ? publishDate : "N/A", row);
        
        // ISBN
        row = addField(contentPanel, "ISBN:", isbn != null ? isbn : "N/A", row);
        
        // Copies
        String copiesText = availableCopies + " / " + totalCopies + " available";
        row = addField(contentPanel, "Copies:", copiesText, row);
        
        // Status
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        statusLabel.setForeground(new Color(94, 48, 35));
        
        JLabel statusValue = new JLabel(status);
        statusValue.setFont(new Font("Tahoma", Font.BOLD, 14));
        if (status.equals("Available")) {
            statusValue.setForeground(new Color(0, 150, 0));
        } else {
            statusValue.setForeground(new Color(200, 0, 0));
        }
        
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.anchor = GridBagConstraints.WEST;
        gbcLabel.insets = new Insets(8, 10, 8, 10);
        gbcLabel.gridx = 0;
        gbcLabel.gridy = row;
        contentPanel.add(statusLabel, gbcLabel);
        
        GridBagConstraints gbcValue = new GridBagConstraints();
        gbcValue.anchor = GridBagConstraints.WEST;
        gbcValue.insets = new Insets(8, 10, 8, 10);
        gbcValue.gridx = 1;
        gbcValue.gridy = row;
        contentPanel.add(statusValue, gbcValue);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Bottom Panel with Cover and Button
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(243, 233, 220));
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBorder(new EmptyBorder(10, 20, 20, 20));
        
        // Separator
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(190, 129, 88));
        separator.setMaximumSize(new Dimension(440, 2));
        bottomPanel.add(separator);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Book Cover
        JPanel coverPanel = new JPanel();
        coverPanel.setBackground(new Color(243, 233, 220));
        JLabel coverLabel = new JLabel();
        coverLabel.setHorizontalAlignment(JLabel.CENTER);
        
        ImageIcon coverIcon = loadBookCover(coverImagePath);
        if (coverIcon != null) {
            Image scaledImage = coverIcon.getImage().getScaledInstance(100, 130, Image.SCALE_SMOOTH);
            coverLabel.setIcon(new ImageIcon(scaledImage));
        } else {
            coverLabel.setText("📖");
            coverLabel.setFont(new Font("Segoe UI", Font.BOLD, 50));
            coverLabel.setForeground(new Color(94, 48, 35));
            coverLabel.setOpaque(true);
            coverLabel.setBackground(new Color(200, 180, 160));
            coverLabel.setPreferredSize(new Dimension(100, 130));
            coverLabel.setHorizontalAlignment(JLabel.CENTER);
        }
        coverPanel.add(coverLabel);
        bottomPanel.add(coverPanel);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // OK Button
        JButton okButton = new JButton("OK");
        okButton.setFont(new Font("Tahoma", Font.BOLD, 14));
        okButton.setBackground(new Color(94, 48, 35));
        okButton.setForeground(Color.WHITE);
        okButton.setFocusPainted(false);
        okButton.setPreferredSize(new Dimension(100, 35));
        okButton.setMaximumSize(new Dimension(100, 35));
        okButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        okButton.addActionListener(e -> dispose());
        bottomPanel.add(okButton);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        getContentPane().add(mainPanel);
    }
    
    private int addField(JPanel panel, String labelText, String valueText, int row) {
        // Create label with its own constraints
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Tahoma", Font.BOLD, 14));
        label.setForeground(new Color(94, 48, 35));
        
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(8, 10, 8, 10);
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        panel.add(label, labelConstraints);
        
        // Create value with its own constraints
        JLabel value = new JLabel(valueText);
        value.setFont(new Font("Tahoma", Font.PLAIN, 14));
        value.setForeground(new Color(60, 60, 60));
        
        GridBagConstraints valueConstraints = new GridBagConstraints();
        valueConstraints.anchor = GridBagConstraints.WEST;
        valueConstraints.insets = new Insets(8, 10, 8, 10);
        valueConstraints.gridx = 1;
        valueConstraints.gridy = row;
        panel.add(value, valueConstraints);
        
        return row + 1;
    }
    
    private ImageIcon loadBookCover(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return null;
        }
        
        try {
            File imgFile = new File(COVER_IMAGES_PATH + imagePath);
            if (imgFile.exists()) {
                return new ImageIcon(imgFile.getAbsolutePath());
            }
            
            if (imagePath.startsWith("http")) {
                URL url = new URL(imagePath);
                return new ImageIcon(url);
            }
            
            return null;
        } catch (Exception e) {
            System.err.println("Error loading image: " + imagePath);
            return null;
        }
    }
}