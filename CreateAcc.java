package library;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import javax.swing.JTextField;
import javax.swing.JLabel;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JOptionPane;

public class CreateAcc extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField nameField;
	private JTextField usernameField;
	private JTextField passwordField;
	private JTextField emailField;
	private JTextField contactField;
	private Connection con;

	public CreateAcc(Connection connection) {
		this.con = connection;
		
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 739, 572);
		contentPane = new JPanel();
		contentPane.setBackground(new Color(94, 48, 35));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JPanel panel = new JPanel();
		panel.setBackground(new Color(243, 233, 220));
		panel.setBounds(0, 0, 267, 535);
		contentPane.add(panel);
		
		nameField = new JTextField();
		nameField.setBounds(461, 171, 202, 18);
		contentPane.add(nameField);
		nameField.setColumns(10);
		
		JLabel lblNewLabel = new JLabel("CREATE ADMIN ACCOUNT");
		lblNewLabel.setForeground(new Color(255, 255, 255));
		lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 20));
		lblNewLabel.setBounds(394, 90, 270, 34);
		contentPane.add(lblNewLabel);
		
		JLabel lblName = new JLabel("FULL NAME");
		lblName.setForeground(new Color(255, 255, 255));
		lblName.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblName.setBounds(317, 169, 88, 21);
		contentPane.add(lblName);
		
		JLabel lblEmail = new JLabel("EMAIL");
		lblEmail.setForeground(Color.WHITE);
		lblEmail.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblEmail.setBounds(317, 200, 147, 21);
		contentPane.add(lblEmail);
		
		JLabel lblContact = new JLabel("CONTACT NUMBER");
		lblContact.setForeground(Color.WHITE);
		lblContact.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblContact.setBounds(317, 231, 147, 21);
		contentPane.add(lblContact);
		
		JLabel lblUsername = new JLabel("USERNAME");
		lblUsername.setForeground(Color.WHITE);
		lblUsername.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblUsername.setBounds(317, 262, 147, 21);
		contentPane.add(lblUsername);
		
		JLabel lblPassword = new JLabel("PASSWORD");
		lblPassword.setForeground(Color.WHITE);
		lblPassword.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblPassword.setBounds(317, 293, 147, 21);
		contentPane.add(lblPassword);
		
		emailField = new JTextField();
		emailField.setColumns(10);
		emailField.setBounds(461, 202, 202, 18);
		contentPane.add(emailField);
		
		contactField = new JTextField();
		contactField.setColumns(10);
		contactField.setBounds(461, 233, 202, 18);
		contentPane.add(contactField);
		
		usernameField = new JTextField();
		usernameField.setColumns(10);
		usernameField.setBounds(461, 264, 202, 18);
		contentPane.add(usernameField);
		
		passwordField = new JTextField();
		passwordField.setColumns(10);
		passwordField.setBounds(461, 295, 202, 18);
		contentPane.add(passwordField);
		
		JButton btnCreate = new JButton("CREATE");
		btnCreate.setBounds(579, 350, 84, 20);
		btnCreate.addActionListener(e -> createAdminAccount());
		contentPane.add(btnCreate);
		
		JButton btnClear = new JButton("CLEAR");
		btnClear.setBounds(472, 350, 84, 20);
		btnClear.addActionListener(e -> clearFields());
		contentPane.add(btnClear);
		
		JLabel noteLabel = new JLabel("Note: All fields are required. Password must be at least 6 characters.");
		noteLabel.setForeground(new Color(255, 200, 200));
		noteLabel.setFont(new Font("Tahoma", Font.ITALIC, 11));
		noteLabel.setBounds(317, 390, 350, 21);
		contentPane.add(noteLabel);
	}
	
	private void createAdminAccount() {
		String name = nameField.getText().trim();
		String email = emailField.getText().trim();
		String contact = contactField.getText().trim();
		String username = usernameField.getText().trim();
		String password = passwordField.getText().trim();
		
		// Validation
		if (name.isEmpty() || email.isEmpty() || contact.isEmpty() || username.isEmpty() || password.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		if (password.length() < 6) {
			JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long!", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		if (!email.contains("@") || !email.contains(".")) {
			JOptionPane.showMessageDialog(this, "Please enter a valid email address!", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		try {
			// Check if username exists
			String checkQuery = "SELECT username FROM Users WHERE username = ?";
			PreparedStatement checkStmt = con.prepareStatement(checkQuery);
			checkStmt.setString(1, username);
			ResultSet rs = checkStmt.executeQuery();
			
			if (rs.next()) {
				JOptionPane.showMessageDialog(this, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
				rs.close();
				checkStmt.close();
				return;
			}
			rs.close();
			checkStmt.close();
			
			// Check if email exists
			String checkEmail = "SELECT email FROM Users WHERE email = ?";
			PreparedStatement emailStmt = con.prepareStatement(checkEmail);
			emailStmt.setString(1, email);
			rs = emailStmt.executeQuery();
			
			if (rs.next()) {
				JOptionPane.showMessageDialog(this, "Email already registered!", "Error", JOptionPane.ERROR_MESSAGE);
				rs.close();
				emailStmt.close();
				return;
			}
			rs.close();
			emailStmt.close();
			
			// Insert new admin user
			String insertUser = "INSERT INTO Users (username, password, full_name, email, contact_number) VALUES (?, ?, ?, ?, ?)";
			PreparedStatement userStmt = con.prepareStatement(insertUser);
			userStmt.setString(1, username);
			userStmt.setString(2, password);
			userStmt.setString(3, name);
			userStmt.setString(4, email);
			userStmt.setString(5, contact);
			userStmt.executeUpdate();
			
			JOptionPane.showMessageDialog(this, "Admin account created successfully!\nWelcome " + name + "!\nYou can now login.", 
				"Success", JOptionPane.INFORMATION_MESSAGE);
			
			dispose();
			LogIn login = new LogIn();
			login.setVisible(true);
			
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(this, "Error creating account: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	}
	
	private void clearFields() {
		nameField.setText("");
		emailField.setText("");
		contactField.setText("");
		usernameField.setText("");
		passwordField.setText("");
	}
}