import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.sql.*;
import java.util.prefs.Preferences;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox rememberMeCheckBox;
    private JLabel messageLabel;
    private JButton loginButton;
    private JButton resetButton;
    private JProgressBar progressBar;
    private Preferences prefs;
    
    public LoginFrame() {
        prefs = Preferences.userNodeForPackage(LoginFrame.class);
        initComponents();
        setupDatabase();
        loadSavedCredentials();
    }
    
    private void setupDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection("jdbc:sqlite:students.db");
            Statement stmt = conn.createStatement();
            
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT UNIQUE," +
                        "password TEXT)");
            
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE username='admin'");
            if (rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO users (username, password) VALUES ('admin', 'admin123')");
                System.out.println("Admin user created");
            }
            
            conn.close();
            System.out.println("Database ready for login");
        } catch (Exception e) {
            System.out.println("Database setup: " + e.getMessage());
        }
    }
    
    private void loadSavedCredentials() {
        String savedUsername = prefs.get("username", "");
        boolean rememberMe = prefs.getBoolean("rememberMe", false);
        
        if (rememberMe && !savedUsername.isEmpty()) {
            usernameField.setText(savedUsername);
            rememberMeCheckBox.setSelected(true);
            passwordField.requestFocus();
        }
    }
    
    private void saveCredentials(String username, boolean rememberMe) {
        if (rememberMe) {
            prefs.put("username", username);
            prefs.putBoolean("rememberMe", true);
        } else {
            prefs.remove("username");
            prefs.putBoolean("rememberMe", false);
        }
    }
    
    private void resetFields() {
        usernameField.setText("");
        passwordField.setText("");
        rememberMeCheckBox.setSelected(false);
        messageLabel.setText(" ");
        usernameField.requestFocus();
    }
    
    private void initComponents() {
        setTitle("Student Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        
        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(10, 10, 10), 
                                                     getWidth(), getHeight(), new Color(30, 30, 30));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        
        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        JLabel logoLabel = new JLabel("Student Management System");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logoLabel.setForeground(new Color(52, 152, 219));
        logoPanel.add(logoLabel);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(logoPanel, gbc);
        
        JLabel subtitleLabel = new JLabel("Login to access your dashboard");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(150, 150, 150));
        gbc.gridy = 1;
        mainPanel.add(subtitleLabel, gbc);
        
        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(new Color(40, 40, 45));
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 1),
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));
        
        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.insets = new Insets(8, 8, 8, 8);
        cardGbc.fill = GridBagConstraints.HORIZONTAL;
        
        cardGbc.gridx = 0;
        cardGbc.gridy = 0;
        JLabel userIcon = new JLabel("User:");
        userIcon.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userIcon.setForeground(new Color(52, 152, 219));
        cardPanel.add(userIcon, cardGbc);
        
        cardGbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setBackground(new Color(50, 50, 55));
        usernameField.setForeground(Color.WHITE);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 80), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        usernameField.setCaretColor(new Color(52, 152, 219));
        ((AbstractDocument) usernameField.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
                if (newText.length() <= 30) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        cardPanel.add(usernameField, cardGbc);
        
        cardGbc.gridx = 0;
        cardGbc.gridy = 1;
        JLabel passIcon = new JLabel("Password:");
        passIcon.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passIcon.setForeground(new Color(52, 152, 219));
        cardPanel.add(passIcon, cardGbc);
        
        cardGbc.gridx = 1;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBackground(new Color(50, 50, 55));
        passwordField.setForeground(Color.WHITE);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 80), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        passwordField.setCaretColor(new Color(52, 152, 219));
        ((AbstractDocument) passwordField.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
                if (newText.length() <= 16) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        cardPanel.add(passwordField, cardGbc);
        
        cardGbc.gridx = 0;
        cardGbc.gridy = 2;
        cardGbc.gridwidth = 2;
        rememberMeCheckBox = new JCheckBox("Remember Me");
        rememberMeCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        rememberMeCheckBox.setBackground(new Color(40, 40, 45));
        rememberMeCheckBox.setForeground(new Color(180, 180, 180));
        rememberMeCheckBox.setOpaque(false);
        cardPanel.add(rememberMeCheckBox, cardGbc);
        
        // Button Panel for Login and Reset
        cardGbc.gridy = 3;
        cardGbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        
        // Login Button
        loginButton = new JButton("LOGIN");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(new Color(52, 152, 219));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(120, 45));
        loginButton.addActionListener(e -> performLogin());
        
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(52, 152, 219));
            }
        });
        
        // Reset Button (Green)
        resetButton = new JButton("RESET");
        resetButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resetButton.setBackground(new Color(46, 204, 113));
        resetButton.setForeground(Color.WHITE);
        resetButton.setBorderPainted(false);
        resetButton.setFocusPainted(false);
        resetButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetButton.setPreferredSize(new Dimension(120, 45));
        resetButton.addActionListener(e -> resetFields());
        
        resetButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                resetButton.setBackground(new Color(39, 174, 96));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                resetButton.setBackground(new Color(46, 204, 113));
            }
        });
        
        buttonPanel.add(loginButton);
        buttonPanel.add(resetButton);
        cardPanel.add(buttonPanel, cardGbc);
        
        // Progress Bar
        cardGbc.gridy = 4;
        progressBar = new JProgressBar();
        progressBar.setVisible(false);
        progressBar.setPreferredSize(new Dimension(250, 5));
        progressBar.setForeground(new Color(52, 152, 219));
        progressBar.setBackground(new Color(60, 60, 70));
        cardPanel.add(progressBar, cardGbc);
        
        // Message Label
        cardGbc.gridy = 5;
        messageLabel = new JLabel(" ");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        messageLabel.setForeground(new Color(231, 76, 60));
        cardPanel.add(messageLabel, cardGbc);
        
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        mainPanel.add(cardPanel, gbc);
        
        JLabel footerLabel = new JLabel("2025 Student Management System");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(100, 100, 100));
        gbc.gridy = 3;
        gbc.insets = new Insets(20, 12, 12, 12);
        mainPanel.add(footerLabel, gbc);
        
        add(mainPanel);
        
        setMinimumSize(new Dimension(500, 600));
        setSize(550, 650);
        setLocationRelativeTo(null);
        
        getRootPane().setDefaultButton(loginButton);
        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> performLogin());
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password");
            return;
        }
        
        loginButton.setEnabled(false);
        resetButton.setEnabled(false);
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        messageLabel.setText("Checking credentials...");
        messageLabel.setForeground(new Color(52, 152, 219));
        
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                try {
                    Thread.sleep(800);
                    Connection conn = DriverManager.getConnection("jdbc:sqlite:students.db");
                    PreparedStatement pstmt = conn.prepareStatement(
                        "SELECT * FROM users WHERE username=? AND password=?");
                    pstmt.setString(1, username);
                    pstmt.setString(2, password);
                    ResultSet rs = pstmt.executeQuery();
                    boolean valid = rs.next();
                    conn.close();
                    return valid;
                } catch (Exception e) {
                    return false;
                }
            }
            
            @Override
            protected void done() {
                loginButton.setEnabled(true);
                resetButton.setEnabled(true);
                progressBar.setVisible(false);
                
                try {
                    if (get()) {
                        saveCredentials(username, rememberMeCheckBox.isSelected());
                        messageLabel.setText("Login successful! Loading dashboard...");
                        messageLabel.setForeground(new Color(46, 204, 113));
                        
                        Timer timer = new Timer(800, e -> {
                            new MainFrame().setVisible(true);
                            dispose();
                        });
                        timer.setRepeats(false);
                        timer.start();
                    } else {
                        messageLabel.setText("Invalid username or password");
                        messageLabel.setForeground(new Color(231, 76, 60));
                        usernameField.setText("");
                        passwordField.setText("");
                        usernameField.requestFocus();
                    }
                } catch (Exception e) {
                    messageLabel.setText("Error: " + e.getMessage());
                    messageLabel.setForeground(new Color(231, 76, 60));
                }
            }
        };
        worker.execute();
    }
}