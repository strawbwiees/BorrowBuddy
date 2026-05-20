package library;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class EditBookDialog extends JDialog {

    private JTextField txtBookID, txtTitle, txtAuthor, txtGenre, txtPublisher, txtDate, txtISBN;
    private JButton btnUpdate; // Declare as instance variable
    private Connection con;
    private Homepage homepage;

    // Default constructor
    public EditBookDialog() {
        initializeUI();
    }

    // Constructor used by Homepage
    public EditBookDialog(Homepage homepage, Connection con, int id) {
        this.homepage = homepage;
        this.con = con;
        initializeUI();
        
        // If an ID is provided (not 0), set it and load
        if (id > 0) {
            txtBookID.setText(String.valueOf(id));
            txtBookID.setEditable(false);
            loadBookWithConnection();
        } else {
            // Make Book ID editable so user can type it
            txtBookID.setEditable(true);
            txtBookID.requestFocus();
        }
    }

    private void initializeUI() {
        setTitle("Edit Book");
        setSize(477, 450);
        setLocationRelativeTo(null);
        getContentPane().setLayout(null);
        getContentPane().setBackground(new Color(243, 233, 220));
        setModal(true); // Make dialog modal

        JLabel lblTitle = new JLabel("EDIT BOOK");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setBounds(150, 10, 200, 30);
        getContentPane().add(lblTitle);

        int x1 = 30, x2 = 150, y = 60, gap = 40;

        addLabel("Book ID:", x1, y);
        txtBookID = addField(x2, y);

        JButton btnLoad = new JButton("Load");
        btnLoad.setBounds(360, 60, 80, 25);
        getContentPane().add(btnLoad);

        y += gap;
        addLabel("Title:", x1, y);
        txtTitle = addField(x2, y);
        txtTitle.setEditable(false);
        txtTitle.setBackground(new Color(240, 240, 240));

        y += gap;
        addLabel("Author:", x1, y);
        txtAuthor = addField(x2, y);
        txtAuthor.setEditable(false);
        txtAuthor.setBackground(new Color(240, 240, 240));

        y += gap;
        addLabel("Genre:", x1, y);
        txtGenre = addField(x2, y);
        txtGenre.setEditable(false);
        txtGenre.setBackground(new Color(240, 240, 240));

        y += gap;
        addLabel("Publisher:", x1, y);
        txtPublisher = addField(x2, y);
        txtPublisher.setEditable(false);
        txtPublisher.setBackground(new Color(240, 240, 240));

        y += gap;
        addLabel("Publish Date:", x1, y);
        txtDate = addField(x2, y);
        txtDate.setEditable(false);
        txtDate.setBackground(new Color(240, 240, 240));

        y += gap;
        addLabel("ISBN:", x1, y);
        txtISBN = addField(x2, y);
        txtISBN.setEditable(false);
        txtISBN.setBackground(new Color(240, 240, 240));

        btnUpdate = new JButton("UPDATE");
        btnUpdate.setBounds(90, 340, 120, 30);
        btnUpdate.setEnabled(false); // Disabled until book is loaded
        getContentPane().add(btnUpdate);

        JButton btnCancel = new JButton("CANCEL");
        btnCancel.setBounds(250, 340, 120, 30);
        getContentPane().add(btnCancel);

        btnCancel.addActionListener(e -> dispose());
        btnLoad.addActionListener(e -> loadBook());
        btnUpdate.addActionListener(e -> updateBook());
    }

    private JTextField addField(int x, int y) {
        JTextField tf = new JTextField();
        tf.setBounds(x, y, 200, 25);
        getContentPane().add(tf);
        return tf;
    }

    private void addLabel(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(x, y, 120, 25);
        getContentPane().add(lbl);
    }

    private Connection connect() throws Exception {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/LibraryManagement",
                "root",
                "hoshi060222"
        );
    }

    private void loadBook() {
        String bookId = txtBookID.getText().trim();
        if (bookId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Book ID");
            return;
        }
        
        try (Connection con = connect()) {
            String sql = "SELECT * FROM Books WHERE book_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, bookId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                txtTitle.setText(rs.getString("title"));
                txtAuthor.setText(rs.getString("author"));
                txtGenre.setText(rs.getString("genre"));
                txtPublisher.setText(rs.getString("publisher"));
                txtDate.setText(rs.getString("publish_date"));
                txtISBN.setText(rs.getString("isbn"));
                
                // Enable editing of fields
                txtTitle.setEditable(true);
                txtAuthor.setEditable(true);
                txtGenre.setEditable(true);
                txtPublisher.setEditable(true);
                txtDate.setEditable(true);
                txtISBN.setEditable(true);
                
                // Change background color to indicate editable
                txtTitle.setBackground(Color.WHITE);
                txtAuthor.setBackground(Color.WHITE);
                txtGenre.setBackground(Color.WHITE);
                txtPublisher.setBackground(Color.WHITE);
                txtDate.setBackground(Color.WHITE);
                txtISBN.setBackground(Color.WHITE);
                
                // Enable update button
                btnUpdate.setEnabled(true);
                
                txtBookID.setEditable(false);
            } else {
                JOptionPane.showMessageDialog(this, "Book not found!");
                clearFields();
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading book: " + e.getMessage());
        }
    }

    private void loadBookWithConnection() {
        try {
            String sql = "SELECT * FROM Books WHERE book_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(txtBookID.getText()));

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                txtTitle.setText(rs.getString("title"));
                txtAuthor.setText(rs.getString("author"));
                txtGenre.setText(rs.getString("genre"));
                txtPublisher.setText(rs.getString("publisher"));
                txtDate.setText(rs.getString("publish_date"));
                txtISBN.setText(rs.getString("isbn"));
                
                // Enable editing of fields
                txtTitle.setEditable(true);
                txtAuthor.setEditable(true);
                txtGenre.setEditable(true);
                txtPublisher.setEditable(true);
                txtDate.setEditable(true);
                txtISBN.setEditable(true);
                
                // Change background color to indicate editable
                txtTitle.setBackground(Color.WHITE);
                txtAuthor.setBackground(Color.WHITE);
                txtGenre.setBackground(Color.WHITE);
                txtPublisher.setBackground(Color.WHITE);
                txtDate.setBackground(Color.WHITE);
                txtISBN.setBackground(Color.WHITE);
                
                // Enable update button
                btnUpdate.setEnabled(true);
            } else {
                JOptionPane.showMessageDialog(this, "Book not found");
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading book: " + e.getMessage());
        }
    }
    
    private void clearFields() {
        txtTitle.setText("");
        txtAuthor.setText("");
        txtGenre.setText("");
        txtPublisher.setText("");
        txtDate.setText("");
        txtISBN.setText("");
        
        txtTitle.setEditable(false);
        txtAuthor.setEditable(false);
        txtGenre.setEditable(false);
        txtPublisher.setEditable(false);
        txtDate.setEditable(false);
        txtISBN.setEditable(false);
        
        txtTitle.setBackground(new Color(240, 240, 240));
        txtAuthor.setBackground(new Color(240, 240, 240));
        txtGenre.setBackground(new Color(240, 240, 240));
        txtPublisher.setBackground(new Color(240, 240, 240));
        txtDate.setBackground(new Color(240, 240, 240));
        txtISBN.setBackground(new Color(240, 240, 240));
        
        btnUpdate.setEnabled(false);
    }

    private void updateBook() {
        String bookId = txtBookID.getText();
        if (bookId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Book ID is required");
            return;
        }
        
        Connection updateCon = null;
        try {
            // Use the passed connection if available, otherwise create new one
            if (con != null) {
                updateCon = con;
            } else {
                updateCon = connect();
            }
            
            String sql = "UPDATE Books SET title=?, author=?, genre=?, publisher=?, publish_date=?, isbn=? WHERE book_id=?";

            PreparedStatement ps = updateCon.prepareStatement(sql);
            ps.setString(1, txtTitle.getText());
            ps.setString(2, txtAuthor.getText());
            ps.setString(3, txtGenre.getText());
            ps.setString(4, txtPublisher.getText());
            ps.setString(5, txtDate.getText());
            ps.setString(6, txtISBN.getText());
            ps.setString(7, bookId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Book updated successfully");
                dispose();
                // Refresh the homepage display using public method
                if (homepage != null) {
                    homepage.refreshBookDisplay();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Update failed");
            }
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating book: " + e.getMessage());
        }
    }
}