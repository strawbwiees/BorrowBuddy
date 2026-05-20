package library;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.io.File;
import javax.swing.filechooser.FileNameExtensionFilter;

public class AddBookDialog extends JDialog {
    private JTextField titleField;
    private JTextField authorField;
    private JTextField genreField;
    private JTextField publisherField;
    private JTextField isbnField;
    private JTextField publishDateField;
    private JTextField totalCopiesField;
    private JLabel coverImageLabel;
    private String selectedImagePath = null;
    private Connection con;
    
    public AddBookDialog(Connection con) {
        this.con = con;
        setTitle("Add New Book");
        setModal(true);
        setSize(500, 650);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(243, 233, 220));
        
        // Title
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        titleField = new JTextField(20);
        addField(mainPanel, titleLabel, titleField);
        
        // Author
        JLabel authorLabel = new JLabel("Author:");
        authorLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        authorField = new JTextField(20);
        addField(mainPanel, authorLabel, authorField);
        
        // Genre
        JLabel genreLabel = new JLabel("Genre:");
        genreLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        genreField = new JTextField(20);
        addField(mainPanel, genreLabel, genreField);
        
        // Publisher
        JLabel publisherLabel = new JLabel("Publisher:");
        publisherLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        publisherField = new JTextField(20);
        addField(mainPanel, publisherLabel, publisherField);
        
        // ISBN
        JLabel isbnLabel = new JLabel("ISBN:");
        isbnLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        isbnField = new JTextField(20);
        addField(mainPanel, isbnLabel, isbnField);
        
        // Publish Date
        JLabel publishDateLabel = new JLabel("Publish Date (YYYY-MM-DD):");
        publishDateLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        publishDateField = new JTextField(20);
        addField(mainPanel, publishDateLabel, publishDateField);
        
        // Total Copies
        JLabel totalCopiesLabel = new JLabel("Total Copies:");
        totalCopiesLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        totalCopiesField = new JTextField(20);
        addField(mainPanel, totalCopiesLabel, totalCopiesField);
        
        // Cover Image
        JLabel coverLabel = new JLabel("Cover Image:");
        coverLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        JPanel coverPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        coverPanel.setBackground(new Color(243, 233, 220));
        coverPanel.add(coverLabel);
        
        JButton uploadButton = new JButton("Choose Image");
        uploadButton.setBackground(new Color(94, 48, 35));
        uploadButton.setForeground(Color.WHITE);
        uploadButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                FileNameExtensionFilter filter = new FileNameExtensionFilter(
                    "Image Files", "jpg", "jpeg", "png", "gif");
                fileChooser.setFileFilter(filter);
                int result = fileChooser.showOpenDialog(AddBookDialog.this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fileChooser.getSelectedFile();
                    selectedImagePath = selectedFile.getName();
                    coverImageLabel.setText("Selected: " + selectedImagePath);
                    coverImageLabel.setForeground(new Color(0, 150, 0));
                    
                    // Copy file to book_covers folder
                    try {
                        File destDir = new File("book_covers");
                        if (!destDir.exists()) {
                            destDir.mkdirs();
                        }
                        File destFile = new File(destDir, selectedFile.getName());
                        java.nio.file.Files.copy(selectedFile.toPath(), destFile.toPath(), 
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });
        coverPanel.add(uploadButton);
        
        coverImageLabel = new JLabel("No image selected");
        coverImageLabel.setFont(new Font("Tahoma", Font.ITALIC, 11));
        coverImageLabel.setForeground(Color.GRAY);
        coverPanel.add(coverImageLabel);
        
        mainPanel.add(coverPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(new Color(243, 233, 220));
        
        JButton addButton = new JButton("Add Book");
        addButton.setBackground(new Color(190, 129, 88));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addBook();
            }
        });
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel);
        
        add(mainPanel);
    }
    
    private void addField(JPanel panel, JLabel label, JTextField field) {
        JPanel fieldPanel = new JPanel(new BorderLayout(5, 5));
        fieldPanel.setBackground(new Color(243, 233, 220));
        fieldPanel.setBorder(new EmptyBorder(5, 0, 5, 0));
        fieldPanel.add(label, BorderLayout.NORTH);
        fieldPanel.add(field, BorderLayout.CENTER);
        panel.add(fieldPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
    }
    
    private void addBook() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String genre = genreField.getText().trim();
        String publisher = publisherField.getText().trim();
        String isbn = isbnField.getText().trim();
        String publishDate = publishDateField.getText().trim();
        String totalCopiesStr = totalCopiesField.getText().trim();
        
        if (title.isEmpty() || author.isEmpty() || totalCopiesStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title, Author, and Total Copies are required!");
            return;
        }
        
        try {
            int totalCopies = Integer.parseInt(totalCopiesStr);
            
            String query = "INSERT INTO Books (title, author, genre, publisher, isbn, publish_date, total_copies, available_copies, cover_image_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, title);
            pst.setString(2, author);
            pst.setString(3, genre.isEmpty() ? null : genre);
            pst.setString(4, publisher.isEmpty() ? null : publisher);
            pst.setString(5, isbn.isEmpty() ? null : isbn);
            pst.setString(6, publishDate.isEmpty() ? null : publishDate);
            pst.setInt(7, totalCopies);
            pst.setInt(8, totalCopies); // available_copies starts same as total_copies
            pst.setString(9, selectedImagePath);
            
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Book added successfully!");
            dispose();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Total Copies must be a number!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding book: " + e.getMessage());
            e.printStackTrace();
        }
    }
}