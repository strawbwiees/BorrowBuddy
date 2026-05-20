package library;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class IssueBookDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private final JPanel contentPanel = new JPanel();
    private JTextField txtBookID;
    private JTextField txtBookTitle;
    private JTextField txtStudentID;
    private JTextField txtStudentName;
    private JTextField txtStudentEmail;
    private JComboBox<String> cmbRole;
    private JTextField txtBorrowDate;
    private JTextField txtReturnDate;
    private JTextField txtAvailableCopies;
    private Connection con;
    private Homepage parent;
    
    private String bookTitle;
    private String borrowerContact;
    private boolean isNewBorrower;

    public IssueBookDialog(Homepage parent, Connection connection) {
        super(parent, "Issue Book", true);
        this.parent = parent;
        this.con = connection;
        
        setBounds(100, 100, 724, 580);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        contentPanel.setBackground(new Color(243, 233, 220));
        contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPanel);
        contentPanel.setLayout(null);
        
        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(94, 48, 35));
        headerPanel.setBounds(0, 0, 722, 60);
        contentPanel.add(headerPanel);
        headerPanel.setLayout(null);
        
        JLabel lblTitle = new JLabel("ISSUE BOOK");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblTitle.setBounds(20, 15, 200, 30);
        headerPanel.add(lblTitle);
        
        // Labels & Fields
        int lblX = 50, fldX = 160, y = 90, gap = 55;
        int fieldWidth = 250;
        
        // Book ID
        JLabel lblBookID = new JLabel("Book ID:");
        lblBookID.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblBookID.setBounds(lblX, y, 100, 25);
        contentPanel.add(lblBookID);
        
        txtBookID = new JTextField();
        txtBookID.setBounds(fldX, y, 150, 28);
        contentPanel.add(txtBookID);
        
        JButton btnCheckBook = new JButton("Check");
        btnCheckBook.setForeground(Color.WHITE);
        btnCheckBook.setBackground(new Color(190, 129, 88));
        btnCheckBook.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnCheckBook.setBounds(fldX + 160, y, 90, 28);
        contentPanel.add(btnCheckBook);
        
        // Book Title
        JLabel lblBookTitle = new JLabel("Book Title:");
        lblBookTitle.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblBookTitle.setBounds(lblX, y + gap, 100, 25);
        contentPanel.add(lblBookTitle);
        
        txtBookTitle = new JTextField();
        txtBookTitle.setBounds(160, 145, 280, 28);
        txtBookTitle.setEditable(false);
        txtBookTitle.setBackground(new Color(225, 214, 201));
        contentPanel.add(txtBookTitle);
        
        // Available Copies
        JLabel lblAvailableCopies = new JLabel("Available Copies:");
        lblAvailableCopies.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblAvailableCopies.setBounds(464, 145, 140, 25);
        contentPanel.add(lblAvailableCopies);
        
        txtAvailableCopies = new JTextField();
        txtAvailableCopies.setBounds(614, 145, 60, 28);
        txtAvailableCopies.setEditable(false);
        txtAvailableCopies.setBackground(new Color(225, 214, 201));
        contentPanel.add(txtAvailableCopies);
        
        // Student ID
        JLabel lblStudentID = new JLabel("ID Number:");
        lblStudentID.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblStudentID.setBounds(lblX, y + gap * 2, 100, 25);
        contentPanel.add(lblStudentID);
        
        txtStudentID = new JTextField();
        txtStudentID.setBounds(fldX, y + gap * 2, 150, 28);
        contentPanel.add(txtStudentID);
        
        JButton btnCheckStudent = new JButton("Check");
        btnCheckStudent.setForeground(Color.WHITE);
        btnCheckStudent.setBackground(new Color(190, 129, 88));
        btnCheckStudent.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnCheckStudent.setBounds(fldX + 160, y + gap * 2, 90, 28);
        contentPanel.add(btnCheckStudent);
        
        // Student Name
        JLabel lblStudentName = new JLabel("Name:");
        lblStudentName.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblStudentName.setBounds(lblX, y + gap * 3, 100, 25);
        contentPanel.add(lblStudentName);
        
        txtStudentName = new JTextField();
        txtStudentName.setBounds(fldX, y + gap * 3, fieldWidth, 28);
        contentPanel.add(txtStudentName);
        
        // Student Email
        JLabel lblStudentEmail = new JLabel("Email:");
        lblStudentEmail.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblStudentEmail.setBounds(lblX, y + gap * 4, 100, 25);
        contentPanel.add(lblStudentEmail);
        
        txtStudentEmail = new JTextField();
        txtStudentEmail.setBounds(fldX, y + gap * 4, fieldWidth, 28);
        contentPanel.add(txtStudentEmail);
        
        // Role
        JLabel lblRole = new JLabel("Role:");
        lblRole.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblRole.setBounds(lblX, y + gap * 5, 100, 25);
        contentPanel.add(lblRole);
        
        cmbRole = new JComboBox<>(new String[]{"student", "teacher"});
        cmbRole.setBounds(fldX, y + gap * 5, 150, 28);
        contentPanel.add(cmbRole);
        
        // Borrow Date
        JLabel lblBorrowDate = new JLabel("Borrow Date:");
        lblBorrowDate.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblBorrowDate.setBounds(lblX, y + gap * 6, 100, 25);
        contentPanel.add(lblBorrowDate);
        
        txtBorrowDate = new JTextField();
        txtBorrowDate.setBounds(fldX, y + gap * 6, 150, 28);
        txtBorrowDate.setEditable(false);
        txtBorrowDate.setBackground(new Color(225, 214, 201));
        contentPanel.add(txtBorrowDate);
        
        // Return Date
        JLabel lblReturnDate = new JLabel("Return Date:");
        lblReturnDate.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblReturnDate.setBounds(lblX + 280, y + gap * 6, 100, 25);
        contentPanel.add(lblReturnDate);
        
        txtReturnDate = new JTextField();
        txtReturnDate.setBounds(lblX + 390, y + gap * 6, 150, 28);
        txtReturnDate.setEditable(false);
        txtReturnDate.setBackground(new Color(225, 214, 201));
        contentPanel.add(txtReturnDate);
        
        // Borrowing Period Info Panel
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(new Color(225, 214, 201));
        infoPanel.setBounds(50, 420, 620, 50);
        infoPanel.setLayout(new GridLayout(1, 2, 10, 0));
        contentPanel.add(infoPanel);
        
        // Buttons
        JButton btnIssue = new JButton("Issue Book");
        btnIssue.setForeground(Color.WHITE);
        btnIssue.setBackground(new Color(94, 48, 35));
        btnIssue.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnIssue.setBounds(393, 490, 140, 35);
        contentPanel.add(btnIssue);
        
        JButton btnClear = new JButton("Clear");
        btnClear.setForeground(new Color(94, 48, 35));
        btnClear.setBackground(new Color(225, 214, 201));
        btnClear.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnClear.setBounds(554, 490, 120, 35);
        contentPanel.add(btnClear);
        
        // Set default dates
        setDefaultDates();
        
        // Listeners
        btnClear.addActionListener(e -> clearForm());
        
        btnCheckBook.addActionListener(e -> fetchBookDetails());
        
        btnCheckStudent.addActionListener(e -> fetchBorrowerDetails());
        
        btnIssue.addActionListener(e -> processIssueBook());
        
        cmbRole.addActionListener(e -> updateDueDate());
        
        // Also fetch when focus lost (for convenience)
        txtBookID.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                fetchBookDetails();
            }
        });
        
        txtStudentID.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                fetchBorrowerDetails();
            }
        });
    }
    
    private void setDefaultDates() {
        LocalDate today = LocalDate.now();
        txtBorrowDate.setText(today.format(DateTimeFormatter.ISO_LOCAL_DATE));
        updateDueDate();
    }
    
    private void updateDueDate() {
        String selectedRole = (String) cmbRole.getSelectedItem();
        // Student: 3 days, Teacher: 7 days
        int loanPeriod = "teacher".equals(selectedRole) ? 7 : 3;
        LocalDate dueDate = LocalDate.now().plusDays(loanPeriod);
        txtReturnDate.setText(dueDate.format(DateTimeFormatter.ISO_LOCAL_DATE));
    }
    
    private void fetchBookDetails() {
        String bookIdText = txtBookID.getText().trim();
        if (bookIdText.isEmpty()) return;
        
        try {
            int bookId = Integer.parseInt(bookIdText);
            String query = "SELECT title, available_copies FROM Books WHERE book_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, bookId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                bookTitle = rs.getString("title");
                txtBookTitle.setText(bookTitle);
                int availableCopies = rs.getInt("available_copies");
                txtAvailableCopies.setText(String.valueOf(availableCopies));
                
                if (availableCopies <= 0) {
                    JOptionPane.showMessageDialog(this, 
                        "No available copies of this book!", 
                        "Unavailable", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                txtBookTitle.setText("");
                txtAvailableCopies.setText("");
                bookTitle = null;
                JOptionPane.showMessageDialog(this, "Book not found!", "Error", JOptionPane.ERROR_MESSAGE);
            }
            rs.close();
            pst.close();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Book ID!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void fetchBorrowerDetails() {
        String borrowerId = txtStudentID.getText().trim();
        if (borrowerId.isEmpty()) return;
        
        try {
            String query = "SELECT name, email, role, contact_number FROM Borrowers WHERE borrower_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, borrowerId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                txtStudentName.setText(rs.getString("name"));
                txtStudentEmail.setText(rs.getString("email"));
                cmbRole.setSelectedItem(rs.getString("role"));
                borrowerContact = rs.getString("contact_number");
                isNewBorrower = false;
            } else {
                txtStudentName.setText("");
                txtStudentEmail.setText("");
                cmbRole.setSelectedIndex(0);
                borrowerContact = "";
                isNewBorrower = true;
            }
            rs.close();
            pst.close();
        } catch (SQLException e) {
            txtStudentName.setText("");
            txtStudentEmail.setText("");
            isNewBorrower = true;
        }
    }
    
    private void processIssueBook() {
        String bookId = txtBookID.getText().trim();
        String borrowerId = txtStudentID.getText().trim();
        String borrowerName = txtStudentName.getText().trim();
        String email = txtStudentEmail.getText().trim();
        String role = (String) cmbRole.getSelectedItem();
        
        // Validation
        if (bookId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Book ID", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (borrowerId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Student ID", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (borrowerName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Student Name", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Student Email", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Check if book exists and has available copies
            String checkBook = "SELECT book_id, title, available_copies FROM Books WHERE book_id = ?";
            PreparedStatement checkPst = con.prepareStatement(checkBook);
            checkPst.setInt(1, Integer.parseInt(bookId));
            ResultSet bookRs = checkPst.executeQuery();
            
            if (!bookRs.next()) {
                JOptionPane.showMessageDialog(this, "Book not found!", "Error", JOptionPane.ERROR_MESSAGE);
                bookRs.close();
                checkPst.close();
                return;
            }
            
            int availableCopies = bookRs.getInt("available_copies");
            bookTitle = bookRs.getString("title");
            
            if (availableCopies <= 0) {
                JOptionPane.showMessageDialog(this, "No available copies of this book!", "Error", JOptionPane.ERROR_MESSAGE);
                bookRs.close();
                checkPst.close();
                return;
            }
            bookRs.close();
            checkPst.close();
            
            // Check if borrower exists, if not, insert as new
            String checkBorrower = "SELECT name, role, email, contact_number FROM Borrowers WHERE borrower_id = ?";
            PreparedStatement borrowerPst = con.prepareStatement(checkBorrower);
            borrowerPst.setString(1, borrowerId);
            ResultSet borrowerRs = borrowerPst.executeQuery();
            
            boolean isNew = false;
            if (!borrowerRs.next()) {
                isNew = true;
                borrowerRs.close();
                borrowerPst.close();
                
                String contact = borrowerContact != null && !borrowerContact.isEmpty() ? 
                                 borrowerContact : JOptionPane.showInputDialog(this, "Enter Contact Number:");
                if (contact == null || contact.trim().isEmpty()) return;
                
                String insertBorrower = "INSERT INTO Borrowers (borrower_id, name, email, contact_number, role) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement insertPst = con.prepareStatement(insertBorrower);
                insertPst.setString(1, borrowerId);
                insertPst.setString(2, borrowerName);
                insertPst.setString(3, email);
                insertPst.setString(4, contact);
                insertPst.setString(5, role);
                insertPst.executeUpdate();
                insertPst.close();
            } else {
                borrowerRs.close();
                borrowerPst.close();
            }
            
            // Check if borrower already has this book (not returned)
            String checkExisting = "SELECT borrow_id FROM Borrowing WHERE book_id = ? AND borrower_id = ? AND return_date IS NULL";
            PreparedStatement existingPst = con.prepareStatement(checkExisting);
            existingPst.setInt(1, Integer.parseInt(bookId));
            existingPst.setString(2, borrowerId);
            ResultSet existingRs = existingPst.executeQuery();
            
            if (existingRs.next()) {
                JOptionPane.showMessageDialog(this, "This borrower already has this book borrowed!", "Error", JOptionPane.ERROR_MESSAGE);
                existingRs.close();
                existingPst.close();
                return;
            }
            existingRs.close();
            existingPst.close();
            
            // Process the borrowing - Student: 3 days, Teacher: 7 days
            int loanPeriod = role.equals("teacher") ? 7 : 3;
            String borrowDate = txtBorrowDate.getText();
            String dueDate = txtReturnDate.getText();
            
            con.setAutoCommit(false);
            
            String insertQuery = "INSERT INTO Borrowing (book_id, borrower_id, borrow_date, due_date, return_date, status) VALUES (?, ?, ?, ?, NULL, 'borrowed')";
            PreparedStatement insertPst = con.prepareStatement(insertQuery);
            insertPst.setInt(1, Integer.parseInt(bookId));
            insertPst.setString(2, borrowerId);
            insertPst.setString(3, borrowDate);
            insertPst.setString(4, dueDate);
            insertPst.executeUpdate();
            
            String updateCopies = "UPDATE Books SET available_copies = available_copies - 1 WHERE book_id = ?";
            PreparedStatement updatePst = con.prepareStatement(updateCopies);
            updatePst.setInt(1, Integer.parseInt(bookId));
            updatePst.executeUpdate();
            
            con.commit();
            
            String message = "✅ Book issued successfully!\n\n";
            message += "Book: " + bookTitle + "\n";
            message += "━━━━━━━━━━━━━━━━━━━━\n";
            message += "Borrower Information:\n";
            message += "ID: " + borrowerId + "\n";
            message += "Name: " + borrowerName + "\n";
            message += "Role: " + role.toUpperCase() + "\n";
            message += "Email: " + email + "\n";
            message += "━━━━━━━━━━━━━━━━━━━━\n";
            message += "Borrow Date: " + borrowDate + "\n";
            message += "Due Date: " + dueDate + " (" + loanPeriod + " days)\n";
            message += "⚠️ Late fee: ₱50/day after due date\n";
            
            if (isNew) {
                message += "\n📝 New borrower has been automatically registered in the system!";
            }
            
            JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            dispose();
            
            insertPst.close();
            updatePst.close();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Book ID!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void clearForm() {
        txtBookID.setText("");
        txtBookTitle.setText("");
        txtAvailableCopies.setText("");
        txtStudentID.setText("");
        txtStudentName.setText("");
        txtStudentEmail.setText("");
        cmbRole.setSelectedIndex(0);
        setDefaultDates();
        bookTitle = null;
        borrowerContact = null;
        isNewBorrower = false;
        txtBookID.requestFocus();
    }
}