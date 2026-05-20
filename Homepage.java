package library;

import java.awt.EventQueue;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JOptionPane;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.awt.event.ActionEvent;
import javax.swing.JTextField;
import javax.swing.JScrollPane;
import javax.swing.border.LineBorder;
import javax.swing.Box;
import java.awt.Component;
import javax.swing.border.CompoundBorder;
import javax.swing.JSeparator;
import javax.swing.BoxLayout;
import java.awt.BorderLayout;
import java.awt.Insets;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.io.File;
import java.net.URL;

public class Homepage extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField searchField;
	private Connection con;
	private JPanel displayPanel;
	private JScrollPane scrollPane;
	private boolean isShowingBooks = true;
	private JButton editButton;
	private JButton addBookButton;
	private JPanel sidePanel;	
	private JPanel mainPanel;
	private JPanel topPanel;
	
	// Folder where book cover images are stored
	private static final String COVER_IMAGES_PATH = "book_covers/";

	/**
	 * Launch the application.
	 */
    public static void main(String[] args) throws ClassNotFoundException, SQLException{
    	
    	Class.forName("com.mysql.cj.jdbc.Driver");
    	
    	EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Homepage frame = new Homepage();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public Homepage() {
		// Initialize database connection
		try {
			con = DriverManager.getConnection("jdbc:mysql://localhost:3306/LibraryManagement", "root", "hoshi060222");
			System.out.println("Database connected successfully");
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Database connection failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
		
		setTitle("Homepage");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		setMinimumSize(new java.awt.Dimension(900, 600));
		
		// Main content pane with padding
		contentPane = new JPanel();
		contentPane.setBackground(new Color(243, 233, 220));
		contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(10, 10));
		
		// Side Panel (Left Menu)
		sidePanel = new JPanel();
		sidePanel.setBackground(new Color(94, 48, 35));
		sidePanel.setPreferredSize(new java.awt.Dimension(220, 0));
		sidePanel.setMinimumSize(new java.awt.Dimension(200, 0));
		sidePanel.setMaximumSize(new java.awt.Dimension(250, Integer.MAX_VALUE));
		sidePanel.setBorder(new EmptyBorder(20, 10, 20, 10));
		contentPane.add(sidePanel, BorderLayout.WEST);
		sidePanel.setLayout(new BorderLayout());
		
		JPanel sideContentPanel = new JPanel();
		sideContentPanel.setBackground(new Color(94, 48, 35));
		sideContentPanel.setLayout(new BoxLayout(sideContentPanel, BoxLayout.Y_AXIS));
		sidePanel.add(sideContentPanel, BorderLayout.NORTH);
		
		sideContentPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 100)));
		
		JLabel lblNewLabel = new JLabel("ADMIN");
		lblNewLabel.setForeground(new Color(255, 255, 255));
		lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblNewLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		sideContentPanel.add(lblNewLabel);
		
		sideContentPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 30)));
		
		JSeparator separator = new JSeparator();
		separator.setForeground(new Color(190, 129, 88));
		separator.setMaximumSize(new java.awt.Dimension(180, 2));
		separator.setAlignmentX(Component.CENTER_ALIGNMENT);
		sideContentPanel.add(separator);
		
		sideContentPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 30)));
		
		// Menu items
		String[] menuItems = {"Home", "Manage borrowers", "Issue book", "Return book"};
		for (String item : menuItems) {
			JLabel menuLabel = new JLabel(item);
			menuLabel.setForeground(Color.WHITE);
			menuLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
			menuLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			menuLabel.setBorder(new EmptyBorder(8, 0, 8, 0));
			
			if (item.equals("Home")) {
				menuLabel.addMouseListener(new MouseAdapter() {
					public void mouseClicked(MouseEvent e) {
						showAllBooks();
					}
					public void mouseEntered(MouseEvent e) {
						menuLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
						menuLabel.setForeground(new Color(255, 200, 200));
					}
					public void mouseExited(MouseEvent e) {
						menuLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
						menuLabel.setForeground(Color.WHITE);
					}
				});
			} else if (item.equals("Manage books")) {
				menuLabel.addMouseListener(new MouseAdapter() {
					public void mouseClicked(MouseEvent e) {
						showAllBooks();
						searchField.setToolTipText("Search by title, author, or genre");
					}
					public void mouseEntered(MouseEvent e) {
						menuLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
						menuLabel.setForeground(new Color(255, 200, 200));
					}
					public void mouseExited(MouseEvent e) {
						menuLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
						menuLabel.setForeground(Color.WHITE);
					}
				});
			} else if (item.equals("Manage borrowers")) {
				menuLabel.addMouseListener(new MouseAdapter() {
					public void mouseClicked(MouseEvent e) {
						showAllBorrowers();
						searchField.setToolTipText("Search by name, ID, or email");
					}
					public void mouseEntered(MouseEvent e) {
						menuLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
						menuLabel.setForeground(new Color(255, 200, 200));
					}
					public void mouseExited(MouseEvent e) {
						menuLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
						menuLabel.setForeground(Color.WHITE);
					}
				});
			} else if (item.equals("Issue book")) {
				menuLabel.addMouseListener(new MouseAdapter() {
					public void mouseClicked(MouseEvent e) {
						showIssueBookDialog();
					}
					public void mouseEntered(MouseEvent e) {
						menuLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
						menuLabel.setForeground(new Color(255, 200, 200));
					}
					public void mouseExited(MouseEvent e) {
						menuLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
						menuLabel.setForeground(Color.WHITE);
					}
				});
			} else if (item.equals("Return book")) {
				menuLabel.addMouseListener(new MouseAdapter() {
					public void mouseClicked(MouseEvent e) {
						showReturnBookDialog();
					}
					public void mouseEntered(MouseEvent e) {
						menuLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
						menuLabel.setForeground(new Color(255, 200, 200));
					}
					public void mouseExited(MouseEvent e) {
						menuLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
						menuLabel.setForeground(Color.WHITE);
					}
				});
			}
			
			sideContentPanel.add(menuLabel);
			sideContentPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 5)));
		}
		
		sideContentPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 30)));
		
		JSeparator separator_1 = new JSeparator();
		separator_1.setForeground(new Color(190, 129, 88));
		separator_1.setMaximumSize(new java.awt.Dimension(180, 2));
		separator_1.setAlignmentX(Component.CENTER_ALIGNMENT);
		sideContentPanel.add(separator_1);
		
		sideContentPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 20)));
		
		JLabel SwitchAcc = new JLabel("Switch account");
		SwitchAcc.setForeground(Color.WHITE);
		SwitchAcc.setFont(new Font("Tahoma", Font.BOLD, 14));
		SwitchAcc.setAlignmentX(Component.CENTER_ALIGNMENT);
		SwitchAcc.setBorder(new EmptyBorder(8, 0, 8, 0));
		sideContentPanel.add(SwitchAcc);
		
		SwitchAcc.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				int confirm = JOptionPane.showConfirmDialog(null, "Switch to different account?", "Confirm Switch", JOptionPane.YES_NO_OPTION);
				if (confirm == JOptionPane.YES_OPTION) {
					dispose();
					LogIn login = new LogIn();
					login.setVisible(true);
				}
			}
			public void mouseEntered(MouseEvent e) {
				SwitchAcc.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
				SwitchAcc.setForeground(new Color(255, 200, 200));
			}
			public void mouseExited(MouseEvent e) {
				SwitchAcc.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
				SwitchAcc.setForeground(Color.WHITE);
			}
		});
		
		sideContentPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 5)));
		
		JLabel LogOut = new JLabel("Log out");
		LogOut.setForeground(Color.WHITE);
		LogOut.setFont(new Font("Tahoma", Font.BOLD, 14));
		LogOut.setAlignmentX(Component.CENTER_ALIGNMENT);
		LogOut.setBorder(new EmptyBorder(8, 0, 8, 0));
		sideContentPanel.add(LogOut);
		
		LogOut.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
				if (confirm == JOptionPane.YES_OPTION) {
					JOptionPane.showMessageDialog(null, "You have been logged out successfully!");
					dispose();
					LogIn login = new LogIn();
					login.setVisible(true);
				}
			}
			public void mouseEntered(MouseEvent e) {
				LogOut.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
				LogOut.setForeground(new Color(255, 200, 200));
			}
			public void mouseExited(MouseEvent e) {
				LogOut.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
				LogOut.setForeground(Color.WHITE);
			}
		});
		
		// Main Content Panel
		mainPanel = new JPanel();
		mainPanel.setBackground(new Color(243, 233, 220));
		mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
		mainPanel.setLayout(new BorderLayout(10, 10));
		contentPane.add(mainPanel, BorderLayout.CENTER);
		
		// Top Panel (Search and Buttons)
		topPanel = new JPanel();
		topPanel.setBackground(new Color(243, 233, 220));
		topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
		topPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		mainPanel.add(topPanel, BorderLayout.NORTH);
		
		// Search row
		JPanel searchRow = new JPanel();
		searchRow.setBackground(new Color(243, 233, 220));
		searchRow.setLayout(new BoxLayout(searchRow, BoxLayout.X_AXIS));
		searchRow.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 45));
		searchRow.add(Box.createRigidArea(new java.awt.Dimension(5, 0)));
		
		JLabel searchIcon = new JLabel("🔍");
		searchIcon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		searchRow.add(searchIcon);
		searchRow.add(Box.createRigidArea(new java.awt.Dimension(10, 0)));
		
		searchField = new JTextField();
		searchField.setToolTipText("Search by title, author, or genre");
		searchField.setFont(new Font("Tahoma", Font.PLAIN, 14));
		searchRow.add(searchField);
		
		searchRow.add(Box.createRigidArea(new java.awt.Dimension(10, 0)));
		
		JButton searchButton = new JButton("Search");
		searchButton.setForeground(Color.WHITE);
		searchButton.setFont(new Font("Tahoma", Font.BOLD, 12));
		searchButton.setBackground(new Color(94, 48, 35));
		searchButton.setMaximumSize(new java.awt.Dimension(100, 32));
		searchButton.setPreferredSize(new java.awt.Dimension(100, 32));
		searchButton.setFocusPainted(false);
		searchRow.add(searchButton);
		
		searchRow.add(Box.createRigidArea(new java.awt.Dimension(5, 0)));
		
		searchButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (isShowingBooks) {
					searchBooks(searchField.getText());
				} else {
					searchBorrowers(searchField.getText());
				}
			}
		});
		
		topPanel.add(searchRow);
		topPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 15)));
		
		// Buttons row
		JPanel buttonRow = new JPanel();
		buttonRow.setBackground(new Color(243, 233, 220));
		buttonRow.setLayout(new BoxLayout(buttonRow, BoxLayout.X_AXIS));
		buttonRow.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 45));
		buttonRow.add(Box.createRigidArea(new java.awt.Dimension(5, 0)));
		
		addBookButton = new JButton("+ Add Book");
		addBookButton.setForeground(Color.WHITE);
		addBookButton.setFont(new Font("Tahoma", Font.BOLD, 13));
		addBookButton.setBackground(new Color(190, 129, 88));
		addBookButton.setMaximumSize(new java.awt.Dimension(130, 35));
		addBookButton.setPreferredSize(new java.awt.Dimension(130, 35));
		addBookButton.setFocusPainted(false);
		addBookButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				AddBookDialog dialog = new AddBookDialog(con);
				dialog.setLocationRelativeTo(null);
				dialog.setVisible(true);
				if (isShowingBooks) {
					showAllBooks();
				}
			}
		});
		buttonRow.add(addBookButton);
		
		buttonRow.add(Box.createRigidArea(new java.awt.Dimension(10, 0)));
		
		editButton = new JButton("✏ Edit Book");
		editButton.setForeground(Color.WHITE);
		editButton.setFont(new Font("Tahoma", Font.BOLD, 13));
		editButton.setBackground(new Color(190, 129, 88));
		editButton.setMaximumSize(new java.awt.Dimension(130, 35));
		editButton.setPreferredSize(new java.awt.Dimension(130, 35));
		editButton.setFocusPainted(false);
		editButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (isShowingBooks) {
					editBook();
				} else {
					editBorrower();
				}
			}
		});
		buttonRow.add(editButton);
		
		buttonRow.add(Box.createHorizontalGlue());
		buttonRow.add(Box.createRigidArea(new java.awt.Dimension(5, 0)));
		
		topPanel.add(buttonRow);
		topPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 15)));
		
		// Scroll pane for display
		scrollPane = new JScrollPane();
		scrollPane.setBorder(new CompoundBorder(
			new EmptyBorder(5, 5, 5, 5),
			new LineBorder(new Color(94, 48, 35), 1)
		));
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		mainPanel.add(scrollPane, BorderLayout.CENTER);
		
		// Display panel that will hold cards
		displayPanel = new JPanel();
		displayPanel.setBackground(new Color(225, 214, 201));
		displayPanel.setLayout(new BoxLayout(displayPanel, BoxLayout.Y_AXIS));
		displayPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
		scrollPane.setViewportView(displayPanel);
		
		// Load all books initially
		showAllBooks();
	}
	
	// Helper method to load book cover image
	private ImageIcon loadBookCover(String imagePath) {
		if (imagePath == null || imagePath.isEmpty()) {
			return getDefaultCoverImage();
		}
		
		try {
			// Try to load from file path
			File imgFile = new File(COVER_IMAGES_PATH + imagePath);
			if (imgFile.exists()) {
				ImageIcon originalIcon = new ImageIcon(imgFile.getAbsolutePath());
				Image scaledImage = originalIcon.getImage().getScaledInstance(80, 100, Image.SCALE_SMOOTH);
				return new ImageIcon(scaledImage);
			}
			
			// Try to load from URL
			if (imagePath.startsWith("http")) {
				URL url = new URL(imagePath);
				ImageIcon originalIcon = new ImageIcon(url);
				Image scaledImage = originalIcon.getImage().getScaledInstance(80, 100, Image.SCALE_SMOOTH);
				return new ImageIcon(scaledImage);
			}
			
			return getDefaultCoverImage();
		} catch (Exception e) {
			System.err.println("Error loading image: " + imagePath);
			return getDefaultCoverImage();
		}
	}
	
	private ImageIcon getDefaultCoverImage() {
		// Create a default cover image (placeholder)
		try {
			// You can replace this with a default image file
			File defaultImg = new File(COVER_IMAGES_PATH + "default_cover.jpg");
			if (defaultImg.exists()) {
				ImageIcon originalIcon = new ImageIcon(defaultImg.getAbsolutePath());
				Image scaledImage = originalIcon.getImage().getScaledInstance(80, 100, Image.SCALE_SMOOTH);
				return new ImageIcon(scaledImage);
			}
		} catch (Exception e) {
			// If no default image, create a colored placeholder
		}
		
		// Return a simple placeholder (you can customize this)
		JLabel placeholder = new JLabel("📖");
		placeholder.setFont(new Font("Segoe UI", Font.BOLD, 40));
		placeholder.setForeground(new Color(94, 48, 35));
		placeholder.setHorizontalAlignment(JLabel.CENTER);
		placeholder.setOpaque(true);
		placeholder.setBackground(new Color(200, 180, 160));
		placeholder.setPreferredSize(new java.awt.Dimension(80, 100));
		
		// Convert JLabel to ImageIcon (simplified approach)
		// For now, return null and handle in createBookCard
		return null;
	}
	
	private void showAllBooks() {
		isShowingBooks = true;
		
		// Update button text
		editButton.setText("✏ Edit Book");
		addBookButton.setVisible(true);
		searchField.setToolTipText("Search by title, author, or genre");
		
		try {
			String query = "SELECT book_id, title, author, genre, publisher, isbn, publish_date, total_copies, available_copies, cover_image_path FROM Books ORDER BY book_id";
			PreparedStatement pst = con.prepareStatement(query);
			ResultSet rs = pst.executeQuery();
			
			displayPanel.removeAll();
			
			// Add header
			JLabel headerLabel = new JLabel("LIBRARY BOOK COLLECTION");
			headerLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
			headerLabel.setForeground(new Color(94, 48, 35));
			headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			headerLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
			displayPanel.add(headerLabel);
			displayPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 10)));
			
			int count = 0;
			while (rs.next()) {
				count++;
				int id = rs.getInt("book_id");
				String title = rs.getString("title");
				String author = rs.getString("author");
				String genre = rs.getString("genre");
				String publisher = rs.getString("publisher");
				int totalCopies = rs.getInt("total_copies");
				int availableCopies = rs.getInt("available_copies");
				String status = availableCopies > 0 ? "Available" : "Borrowed";
				String copiesInfo = availableCopies + "/" + totalCopies;
				String coverImagePath = rs.getString("cover_image_path");
				
				JPanel bookCard = createBookCard(id, title, author, genre, publisher, status, copiesInfo, coverImagePath);
				displayPanel.add(bookCard);
				displayPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 12)));
			}
			
			if (count == 0) {
				JLabel noBooksLabel = new JLabel("No books found in the library.");
				noBooksLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
				noBooksLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
				displayPanel.add(noBooksLabel);
			} else {
				displayPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 10)));
				JLabel countLabel = new JLabel("📊 Total Books: " + count);
				countLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
				countLabel.setForeground(new Color(94, 48, 35));
				countLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
				countLabel.setBorder(new EmptyBorder(10, 0, 5, 0));
				displayPanel.add(countLabel);
			}
			
			displayPanel.revalidate();
			displayPanel.repaint();
			rs.close();
			pst.close();
			
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Error loading books: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	}
	
	private JPanel createBookCard(int id, String title, String author, String genre, String publisher, String status, String copiesInfo, String coverImagePath) {
		JPanel card = new JPanel();
		card.setLayout(new BorderLayout(15, 5));
		card.setBackground(new Color(243, 233, 220));
		card.setBorder(new CompoundBorder(
			new LineBorder(new Color(94, 48, 35), 1),
			new EmptyBorder(12, 20, 12, 20)
		));
		
		// Left panel for book cover image
		JPanel imagePanel = new JPanel();
		imagePanel.setLayout(new BorderLayout());
		imagePanel.setBackground(new Color(243, 233, 220));
		imagePanel.setPreferredSize(new java.awt.Dimension(90, 110));
		
		// Load and display cover image
		JLabel coverLabel = new JLabel();
		coverLabel.setHorizontalAlignment(JLabel.CENTER);
		coverLabel.setVerticalAlignment(JLabel.CENTER);
		
		ImageIcon coverIcon = loadBookCover(coverImagePath);
		if (coverIcon != null) {
			coverLabel.setIcon(coverIcon);
		} else {
			// Create a styled placeholder
			coverLabel.setText("📖");
			coverLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
			coverLabel.setForeground(new Color(94, 48, 35));
			coverLabel.setOpaque(true);
			coverLabel.setBackground(new Color(200, 180, 160));
			coverLabel.setPreferredSize(new java.awt.Dimension(80, 100));
		}
		
		imagePanel.add(coverLabel, BorderLayout.CENTER);
		
		// Middle panel for book info
		JPanel infoPanel = new JPanel();
		infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
		infoPanel.setBackground(new Color(243, 233, 220));
		
		JLabel titleLabel = new JLabel("# " + title.toUpperCase());
		titleLabel.setFont(new Font("Tahoma", Font.BOLD, 15));
		titleLabel.setForeground(new Color(94, 48, 35));
		infoPanel.add(titleLabel);
		
		infoPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 8)));
		
		JLabel idLabel = new JLabel("📖 Book ID: " + String.format("%03d", id));
		idLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
		idLabel.setForeground(new Color(100, 100, 100));
		infoPanel.add(idLabel);
		
		JLabel authorLabel = new JLabel("✍ Author: " + author);
		authorLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
		authorLabel.setForeground(new Color(80, 80, 80));
		infoPanel.add(authorLabel);
		
		JLabel genreLabel = new JLabel("🎭 Genre: " + (genre != null ? genre : "N/A"));
		genreLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
		genreLabel.setForeground(new Color(80, 80, 80));
		infoPanel.add(genreLabel);
		
		JLabel copiesLabel = new JLabel("📚 Copies: " + copiesInfo);
		copiesLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
		copiesLabel.setForeground(new Color(80, 80, 80));
		infoPanel.add(copiesLabel);
		
		// Right panel for status and buttons
		JPanel actionPanel = new JPanel();
		actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
		actionPanel.setBackground(new Color(243, 233, 220));
		actionPanel.setAlignmentX(Component.RIGHT_ALIGNMENT);
		
		JLabel statusLabel = new JLabel("● " + status);
		statusLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
		if (status.equals("Available")) {
			statusLabel.setForeground(new Color(0, 150, 0));
		} else {
			statusLabel.setForeground(new Color(200, 0, 0));
		}
		statusLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
		actionPanel.add(statusLabel);
		
		actionPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 10)));
		
		JButton viewBtn = new JButton("View Details");
		viewBtn.setFont(new Font("Tahoma", Font.BOLD, 11));
		viewBtn.setBackground(new Color(190, 129, 88));
		viewBtn.setForeground(Color.WHITE);
		viewBtn.setMaximumSize(new java.awt.Dimension(110, 28));
		viewBtn.setPreferredSize(new java.awt.Dimension(110, 28));
		viewBtn.setFocusPainted(false);
		viewBtn.addActionListener(e -> showBookDetails(id, title, author, genre, publisher, status, copiesInfo));
		actionPanel.add(viewBtn);
		
		card.add(imagePanel, BorderLayout.WEST);
		card.add(infoPanel, BorderLayout.CENTER);
		card.add(actionPanel, BorderLayout.EAST);
		
		// Make card clickable
		card.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				showBookDetails(id, title, author, genre, publisher, status, copiesInfo);
			}
			public void mouseEntered(MouseEvent e) {
				card.setBackground(new Color(235, 225, 212));
				card.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
			}
			public void mouseExited(MouseEvent e) {
				card.setBackground(new Color(243, 233, 220));
				card.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
			}
		});
		
		return card;
	}
	
				private void showBookDetails(int id, String title, String author, String genre, 
			            String publisher, String status, String copiesInfo) {
			// Parse copiesInfo which is in format "available/total"
			String[] copies = copiesInfo.split("/");
			int availableCopies = Integer.parseInt(copies[0]);
			int totalCopies = Integer.parseInt(copies[1]);
			
			// Get additional book details from database
			String isbn = "";
			String publishDate = "";
			String coverImagePath = "";
			
			try {
			String query = "SELECT isbn, publish_date, cover_image_path FROM Books WHERE book_id = ?";
			PreparedStatement pst = con.prepareStatement(query);
			pst.setInt(1, id);
			ResultSet rs = pst.executeQuery();
			if (rs.next()) {
			isbn = rs.getString("isbn");
			publishDate = rs.getString("publish_date");
			coverImagePath = rs.getString("cover_image_path");
			}
			rs.close();
			pst.close();
			} catch (SQLException e) {
			e.printStackTrace();
			}
			
			BookDetailsDialog dialog = new BookDetailsDialog(this, id, title, author, genre, 
			                                    publisher, isbn, publishDate, 
			                                    totalCopies, availableCopies, status, coverImagePath);
			dialog.setVisible(true);
			}
	
	private void showAllBorrowers() {
		isShowingBooks = false;
		
		editButton.setText("✏ Edit Borrower");
		addBookButton.setVisible(false);
		searchField.setToolTipText("Search by name, ID, or email");
		
		try {
			String query = "SELECT * FROM Borrowers ORDER BY created_date DESC";
			PreparedStatement pst = con.prepareStatement(query);
			ResultSet rs = pst.executeQuery();
			
			displayPanel.removeAll();
			
			JLabel headerLabel = new JLabel("👥 REGISTERED BORROWERS");
			headerLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
			headerLabel.setForeground(new Color(94, 48, 35));
			headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			headerLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
			displayPanel.add(headerLabel);
			displayPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 10)));
			
			int count = 0;
			while (rs.next()) {
				count++;
				String borrowerId = rs.getString("borrower_id");
				String name = rs.getString("name");
				String email = rs.getString("email");
				String contact = rs.getString("contact_number");
				String role = rs.getString("role");
				
				JPanel borrowerCard = createBorrowerCard(borrowerId, name, email, contact, role);
				displayPanel.add(borrowerCard);
				displayPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 12)));
			}
			
			if (count == 0) {
				JLabel noBorrowersLabel = new JLabel("No borrowers found in the system.");
				noBorrowersLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
				noBorrowersLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
				displayPanel.add(noBorrowersLabel);
			} else {
				displayPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 10)));
				JLabel countLabel = new JLabel("📊 Total Borrowers: " + count);
				countLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
				countLabel.setForeground(new Color(94, 48, 35));
				countLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
				countLabel.setBorder(new EmptyBorder(10, 0, 5, 0));
				displayPanel.add(countLabel);
			}
			
			displayPanel.revalidate();
			displayPanel.repaint();
			rs.close();
			pst.close();
			
		} catch (SQLException e) {
			displayPanel.removeAll();
			JLabel errorLabel = new JLabel("Error loading borrowers: " + e.getMessage());
			errorLabel.setForeground(Color.RED);
			displayPanel.add(errorLabel);
			displayPanel.revalidate();
			e.printStackTrace();
		}
	}
	
	private JPanel createBorrowerCard(String borrowerId, String name, String email, String contact, String role) {
		JPanel card = new JPanel();
		card.setLayout(new BorderLayout(15, 5));
		card.setBackground(new Color(243, 233, 220));
		card.setBorder(new CompoundBorder(
			new LineBorder(new Color(94, 48, 35), 1),
			new EmptyBorder(12, 20, 12, 20)
		));
		
		JPanel infoPanel = new JPanel();
		infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
		infoPanel.setBackground(new Color(243, 233, 220));
		
		JLabel nameLabel = new JLabel("👤 " + name);
		nameLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
		nameLabel.setForeground(new Color(94, 48, 35));
		infoPanel.add(nameLabel);
		
		infoPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 8)));
		
		JLabel idLabel = new JLabel("🆔 ID: " + borrowerId);
		idLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
		infoPanel.add(idLabel);
		
		JLabel emailLabel = new JLabel("📧 Email: " + email);
		emailLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
		infoPanel.add(emailLabel);
		
		JLabel contactLabel = new JLabel("📞 Contact: " + (contact != null ? contact : "N/A"));
		contactLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
		infoPanel.add(contactLabel);
		
		JPanel actionPanel = new JPanel();
		actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
		actionPanel.setBackground(new Color(243, 233, 220));
		actionPanel.setAlignmentX(Component.RIGHT_ALIGNMENT);
		
		JLabel roleLabel = new JLabel(role.toUpperCase());
		roleLabel.setFont(new Font("Tahoma", Font.BOLD, 11));
		roleLabel.setOpaque(true);
		roleLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
		if (role.equalsIgnoreCase("teacher")) {
			roleLabel.setBackground(new Color(0, 100, 200));
			roleLabel.setForeground(Color.WHITE);
		} else {
			roleLabel.setBackground(new Color(0, 150, 0));
			roleLabel.setForeground(Color.WHITE);
		}
		roleLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
		actionPanel.add(roleLabel);
		
		card.add(infoPanel, BorderLayout.CENTER);
		card.add(actionPanel, BorderLayout.EAST);
		
		return card;
	}
	
	private void searchBooks(String keyword) {
		if (keyword == null || keyword.trim().isEmpty()) {
			showAllBooks();
			return;
		}
		
		try {
			String query = "SELECT book_id, title, author, genre, publisher, isbn, publish_date, total_copies, available_copies, cover_image_path FROM Books " +
						  "WHERE title LIKE ? OR author LIKE ? OR genre LIKE ? ORDER BY book_id";
			PreparedStatement pst = con.prepareStatement(query);
			String searchPattern = "%" + keyword + "%";
			pst.setString(1, searchPattern);
			pst.setString(2, searchPattern);
			pst.setString(3, searchPattern);
			ResultSet rs = pst.executeQuery();
			
			displayPanel.removeAll();
			
			JLabel headerLabel = new JLabel("🔍 SEARCH RESULTS FOR: " + keyword);
			headerLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
			headerLabel.setForeground(new Color(94, 48, 35));
			headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			headerLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
			displayPanel.add(headerLabel);
			displayPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 10)));
			
			boolean found = false;
			while (rs.next()) {
				found = true;
				int id = rs.getInt("book_id");
				String title = rs.getString("title");
				String author = rs.getString("author");
				String genre = rs.getString("genre");
				String publisher = rs.getString("publisher");
				int totalCopies = rs.getInt("total_copies");
				int availableCopies = rs.getInt("available_copies");
				String status = availableCopies > 0 ? "Available" : "Borrowed";
				String copiesInfo = availableCopies + "/" + totalCopies;
				String coverImagePath = rs.getString("cover_image_path");
				
				JPanel bookCard = createBookCard(id, title, author, genre, publisher, status, copiesInfo, coverImagePath);
				displayPanel.add(bookCard);
				displayPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 12)));
			}
			
			if (!found) {
				JLabel noResultsLabel = new JLabel("❌ No books found matching \"" + keyword + "\"");
				noResultsLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
				noResultsLabel.setForeground(Color.RED);
				noResultsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
				displayPanel.add(noResultsLabel);
			}
			
			displayPanel.revalidate();
			displayPanel.repaint();
			rs.close();
			pst.close();
			
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Error searching books: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	}
	
	private void searchBorrowers(String keyword) {
		if (keyword == null || keyword.trim().isEmpty()) {
			showAllBorrowers();
			return;
		}
		
		try {
			String query = "SELECT * FROM Borrowers WHERE name LIKE ? OR borrower_id LIKE ? OR email LIKE ? ORDER BY created_date DESC";
			PreparedStatement pst = con.prepareStatement(query);
			String searchPattern = "%" + keyword + "%";
			pst.setString(1, searchPattern);
			pst.setString(2, searchPattern);
			pst.setString(3, searchPattern);
			ResultSet rs = pst.executeQuery();
			
			displayPanel.removeAll();
			
			JLabel headerLabel = new JLabel("🔍 SEARCH RESULTS FOR: " + keyword);
			headerLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
			headerLabel.setForeground(new Color(94, 48, 35));
			headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			headerLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
			displayPanel.add(headerLabel);
			displayPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 10)));
			
			boolean found = false;
			while (rs.next()) {
				found = true;
				String borrowerId = rs.getString("borrower_id");
				String name = rs.getString("name");
				String email = rs.getString("email");
				String contact = rs.getString("contact_number");
				String role = rs.getString("role");
				
				JPanel borrowerCard = createBorrowerCard(borrowerId, name, email, contact, role);
				displayPanel.add(borrowerCard);
				displayPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 12)));
			}
			
			if (!found) {
				JLabel noResultsLabel = new JLabel("❌ No borrowers found matching \"" + keyword + "\"");
				noResultsLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
				noResultsLabel.setForeground(Color.RED);
				noResultsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
				displayPanel.add(noResultsLabel);
			}
			
			displayPanel.revalidate();
			displayPanel.repaint();
			rs.close();
			pst.close();
			
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Error searching borrowers: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	}
	
	// Updated editBook method - opens EditBookDialog directly without JOptionPane
	private void editBook() {
		// Open the EditBookDialog directly
		EditBookDialog dialog = new EditBookDialog(this, con, 0);
		dialog.setVisible(true);
		
		// Refresh the display after dialog closes
		if (isShowingBooks) {
			showAllBooks();
		}
	}
	
	// Public method to refresh the book display (called from EditBookDialog)
	public void refreshBookDisplay() {
		if (isShowingBooks) {
			showAllBooks();
		}
	}
	
	private void editBorrower() {
		String id = JOptionPane.showInputDialog("Enter Borrower ID to edit:");
		if (id == null || id.trim().isEmpty()) return;
		
		editSpecificBorrower(id);
	}
	
	private void editSpecificBorrower(String borrowerId) {
		try {
			String checkActive = "SELECT COUNT(*) FROM Borrowing WHERE borrower_id = ? AND return_date IS NULL";
			PreparedStatement checkStmt = con.prepareStatement(checkActive);
			checkStmt.setString(1, borrowerId);
			ResultSet checkRs = checkStmt.executeQuery();
			checkRs.next();
			int activeBorrows = checkRs.getInt(1);
			checkRs.close();
			checkStmt.close();
			
			if (activeBorrows > 0) {
				JOptionPane.showMessageDialog(null, "Cannot edit borrower with active book borrowings!\nPlease return all books first.", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}
			
			String query = "SELECT * FROM Borrowers WHERE borrower_id = ?";
			PreparedStatement pst = con.prepareStatement(query);
			pst.setString(1, borrowerId);
			ResultSet rs = pst.executeQuery();
			
			if (rs.next()) {
				String newName = JOptionPane.showInputDialog("New Name:", rs.getString("name"));
				if (newName == null || newName.trim().isEmpty()) return;
				String newEmail = JOptionPane.showInputDialog("New Email:", rs.getString("email"));
				if (newEmail == null || newEmail.trim().isEmpty()) return;
				String newContact = JOptionPane.showInputDialog("New Contact Number:", rs.getString("contact_number"));
				String[] roles = {"student", "teacher"};
				String newRole = (String) JOptionPane.showInputDialog(null, "New Role:", "Role", 
					JOptionPane.QUESTION_MESSAGE, null, roles, rs.getString("role"));
				if (newRole == null) return;
				
				String updateQuery = "UPDATE Borrowers SET name = ?, email = ?, contact_number = ?, role = ? WHERE borrower_id = ?";
				PreparedStatement updatePst = con.prepareStatement(updateQuery);
				updatePst.setString(1, newName);
				updatePst.setString(2, newEmail);
				updatePst.setString(3, newContact);
				updatePst.setString(4, newRole);
				updatePst.setString(5, borrowerId);
				updatePst.executeUpdate();
				
				JOptionPane.showMessageDialog(null, "Borrower updated successfully!");
				showAllBorrowers();
				updatePst.close();
			} else {
				JOptionPane.showMessageDialog(null, "Borrower not found!");
			}
			rs.close();
			pst.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
			e.printStackTrace();
		}
	}
	
	private void showIssueBookDialog() {
	    IssueBookDialog dialog = new IssueBookDialog(this, con);
	    dialog.setVisible(true);
	    
	    if (isShowingBooks) {
	        showAllBooks();
	    }
	}
	
	private void showReturnBookDialog() {
		ReturnBookDialog dialog = new ReturnBookDialog(this);
		dialog.setVisible(true);
		// Refresh the display if showing books
		if (isShowingBooks) {
			showAllBooks();
		} else {
			showAllBorrowers();
		}
	}
}