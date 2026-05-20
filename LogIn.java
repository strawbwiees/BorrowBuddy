package library;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.JTextArea;

public class LogIn extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField Username;
    private JPasswordField passwordField;
    private Connection con;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    LogIn frame = new LogIn();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public LogIn() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/LibraryManagement", "root", "hoshi060222");
            System.out.println("oki");
        } catch (ClassNotFoundException | SQLException e) {
            JOptionPane.showMessageDialog(null, "Database connection failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        
        setTitle("Noe's Library - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 677, 618);
        contentPane = new JPanel();
        contentPane.setBackground(new Color(94, 48, 45));
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(243, 233, 220));
        panel.setBounds(0, 0, 286, 848);
        contentPane.add(panel);
        panel.setLayout(null);

        JLabel lblNewLabel_1 = new JLabel(" BorrowBuddy");
        lblNewLabel_1.setFont(new Font("Tahoma", Font.BOLD, 26));
        lblNewLabel_1.setBounds(47, 152, 188, 35);
        panel.add(lblNewLabel_1);
        
        JLabel lblNewLabel_1_1 = new JLabel("Welcome to BorrowBuddy!");
        lblNewLabel_1_1.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblNewLabel_1_1.setBounds(47, 196, 202, 35);
        panel.add(lblNewLabel_1_1);
        
        JLabel lblNewLabel_1_1_1 = new JLabel("Your Smart Library Companion");
        lblNewLabel_1_1_1.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblNewLabel_1_1_1.setBounds(34, 228, 226, 35);
        panel.add(lblNewLabel_1_1_1);
        
        JLabel lblNewLabel_1_1_1_1 = new JLabel("By:");
        lblNewLabel_1_1_1_1.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblNewLabel_1_1_1_1.setBounds(133, 272, 23, 35);
        panel.add(lblNewLabel_1_1_1_1);
        
        JLabel lblNewLabel_1_1_1_2 = new JLabel("1-ACSAD TEAM 5");
        lblNewLabel_1_1_1_2.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblNewLabel_1_1_1_2.setBounds(77, 306, 127, 35);
        panel.add(lblNewLabel_1_1_1_2);

        Username = new JTextField();
        Username.setBounds(330, 191, 218, 28);
        contentPane.add(Username);
        Username.setColumns(10);

        JLabel lblNewLabel = new JLabel("Username");
        lblNewLabel.setForeground(Color.WHITE);
        lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblNewLabel.setBounds(330, 169, 98, 12);
        contentPane.add(lblNewLabel);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setForeground(Color.WHITE);
        lblPassword.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblPassword.setBounds(330, 245, 98, 12);
        contentPane.add(lblPassword);

        passwordField = new JPasswordField();
        passwordField.setBounds(330, 267, 218, 28);
        contentPane.add(passwordField);
        
        JButton btnLogIn = new JButton("LOG IN");
        btnLogIn.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnLogIn.setForeground(new Color(94, 48, 45));
        btnLogIn.setBackground(new Color(243, 233, 220));
        btnLogIn.setBounds(330, 315, 100, 30);
        
        btnLogIn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                authenticateUser();
            }
        });
        
        contentPane.add(btnLogIn);
        
        JLabel lblForgotPassword = new JLabel("Forgot Password?");
        lblForgotPassword.setForeground(new Color(255, 200, 200));
        lblForgotPassword.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblForgotPassword.setBounds(451, 353, 120, 20);
        lblForgotPassword.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblForgotPassword.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                showForgotPasswordDialog();
            }
        });
        contentPane.add(lblForgotPassword);
        
        JLabel lblDoesntHaveAn = new JLabel("Doesn't have an account? Create one!");
        lblDoesntHaveAn.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblDoesntHaveAn.setForeground(new Color(255, 255, 255));
        lblDoesntHaveAn.setBounds(332, 394, 267, 28);
        contentPane.add(lblDoesntHaveAn);
        
        JButton btnCreateAcc = new JButton("CREATE");
        btnCreateAcc.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                CreateAcc CA = new CreateAcc(con);
                CA.setVisible(true);
                dispose();
            }
        });
        btnCreateAcc.setForeground(new Color(94, 48, 45));
        btnCreateAcc.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnCreateAcc.setBackground(new Color(243, 233, 220));
        btnCreateAcc.setBounds(330, 434, 98, 28);
        contentPane.add(btnCreateAcc);
        
        JLabel lblLogIn = new JLabel("LOG IN");
        lblLogIn.setForeground(Color.WHITE);
        lblLogIn.setFont(new Font("Tahoma", Font.BOLD, 25));
        lblLogIn.setBounds(435, 99, 98, 48);
        contentPane.add(lblLogIn);
    }
    
    private void authenticateUser() {
        String username = Username.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter both username and password!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            String query = "SELECT user_id, username, full_name FROM Users WHERE username = ? AND password = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                String fullName = rs.getString("full_name");
                JOptionPane.showMessageDialog(null, "Login Successful! Welcome " + fullName + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
                
                Homepage mainDashboard = new Homepage();
                mainDashboard.setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(null, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
            rs.close();
            pst.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void showForgotPasswordDialog() {
        String email = JOptionPane.showInputDialog(null, "Enter your email address:", "Forgot Password", JOptionPane.QUESTION_MESSAGE);
        
        if (email == null || email.trim().isEmpty()) return;
        
        try {
            String query = "SELECT user_id, username, full_name FROM Users WHERE email = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                int userId = rs.getInt("user_id");
                String username = rs.getString("username");
                String fullName = rs.getString("full_name");
                
                // Generate a simple reset token (in real system, use better method)
                String token = java.util.UUID.randomUUID().toString();
                
                // Delete old tokens
                String deleteOld = "DELETE FROM PasswordReset WHERE user_id = ?";
                PreparedStatement delStmt = con.prepareStatement(deleteOld);
                delStmt.setInt(1, userId);
                delStmt.executeUpdate();
                
                // Insert new token
                String insertToken = "INSERT INTO PasswordReset (user_id, token, expiry_date) VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 1 HOUR))";
                PreparedStatement tokenStmt = con.prepareStatement(insertToken);
                tokenStmt.setInt(1, userId);
                tokenStmt.setString(2, token);
                tokenStmt.executeUpdate();
                
                String newPassword = JOptionPane.showInputDialog(null, 
                    "Enter your new password (minimum 6 characters):", 
                    "Reset Password", JOptionPane.QUESTION_MESSAGE);
                
                if (newPassword != null && newPassword.length() >= 6) {
                    String updatePass = "UPDATE Users SET password = ? WHERE user_id = ?";
                    PreparedStatement updateStmt = con.prepareStatement(updatePass);
                    updateStmt.setString(1, newPassword);
                    updateStmt.setInt(2, userId);
                    updateStmt.executeUpdate();
                    
                    // Mark token as used
                    String updateToken = "UPDATE PasswordReset SET used = TRUE WHERE user_id = ?";
                    PreparedStatement updateTokenStmt = con.prepareStatement(updateToken);
                    updateTokenStmt.setInt(1, userId);
                    updateTokenStmt.executeUpdate();
                    
                    JOptionPane.showMessageDialog(null, "Password reset successfully!\nYou can now login with your new password.", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } else if (newPassword != null) {
                    JOptionPane.showMessageDialog(null, "Password must be at least 6 characters!", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } else {
                JOptionPane.showMessageDialog(null, "No account found with this email address!", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
            rs.close();
            pst.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}