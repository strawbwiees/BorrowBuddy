package library;

//ANICIETE
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ReturnBookDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private final JPanel contentPanel = new JPanel();
    private JTextField txtBookID;
    private JTextField txtBorrowerID;
    private JTextField txtReturnDate;
    private JTextField txtFine;
    private JTextField txtBookTitle;
    private JTextField txtBorrowerName;
    private Connection con;
    private Homepage parent;

    public ReturnBookDialog(Homepage parent) {
        super(parent, "Return Book", true);
        this.parent = parent;
        
        // Initialize database connection
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/LibraryManagement", "root", "hoshi060222");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        
        setBounds(100, 100, 550, 500);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        contentPanel.setBackground(new Color(243, 233, 220));
        contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPanel);
        contentPanel.setLayout(null);
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(94, 48, 35));
        headerPanel.setBounds(0, 0, 550, 60);
        contentPanel.add(headerPanel);
        headerPanel.setLayout(null);
        
        JLabel lblTitle = new JLabel("RETURN BOOK");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblTitle.setBounds(20, 15, 200, 30);
        headerPanel.add(lblTitle);
        
        // Labels & Fields
        int lblX = 50, fldX = 180, y = 90, gap = 55;
        
        JLabel lblBookID = new JLabel("Book ID:");
        lblBookID.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblBookID.setBounds(lblX, y, 120, 25);
        contentPanel.add(lblBookID);
        
        txtBookID = new JTextField();
        txtBookID.setBounds(fldX, y, 200, 28);
        contentPanel.add(txtBookID);
        
        JButton btnCheck = new JButton("Check");
        btnCheck.setForeground(Color.WHITE);
        btnCheck.setBackground(new Color(190, 129, 88));
        btnCheck.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnCheck.setBounds(400, y, 100, 28);
        contentPanel.add(btnCheck);
        
        JLabel lblBookTitle = new JLabel("Book Title:");
        lblBookTitle.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblBookTitle.setBounds(lblX, y + gap, 120, 25);
        contentPanel.add(lblBookTitle);
        
        txtBookTitle = new JTextField();
        txtBookTitle.setBounds(fldX, y + gap, 320, 28);
        txtBookTitle.setEditable(false);
        txtBookTitle.setBackground(new Color(225, 214, 201));
        contentPanel.add(txtBookTitle);
        
        JLabel lblBorrowerID = new JLabel("Borrower ID:");
        lblBorrowerID.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblBorrowerID.setBounds(lblX, y + gap*2, 120, 25);
        contentPanel.add(lblBorrowerID);
        
        txtBorrowerID = new JTextField();
        txtBorrowerID.setBounds(fldX, y + gap*2, 200, 28);
        contentPanel.add(txtBorrowerID);
        
        JLabel lblBorrowerName = new JLabel("Borrower Name:");
        lblBorrowerName.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblBorrowerName.setBounds(lblX, y + gap*3, 120, 25);
        contentPanel.add(lblBorrowerName);
        
        txtBorrowerName = new JTextField();
        txtBorrowerName.setBounds(fldX, y + gap*3, 320, 28);
        txtBorrowerName.setEditable(false);
        txtBorrowerName.setBackground(new Color(225, 214, 201));
        contentPanel.add(txtBorrowerName);
        
        JLabel lblReturnDate = new JLabel("Return Date:");
        lblReturnDate.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblReturnDate.setBounds(lblX, y + gap*4, 120, 25);
        contentPanel.add(lblReturnDate);
        
        txtReturnDate = new JTextField(LocalDate.now().toString());
        txtReturnDate.setBounds(fldX, y + gap*4, 320, 28);
        txtReturnDate.setEditable(false);
        txtReturnDate.setBackground(new Color(225, 214, 201));
        contentPanel.add(txtReturnDate);
        
        JLabel lblFine = new JLabel("Fine (₱):");
        lblFine.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblFine.setBounds(lblX, y + gap*5, 120, 25);
        contentPanel.add(lblFine);
        
        txtFine = new JTextField("0.00");
        txtFine.setBounds(fldX, y + gap*5, 320, 28);
        txtFine.setEditable(false);
        txtFine.setBackground(new Color(225, 214, 201));
        contentPanel.add(txtFine);
        
        // Buttons
        JButton btnReturn = new JButton("Return Book");
        btnReturn.setForeground(Color.WHITE);
        btnReturn.setBackground(new Color(94, 48, 35));
        btnReturn.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnReturn.setBounds(120, 420, 140, 35);
        contentPanel.add(btnReturn);
        
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setForeground(new Color(94, 48, 35));
        btnCancel.setBackground(new Color(225, 214, 201));
        btnCancel.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnCancel.setBounds(290, 420, 120, 35);
        contentPanel.add(btnCancel);
        
        // Listeners
        btnCancel.addActionListener(e -> dispose());
        
        btnCheck.addActionListener(e -> checkStatus());
        
        btnReturn.addActionListener(e -> processReturn());
    }
    
    private void checkStatus() {
        String bookID = txtBookID.getText().trim();
        String borrowerID = txtBorrowerID.getText().trim();
        
        if (bookID.isEmpty() || borrowerID.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both Book ID and Borrower ID.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Check if book exists
            String bookQuery = "SELECT title, available_copies FROM Books WHERE book_id = ?";
            PreparedStatement bookPst = con.prepareStatement(bookQuery);
            bookPst.setInt(1, Integer.parseInt(bookID));
            ResultSet bookRs = bookPst.executeQuery();
            
            if (!bookRs.next()) {
                JOptionPane.showMessageDialog(this, "Book not found!", "Error", JOptionPane.ERROR_MESSAGE);
                bookRs.close();
                bookPst.close();
                return;
            }
            txtBookTitle.setText(bookRs.getString("title"));
            bookRs.close();
            bookPst.close();
            
            // Check borrower info
            String borrowerQuery = "SELECT name FROM Borrowers WHERE borrower_id = ?";
            PreparedStatement borrowerPst = con.prepareStatement(borrowerQuery);
            borrowerPst.setString(1, borrowerID);
            ResultSet borrowerRs = borrowerPst.executeQuery();
            
            if (!borrowerRs.next()) {
                JOptionPane.showMessageDialog(this, "Borrower not found!", "Error", JOptionPane.ERROR_MESSAGE);
                borrowerRs.close();
                borrowerPst.close();
                return;
            }
            txtBorrowerName.setText(borrowerRs.getString("name"));
            borrowerRs.close();
            borrowerPst.close();
            
            // Check borrowing record
            String borrowQuery = "SELECT borrow_id, due_date FROM Borrowing WHERE book_id = ? AND borrower_id = ? AND return_date IS NULL";
            PreparedStatement borrowPst = con.prepareStatement(borrowQuery);
            borrowPst.setInt(1, Integer.parseInt(bookID));
            borrowPst.setString(2, borrowerID);
            ResultSet borrowRs = borrowPst.executeQuery();
            
            if (borrowRs.next()) {
                Date dueDate = borrowRs.getDate("due_date");
                LocalDate today = LocalDate.now();
                
                if (dueDate != null && today.isAfter(dueDate.toLocalDate())) {
                    long daysLate = ChronoUnit.DAYS.between(dueDate.toLocalDate(), today);
                    double fine = daysLate * 50.0; // ₱50 per day overdue
                    txtFine.setText(String.format("%.2f", fine));
                    JOptionPane.showMessageDialog(this, "Record found. Overdue by " + daysLate + " day(s). Fine: ₱" + fine);
                } else {
                    txtFine.setText("0.00");
                    JOptionPane.showMessageDialog(this, "Record found. No fine due.");
                }
                borrowRs.close();
                borrowPst.close();
            } else {
                JOptionPane.showMessageDialog(this, "No active borrowing record found for this book and borrower.", "Not Found", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Book ID format!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void processReturn() {
        String bookID = txtBookID.getText().trim();
        String borrowerID = txtBorrowerID.getText().trim();
        
        if (bookID.isEmpty() || borrowerID.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both Book ID and Borrower ID.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String returnDate = LocalDate.now().toString();
        double fine = Double.parseDouble(txtFine.getText());
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "📖 Return Book Confirmation\n\n" +
            "Book ID: " + bookID + "\n" +
            "Book Title: " + txtBookTitle.getText() + "\n" +
            "Borrower ID: " + borrowerID + "\n" +
            "Borrower Name: " + txtBorrowerName.getText() + "\n" +
            "Return Date: " + returnDate + "\n" +
            (fine > 0 ? "Fine: ₱" + fine + "\n" : "") +
            "\nProceed with return?",
            "Confirm Return", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try {
            con.setAutoCommit(false);
            
            // Get the borrow_id
            String getBorrowId = "SELECT borrow_id FROM Borrowing WHERE book_id = ? AND borrower_id = ? AND return_date IS NULL";
            PreparedStatement getIdPst = con.prepareStatement(getBorrowId);
            getIdPst.setInt(1, Integer.parseInt(bookID));
            getIdPst.setString(2, borrowerID);
            ResultSet idRs = getIdPst.executeQuery();
            
            if (!idRs.next()) {
                con.rollback();
                JOptionPane.showMessageDialog(this, "No active borrowing record found!", "Error", JOptionPane.ERROR_MESSAGE);
                idRs.close();
                getIdPst.close();
                return;
            }
            
            int borrowId = idRs.getInt("borrow_id");
            idRs.close();
            getIdPst.close();
            
            // Update borrowing record
            String updateQuery = "UPDATE Borrowing SET return_date = ?, status = 'returned' WHERE borrow_id = ?";
            PreparedStatement updatePst = con.prepareStatement(updateQuery);
            updatePst.setString(1, returnDate);
            updatePst.setInt(2, borrowId);
            int rowsUpdated = updatePst.executeUpdate();
            
            // Update available copies
            String updateCopies = "UPDATE Books SET available_copies = available_copies + 1 WHERE book_id = ?";
            PreparedStatement updateCopyPst = con.prepareStatement(updateCopies);
            updateCopyPst.setInt(1, Integer.parseInt(bookID));
            int copiesUpdated = updateCopyPst.executeUpdate();
            
            if (rowsUpdated > 0 && copiesUpdated > 0) {
                con.commit();
                
                String message = "✅ Book returned successfully!\n\n";
                message += "Borrower: " + txtBorrowerName.getText() + "\n";
                message += "Book: " + txtBookTitle.getText() + "\n";
                message += "Book ID: " + bookID + "\n";
                message += "Return Date: " + returnDate + "\n";
                if (fine > 0) {
                    message += "💰 Fine to pay: ₱" + fine;
                } else {
                    message += "✅ Returned on time! No fine.";
                }
                
                JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                con.rollback();
                JOptionPane.showMessageDialog(this, "Return failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
            updatePst.close();
            updateCopyPst.close();
            
        } catch (NumberFormatException e) {
            try { con.rollback(); } catch (SQLException ex) {}
            JOptionPane.showMessageDialog(this, "Invalid Book ID format!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            try { con.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}