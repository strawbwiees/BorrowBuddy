package library;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;
import java.awt.event.*;

public class ManageBorrowers extends JDialog {
    private Connection con;
    private JPanel displayPanel;
    private JTextField searchField;
    private JComboBox<String> roleFilter;
    
    public ManageBorrowers(JFrame parent, Connection connection) {
        super(parent, "Manage Borrowers", true);
        this.con = connection;
        
        setSize(900, 650);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        // Top panel with search and add button
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(94, 48, 35));
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setForeground(Color.WHITE);
        searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        searchBtn.setBackground(new Color(190, 129, 88));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.addActionListener(e -> searchBorrowers());
        
        JLabel filterLabel = new JLabel("Filter by Role:");
        filterLabel.setForeground(Color.WHITE);
        roleFilter = new JComboBox<>(new String[]{"All", "Student", "Teacher"});
        roleFilter.addActionListener(e -> searchBorrowers());
        
        JButton addBtn = new JButton("+ Add Borrower");
        addBtn.setBackground(new Color(190, 129, 88));
        addBtn.setForeground(Color.WHITE);
        addBtn.addActionListener(e -> showAddBorrowerDialog());
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setBackground(new Color(190, 129, 88));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadBorrowers());
        
        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(Box.createRigidArea(new Dimension(20, 0)));
        topPanel.add(filterLabel);
        topPanel.add(roleFilter);
        topPanel.add(Box.createRigidArea(new Dimension(20, 0)));
        topPanel.add(addBtn);
        topPanel.add(refreshBtn);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Display panel
        displayPanel = new JPanel();
        displayPanel.setLayout(new BoxLayout(displayPanel, BoxLayout.Y_AXIS));
        displayPanel.setBackground(new Color(225, 214, 201));
        
        JScrollPane scrollPane = new JScrollPane(displayPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(new LineBorder(new Color(94, 48, 35), 1));
        add(scrollPane, BorderLayout.CENTER);
        
        // Bottom panel with close button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(new Color(94, 48, 35));
        JButton closeBtn = new JButton("Close");
        closeBtn.setBackground(new Color(190, 129, 88));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.addActionListener(e -> dispose());
        bottomPanel.add(closeBtn);
        add(bottomPanel, BorderLayout.SOUTH);
        
        loadBorrowers();
    }
    
    private void loadBorrowers() {
        try {
            String query = "SELECT b.*, " +
                          "(SELECT COUNT(*) FROM Borrowing WHERE borrower_id = b.borrower_id AND return_date IS NULL) as active_borrows " +
                          "FROM Borrowers b ORDER BY b.created_date DESC";
            PreparedStatement pst = con.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            displayBorrowers(rs);
            rs.close();
            pst.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading borrowers: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchBorrowers() {
        String keyword = searchField.getText().trim();
        String role = roleFilter.getSelectedItem().toString();
        
        try {
            String query = "SELECT b.*, " +
                          "(SELECT COUNT(*) FROM Borrowing WHERE borrower_id = b.borrower_id AND return_date IS NULL) as active_borrows " +
                          "FROM Borrowers b WHERE (b.name LIKE ? OR b.borrower_id LIKE ? OR b.email LIKE ?)";
            if (!role.equals("All")) {
                query += " AND b.role = ?";
            }
            query += " ORDER BY b.created_date DESC";
            
            PreparedStatement pst = con.prepareStatement(query);
            String searchPattern = "%" + keyword + "%";
            pst.setString(1, searchPattern);
            pst.setString(2, searchPattern);
            pst.setString(3, searchPattern);
            
            if (!role.equals("All")) {
                pst.setString(4, role.toLowerCase());
            }
            
            ResultSet rs = pst.executeQuery();
            displayBorrowers(rs);
            rs.close();
            pst.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching borrowers: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void displayBorrowers(ResultSet rs) throws SQLException {
        displayPanel.removeAll();
        
        boolean hasResults = false;
        while (rs.next()) {
            hasResults = true;
            String borrowerId = rs.getString("borrower_id");
            String name = rs.getString("name");
            String email = rs.getString("email");
            String contact = rs.getString("contact_number");
            String role = rs.getString("role");
            int activeBorrows = rs.getInt("active_borrows");
            
            JPanel card = new JPanel();
            card.setLayout(new BorderLayout());
            card.setBackground(Color.WHITE);
            card.setBorder(new CompoundBorder(
                new LineBorder(new Color(94, 48, 35), 1),
                new EmptyBorder(10, 15, 10, 15)
            ));
            card.setMaximumSize(new Dimension(850, 140));
            card.setPreferredSize(new Dimension(850, 140));
            
            JPanel infoPanel = new JPanel(new GridLayout(3, 2, 10, 5));
            infoPanel.setBackground(Color.WHITE);
            infoPanel.setBorder(new EmptyBorder(5, 10, 5, 10));
            
            JLabel nameLabel = new JLabel("Name:");
            nameLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
            infoPanel.add(nameLabel);
            infoPanel.add(new JLabel(name));
            
            JLabel idLabel = new JLabel("ID:");
            idLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
            infoPanel.add(idLabel);
            infoPanel.add(new JLabel(borrowerId));
            
            JLabel roleLabelTitle = new JLabel("Role:");
            roleLabelTitle.setFont(new Font("Tahoma", Font.BOLD, 12));
            infoPanel.add(roleLabelTitle);
            JLabel roleLabel = new JLabel(role.toUpperCase());
            roleLabel.setForeground(role.equals("student") ? new Color(0, 100, 0) : new Color(100, 0, 100));
            roleLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
            infoPanel.add(roleLabel);
            
            JLabel emailLabel = new JLabel("Email:");
            emailLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
            infoPanel.add(emailLabel);
            infoPanel.add(new JLabel(email));
            
            JLabel contactLabel = new JLabel("Contact:");
            contactLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
            infoPanel.add(contactLabel);
            infoPanel.add(new JLabel(contact));
            
            // Add active borrows info
            JLabel activeLabel = new JLabel("Active Borrows:");
            activeLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
            infoPanel.add(activeLabel);
            JLabel activeCountLabel = new JLabel(String.valueOf(activeBorrows));
            activeCountLabel.setForeground(activeBorrows > 0 ? new Color(200, 100, 0) : new Color(0, 150, 0));
            activeCountLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
            infoPanel.add(activeCountLabel);
            
            card.add(infoPanel, BorderLayout.CENTER);
            
            // Button panel for actions
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(Color.WHITE);
            
            JButton borrowBtn = new JButton("📚 Borrow Book");
            borrowBtn.setBackground(new Color(50, 150, 50));
            borrowBtn.setForeground(Color.WHITE);
            borrowBtn.setFont(new Font("Tahoma", Font.BOLD, 10));
            borrowBtn.addActionListener(e -> showBorrowBookDialog(borrowerId, name));
            
            JButton historyBtn = new JButton("📖 History");
            historyBtn.setBackground(new Color(100, 100, 200));
            historyBtn.setForeground(Color.WHITE);
            historyBtn.setFont(new Font("Tahoma", Font.BOLD, 10));
            historyBtn.addActionListener(e -> showBorrowingHistory(borrowerId, name));
            
            JButton editBtn = new JButton("✏️ Edit");
            editBtn.setBackground(new Color(190, 129, 88));
            editBtn.setForeground(Color.WHITE);
            editBtn.setFont(new Font("Tahoma", Font.BOLD, 10));
            editBtn.addActionListener(e -> showEditBorrowerDialog(borrowerId, name, email, contact, role));
            
            JButton deleteBtn = new JButton("🗑️ Delete");
            deleteBtn.setBackground(new Color(200, 50, 50));
            deleteBtn.setForeground(Color.WHITE);
            deleteBtn.setFont(new Font("Tahoma", Font.BOLD, 10));
            deleteBtn.addActionListener(e -> deleteBorrower(borrowerId, name));
            
            buttonPanel.add(borrowBtn);
            buttonPanel.add(historyBtn);
            buttonPanel.add(editBtn);
            buttonPanel.add(deleteBtn);
            card.add(buttonPanel, BorderLayout.EAST);
            
            displayPanel.add(card);
            displayPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        
        if (!hasResults) {
            JLabel noResults = new JLabel("No borrowers found.");
            noResults.setFont(new Font("Tahoma", Font.BOLD, 14));
            noResults.setAlignmentX(Component.CENTER_ALIGNMENT);
            displayPanel.add(noResults);
        }
        
        displayPanel.revalidate();
        displayPanel.repaint();
    }
    
    private void showBorrowBookDialog(String borrowerId, String borrowerName) {
        JDialog dialog = new JDialog(this, "Borrow Book - " + borrowerName, true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Borrower info display
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("Borrower: " + borrowerName + " (" + borrowerId + ")");
        infoLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        mainPanel.add(infoLabel, gbc);
        
        // Book search/selection
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(new JLabel("Search Book:"), gbc);
        
        JTextField searchBookField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(searchBookField, gbc);
        
        JButton searchBookBtn = new JButton("Search");
        gbc.gridx = 2;
        mainPanel.add(searchBookBtn, gbc);
        
        // Book list
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 3;
        JList<String> bookList = new JList<>();
        bookList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(bookList);
        scrollPane.setPreferredSize(new Dimension(400, 200));
        mainPanel.add(scrollPane, gbc);
        
        // Borrow button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton borrowBtn = new JButton("Borrow Selected Book");
        borrowBtn.setBackground(new Color(50, 150, 50));
        borrowBtn.setForeground(Color.WHITE);
        JButton cancelBtn = new JButton("Cancel");
        
        buttonPanel.add(borrowBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridy = 3;
        mainPanel.add(buttonPanel, gbc);
        
        dialog.add(mainPanel, BorderLayout.CENTER);
        
        // Load available books
        DefaultListModel<String> listModel = new DefaultListModel<>();
        java.util.Map<String, String> bookMap = new java.util.HashMap<>();
        
        Runnable loadBooks = () -> {
            try {
                String query = "SELECT book_id, title FROM Books WHERE status = 'Available' ORDER BY title";
                PreparedStatement pst = con.prepareStatement(query);
                ResultSet rs = pst.executeQuery();
                listModel.clear();
                bookMap.clear();
                while (rs.next()) {
                    String bookId = rs.getString("book_id");
                    String title = rs.getString("title");
                    listModel.addElement(title);
                    bookMap.put(title, bookId);
                }
                rs.close();
                pst.close();
                if (listModel.isEmpty()) {
                    listModel.addElement("No books available for borrowing");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                listModel.addElement("Error loading books: " + ex.getMessage());
            }
        };
        
        searchBookBtn.addActionListener(e -> {
            String keyword = searchBookField.getText().trim();
            try {
                String query = "SELECT book_id, title FROM Books WHERE status = 'Available' AND (title LIKE ? OR author LIKE ?) ORDER BY title";
                PreparedStatement pst = con.prepareStatement(query);
                String pattern = "%" + keyword + "%";
                pst.setString(1, pattern);
                pst.setString(2, pattern);
                ResultSet rs = pst.executeQuery();
                listModel.clear();
                bookMap.clear();
                while (rs.next()) {
                    String bookId = rs.getString("book_id");
                    String title = rs.getString("title");
                    listModel.addElement(title);
                    bookMap.put(title, bookId);
                }
                rs.close();
                pst.close();
                if (listModel.isEmpty()) {
                    listModel.addElement("No books found matching: " + keyword);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error searching books: " + ex.getMessage());
            }
        });
        
        loadBooks.run();
        bookList.setModel(listModel);
        
        borrowBtn.addActionListener(e -> {
            String selectedBook = bookList.getSelectedValue();
            if (selectedBook == null || selectedBook.equals("No books available for borrowing") || 
                selectedBook.startsWith("No books found") || selectedBook.startsWith("Error")) {
                JOptionPane.showMessageDialog(dialog, "Please select a valid book to borrow!");
                return;
            }
            
            String bookId = bookMap.get(selectedBook);
            if (bookId == null) return;
            
            try {
                // Check if borrower can borrow more books (e.g., max 5 books at a time)
                String checkQuery = "SELECT COUNT(*) FROM Borrowing WHERE borrower_id = ? AND return_date IS NULL";
                PreparedStatement checkStmt = con.prepareStatement(checkQuery);
                checkStmt.setString(1, borrowerId);
                ResultSet rs = checkStmt.executeQuery();
                rs.next();
                int activeBorrows = rs.getInt(1);
                rs.close();
                checkStmt.close();
                
                int maxBooks = 5; // Maximum books per borrower
                if (activeBorrows >= maxBooks) {
                    JOptionPane.showMessageDialog(dialog, "Borrower has already borrowed " + maxBooks + " books! Please return some books first.");
                    return;
                }
                
                // Create borrowing record
                String borrowQuery = "INSERT INTO Borrowing (borrower_id, book_id, borrow_date, due_date) VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 14 DAY))";
                PreparedStatement pst = con.prepareStatement(borrowQuery);
                pst.setString(1, borrowerId);
                pst.setString(2, bookId);
                int rows = pst.executeUpdate();
                
                if (rows > 0) {
                    // Update book status
                    String updateBook = "UPDATE Books SET status = 'Borrowed' WHERE book_id = ?";
                    PreparedStatement updateStmt = con.prepareStatement(updateBook);
                    updateStmt.setString(1, bookId);
                    updateStmt.executeUpdate();
                    updateStmt.close();
                    
                    JOptionPane.showMessageDialog(dialog, "Book borrowed successfully!\nDue date: 14 days from today");
                    dialog.dispose();
                    loadBorrowers(); // Refresh the list
                }
                pst.close();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error borrowing book: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void showBorrowingHistory(String borrowerId, String borrowerName) {
        JDialog dialog = new JDialog(this, "Borrowing History - " + borrowerName, true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"Book Title", "Borrow Date", "Due Date", "Return Date", "Status"};
        Object[][] data = {};
        
        try {
            String query = "SELECT b.title, br.borrow_date, br.due_date, br.return_date, " +
                          "CASE WHEN br.return_date IS NOT NULL THEN 'Returned' " +
                          "WHEN br.due_date < CURDATE() THEN 'Overdue' " +
                          "ELSE 'Borrowed' END as status " +
                          "FROM Borrowing br " +
                          "JOIN Books b ON br.book_id = b.book_id " +
                          "WHERE br.borrower_id = ? " +
                          "ORDER BY br.borrow_date DESC";
            
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, borrowerId);
            ResultSet rs = pst.executeQuery();
            
            java.util.ArrayList<Object[]> rows = new java.util.ArrayList<>();
            while (rs.next()) {
                Object[] row = {
                    rs.getString("title"),
                    rs.getDate("borrow_date"),
                    rs.getDate("due_date"),
                    rs.getDate("return_date") != null ? rs.getDate("return_date") : "Not returned",
                    rs.getString("status")
                };
                rows.add(row);
            }
            rs.close();
            pst.close();
            
            data = rows.toArray(new Object[0][]);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(dialog, "Error loading history: " + e.getMessage());
        }
        
        JTable table = new JTable(data, columns);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        
        // Color code status column
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) table.getValueAt(row, 4);
                if (!isSelected) {
                    if ("Overdue".equals(status)) {
                        c.setBackground(new Color(255, 200, 200));
                        c.setForeground(Color.RED);
                    } else if ("Borrowed".equals(status)) {
                        c.setBackground(new Color(255, 255, 200));
                        c.setForeground(new Color(200, 100, 0));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(closeBtn);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showAddBorrowerDialog() {
        JDialog dialog = new JDialog(this, "Add Borrower", true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField idField = new JTextField(20);
        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField contactField = new JTextField(20);
        JComboBox<String> roleField = new JComboBox<>(new String[]{"student", "teacher"});
        
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("ID Number:"), gbc);
        gbc.gridx = 1;
        dialog.add(idField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Contact Number:"), gbc);
        gbc.gridx = 1;
        dialog.add(contactField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        dialog.add(roleField, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(190, 129, 88));
        saveBtn.setForeground(Color.WHITE);
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(150, 150, 150));
        cancelBtn.setForeground(Color.WHITE);
        
        saveBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String contact = contactField.getText().trim();
            String role = roleField.getSelectedItem().toString();
            
            if (id.isEmpty() || name.isEmpty() || email.isEmpty() || contact.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all fields!");
                return;
            }
            
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid email address!");
                return;
            }
            
            try {
                String query = "INSERT INTO Borrowers (borrower_id, name, email, contact_number, role) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pst = con.prepareStatement(query);
                pst.setString(1, id);
                pst.setString(2, name);
                pst.setString(3, email);
                pst.setString(4, contact);
                pst.setString(5, role);
                pst.executeUpdate();
                
                JOptionPane.showMessageDialog(dialog, "Borrower added successfully!");
                dialog.dispose();
                loadBorrowers();
            } catch (SQLException ex) {
                if (ex.getMessage().contains("Duplicate entry")) {
                    JOptionPane.showMessageDialog(dialog, "Borrower ID or Email already exists!");
                } else {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
                }
                ex.printStackTrace();
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        dialog.add(buttonPanel, gbc);
        
        dialog.setVisible(true);
    }
    
    private void showEditBorrowerDialog(String borrowerId, String currentName, String currentEmail, String currentContact, String currentRole) {
        JDialog dialog = new JDialog(this, "Edit Borrower", true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField nameField = new JTextField(currentName, 20);
        JTextField emailField = new JTextField(currentEmail, 20);
        JTextField contactField = new JTextField(currentContact, 20);
        JComboBox<String> roleField = new JComboBox<>(new String[]{"student", "teacher"});
        roleField.setSelectedItem(currentRole);
        
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("ID Number:"), gbc);
        gbc.gridx = 1;
        dialog.add(new JLabel(borrowerId), gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Contact Number:"), gbc);
        gbc.gridx = 1;
        dialog.add(contactField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        dialog.add(roleField, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton updateBtn = new JButton("Update");
        updateBtn.setBackground(new Color(190, 129, 88));
        updateBtn.setForeground(Color.WHITE);
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(150, 150, 150));
        cancelBtn.setForeground(Color.WHITE);
        
        updateBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String contact = contactField.getText().trim();
            String role = roleField.getSelectedItem().toString();
            
            if (name.isEmpty() || email.isEmpty() || contact.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all fields!");
                return;
            }
            
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid email address!");
                return;
            }
            
            try {
                String query = "UPDATE Borrowers SET name = ?, email = ?, contact_number = ?, role = ? WHERE borrower_id = ?";
                PreparedStatement pst = con.prepareStatement(query);
                pst.setString(1, name);
                pst.setString(2, email);
                pst.setString(3, contact);
                pst.setString(4, role);
                pst.setString(5, borrowerId);
                pst.executeUpdate();
                
                JOptionPane.showMessageDialog(dialog, "Borrower updated successfully!");
                dialog.dispose();
                loadBorrowers();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(updateBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        dialog.add(buttonPanel, gbc);
        
        dialog.setVisible(true);
    }
    
    private void deleteBorrower(String borrowerId, String name) {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete borrower:\n" + name + " (" + borrowerId + ")?\n\n" +
            "Note: Borrowers with active book borrowings cannot be deleted.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try {
            // Check if borrower has active borrowings
            String checkQuery = "SELECT COUNT(*) FROM Borrowing WHERE borrower_id = ? AND return_date IS NULL";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setString(1, borrowerId);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int activeBorrows = rs.getInt(1);
            rs.close();
            checkStmt.close();
            
            if (activeBorrows > 0) {
                JOptionPane.showMessageDialog(this, "Cannot delete borrower with " + activeBorrows + " active book borrowings!\nPlease return all books first.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String query = "DELETE FROM Borrowers WHERE borrower_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, borrowerId);
            int deleted = pst.executeUpdate();
            
            if (deleted > 0) {
                JOptionPane.showMessageDialog(this, "Borrower deleted successfully!");
                loadBorrowers();
            }
            pst.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}