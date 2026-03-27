import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.sql.*;

public class MainFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtName, txtEmail, txtMarks;
    private JComboBox<String> cmbCourse;
    private JLabel statusLabel;
    private Connection connection;
    private JLabel totalValueLabel, avgValueLabel, passValueLabel, coursesValueLabel;
    private JProgressBar progressBar;
    private JTabbedPane tabbedPane;
    
    public MainFrame() {
        System.out.println("MainFrame constructor started");
        connectToDatabase();
        initComponents();
        loadStudentData();
        refreshDashboardStats();
        System.out.println("MainFrame constructor finished");
    }
    
    private void connectToDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:students.db");
            
            String createTable = "CREATE TABLE IF NOT EXISTS students (" +
                               "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                               "name VARCHAR(25) NOT NULL," +
                               "email VARCHAR(30) NOT NULL UNIQUE," +
                               "course VARCHAR(10) NOT NULL," +
                               "marks FLOAT(4) NOT NULL)";
            connection.createStatement().execute(createTable);
            System.out.println("Database connected");
            
            // Insert sample data if table is empty
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students");
            if (rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO students (name, email, course, marks) VALUES " +
                    "('John Doe', 'john@email.com', 'CSE', 85.5), " +
                    "('Jane Smith', 'jane@email.com', 'IT', 92.0), " +
                    "('Bob Johnson', 'bob@email.com', 'ECE', 78.5), " +
                    "('Alice Brown', 'alice@email.com', 'MECH', 88.0), " +
                    "('Charlie Wilson', 'charlie@email.com', 'CSE', 91.5)");
                System.out.println("Sample data inserted");
            }
            
        } catch (Exception e) {
            System.out.println("DB Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initComponents() {
        setTitle("Student Management System - Dashboard");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Dark theme menu bar
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(30, 30, 35));
        
        JMenu fileMenu = new JMenu("File");
        fileMenu.setForeground(Color.BLACK);
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> {
            try { if (connection != null) connection.close(); } catch (Exception ex) {}
            System.exit(0);
        });
        fileMenu.add(exitItem);
        
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setForeground(Color.BLACK);
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
        
        // Main panel with dark background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 25, 30));
        
        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(new Color(45, 45, 50));
        tabbedPane.setForeground(Color.BLACK);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // Add tabs
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Student Management", createManagementPanel());
        tabbedPane.addTab("Statistics", createStatisticsPanel());
        tabbedPane.addTab("About", createAboutPanel());
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        // Dark status bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBackground(new Color(20, 20, 25));
        statusPanel.setBorder(BorderFactory.createEtchedBorder());
        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(new Color(150, 150, 150));
        statusPanel.add(statusLabel);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
        System.out.println("MainFrame UI initialized and visible");
    }
    
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(25, 25, 30));
        
        // Welcome header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel welcomeLabel = new JLabel("Welcome to Student Management System");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setForeground(Color.WHITE);
        headerPanel.add(welcomeLabel);
        
        // Stats cards panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        statsPanel.setBackground(new Color(25, 25, 30));
        
        totalValueLabel = new JLabel("0");
        avgValueLabel = new JLabel("0%");
        passValueLabel = new JLabel("0%");
        coursesValueLabel = new JLabel("5");
        
        statsPanel.add(createStatCardWithLabel("Total Students", totalValueLabel, new Color(52, 152, 219)));
        statsPanel.add(createStatCardWithLabel("Average Marks", avgValueLabel, new Color(46, 204, 113)));
        statsPanel.add(createStatCardWithLabel("Passing Rate", passValueLabel, new Color(241, 196, 15)));
        statsPanel.add(createStatCardWithLabel("Active Courses", coursesValueLabel, new Color(155, 89, 182)));
        
        // Quick actions panel
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        actionsPanel.setBackground(new Color(30, 30, 35));
        actionsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70)), 
            "Quick Actions", 
            TitledBorder.CENTER, 
            TitledBorder.TOP, 
            new Font("Segoe UI", Font.BOLD, 14), 
            new Color(200, 200, 200)
        ));
        
        JButton addBtn = createDashboardButton("Add Student", new Color(46, 204, 113));
        JButton viewBtn = createDashboardButton("View Students", new Color(52, 152, 219));
        JButton statsBtn = createDashboardButton("View Stats", new Color(241, 196, 15));
        JButton refreshBtn = createDashboardButton("Refresh Stats", new Color(155, 89, 182));
        
        addBtn.addActionListener(e -> tabbedPane.setSelectedIndex(1));
        viewBtn.addActionListener(e -> tabbedPane.setSelectedIndex(1));
        statsBtn.addActionListener(e -> tabbedPane.setSelectedIndex(2));
        refreshBtn.addActionListener(e -> refreshDashboardStats());
        
        actionsPanel.add(addBtn);
        actionsPanel.add(viewBtn);
        actionsPanel.add(statsBtn);
        actionsPanel.add(refreshBtn);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(actionsPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createStatCardWithLabel(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(35, 35, 40));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(180, 180, 180));
        
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);
        
        return card;
    }
    
    private JButton createDashboardButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(160, 45));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void refreshDashboardStats() {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as total, AVG(marks) as avg, " +
                "SUM(CASE WHEN marks >= 50 THEN 1 ELSE 0 END) as passing FROM students");
            
            if (rs.next()) {
                int total = rs.getInt("total");
                float avg = rs.getFloat("avg");
                int passing = rs.getInt("passing");
                float passRate = total > 0 ? (passing * 100.0f / total) : 0;
                
                totalValueLabel.setText(String.valueOf(total));
                avgValueLabel.setText(String.format("%.2f%%", avg));
                passValueLabel.setText(String.format("%.1f%%", passRate));
                
                if (progressBar != null) {
                    progressBar.setValue((int) avg);
                }
                
                statusLabel.setText(String.format("Dashboard updated: %d students, Avg: %.2f%%, Pass Rate: %.1f%%", 
                    total, avg, passRate));
            }
        } catch (Exception e) {
            System.out.println("Error refreshing stats: " + e.getMessage());
            statusLabel.setText("Error refreshing stats: " + e.getMessage());
        }
    }
    
    private JPanel createManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(25, 25, 30));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(30, 30, 35));
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70)),
            "Student Information",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(200, 200, 200)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Name field
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Name :");
        nameLabel.setForeground(Color.WHITE);
        formPanel.add(nameLabel, gbc);
        
        gbc.gridx = 1;
        txtName = new JTextField(25);
        styleTextField(txtName);
        ((AbstractDocument) txtName.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                String newText = fb.getDocument().getText(0, fb.getDocument().getLength()) + text;
                if (newText.length() <= 25 && newText.matches("^[a-zA-Z\\s]*$")) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        formPanel.add(txtName, gbc);
        
        // Email field
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(Color.WHITE);
        formPanel.add(emailLabel, gbc);
        
        gbc.gridx = 1;
        txtEmail = new JTextField(30);
        styleTextField(txtEmail);
        ((AbstractDocument) txtEmail.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                String newText = fb.getDocument().getText(0, fb.getDocument().getLength()) + text;
                if (newText.length() <= 30) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        formPanel.add(txtEmail, gbc);
        
        // Course field
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel courseLabel = new JLabel("Course:");
        courseLabel.setForeground(Color.WHITE);
        formPanel.add(courseLabel, gbc);
        
        gbc.gridx = 1;
        cmbCourse = new JComboBox<>(new String[]{"CSE", "ECE", "IT", "MECH", "CIVIL"});
        cmbCourse.setBackground(new Color(45, 45, 50));
        cmbCourse.setForeground(Color.BLACK);
        formPanel.add(cmbCourse, gbc);
        
        // Marks field
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel marksLabel = new JLabel("Marks :");
        marksLabel.setForeground(Color.WHITE);
        formPanel.add(marksLabel, gbc);
        
        gbc.gridx = 1;
        txtMarks = new JTextField(5);
        styleTextField(txtMarks);
        ((AbstractDocument) txtMarks.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
                
                if (newText.length() > 5) {
                    Toolkit.getDefaultToolkit().beep();
                    return;
                }
                
                if (newText.matches("^\\d*\\.?\\d*$")) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        formPanel.add(txtMarks, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(30, 30, 35));
        
        JButton addBtn = createStyledButton("Add Student", new Color(46, 204, 113));
        JButton updateBtn = createStyledButton("Update", new Color(52, 152, 219));
        JButton deleteBtn = createStyledButton("Delete", new Color(231, 76, 60));
        JButton clearBtn = createStyledButton("Clear", new Color(149, 165, 166));
        
        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearFields());
        
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);
        
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);
        
        // Search panel with enhanced search
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(new Color(30, 30, 35));
        searchPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70)),
            "Search",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            new Color(180, 180, 180)
        ));
        
        JButton searchBtn = createStyledButton("Advanced Search", new Color(241, 196, 15));
        JButton showAllBtn = createStyledButton("Show All", new Color(52, 152, 219));
        
        searchBtn.addActionListener(e -> searchStudent());
        showAllBtn.addActionListener(e -> {
            loadStudentData();
            statusLabel.setText("Showing all " + tableModel.getRowCount() + " students");
        });
        
        searchPanel.add(searchBtn);
        searchPanel.add(showAllBtn);
        
        // Table
        String[] columns = {"ID", "Name", "Email", "Course", "Marks"};
        tableModel = new DefaultTableModel(columns, 0);
        
        table = new JTable(tableModel);
        table.setBackground(new Color(35, 35, 40));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(60, 60, 70));
        table.setRowHeight(28);
        table.getTableHeader().setBackground(new Color(45, 45, 50));
        table.getTableHeader().setForeground(Color.BLACK);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedStudent();
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(new Color(35, 35, 40));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(25, 25, 30));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void styleTextField(JTextField field) {
        field.setBackground(new Color(45, 45, 50));
        field.setForeground(Color.WHITE);
        field.setCaretColor(new Color(52, 152, 219));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 80), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(130, 38));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void addStudent() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String course = (String) cmbCourse.getSelectedItem();
        String marksStr = txtMarks.getText().trim();
        
        if (name.isEmpty() || email.isEmpty() || marksStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }
        
        if (name.length() > 25) {
            JOptionPane.showMessageDialog(this, "Name too long (max 25)");
            return;
        }
        
        if (email.length() > 30) {
            JOptionPane.showMessageDialog(this, "Email too long (max 30)");
            return;
        }
        
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Invalid email");
            return;
        }
        
        try {
            float marks = Float.parseFloat(marksStr);
            if (marks < 0 || marks > 100) {
                JOptionPane.showMessageDialog(this, "Marks must be 0-100");
                return;
            }
            
            String sql = "INSERT INTO students (name, email, course, marks) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, course);
            pstmt.setFloat(4, marks);
            pstmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Student added!");
            clearFields();
            loadStudentData();
            refreshDashboardStats();
            statusLabel.setText("Student added: " + name);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid marks format");
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                JOptionPane.showMessageDialog(this, "Email already exists!");
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private void updateStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to update");
            return;
        }
        
        int id = (int) tableModel.getValueAt(row, 0);
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String course = (String) cmbCourse.getSelectedItem();
        String marksStr = txtMarks.getText().trim();
        
        try {
            float marks = Float.parseFloat(marksStr);
            String sql = "UPDATE students SET name=?, email=?, course=?, marks=? WHERE id=?";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, course);
            pstmt.setFloat(4, marks);
            pstmt.setInt(5, id);
            pstmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Student updated!");
            loadStudentData();
            refreshDashboardStats();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to delete");
            return;
        }
        
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this student?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                PreparedStatement pstmt = connection.prepareStatement("DELETE FROM students WHERE id=?");
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student deleted!");
                loadStudentData();
                refreshDashboardStats();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private void searchStudent() {
        // Create main panel with scroll pane
        JPanel mainSearchPanel = new JPanel(new BorderLayout());
        
        // Create search dialog panel
        JPanel searchPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Search by dropdown
        JComboBox<String> searchByCombo = new JComboBox<>(new String[]{"Name", "Course", "Marks"});
        searchByCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JTextField minMarksField = new JTextField(10);
        minMarksField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField maxMarksField = new JTextField(10);
        maxMarksField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Create marks panel with better layout
        JPanel marksPanel = new JPanel(new GridBagLayout());
        marksPanel.setBorder(BorderFactory.createTitledBorder("Marks Range"));
        GridBagConstraints marksGbc = new GridBagConstraints();
        marksGbc.insets = new Insets(5, 5, 5, 5);
        marksGbc.fill = GridBagConstraints.HORIZONTAL;
        
        marksGbc.gridx = 0; marksGbc.gridy = 0;
        marksPanel.add(new JLabel("Minimum Marks:"), marksGbc);
        marksGbc.gridx = 1;
        marksPanel.add(minMarksField, marksGbc);
        
        marksGbc.gridx = 0; marksGbc.gridy = 1;
        marksPanel.add(new JLabel("Maximum Marks:"), marksGbc);
        marksGbc.gridx = 1;
        marksPanel.add(maxMarksField, marksGbc);
        
        marksPanel.setVisible(false);
        
        // Search by dropdown
        gbc.gridx = 0; gbc.gridy = 0;
        searchPanel.add(new JLabel("Search by:"), gbc);
        gbc.gridx = 1;
        searchPanel.add(searchByCombo, gbc);
        
        // Keyword field (for Name and Course)
        gbc.gridx = 0; gbc.gridy = 1;
        searchPanel.add(new JLabel("Keyword:"), gbc);
        gbc.gridx = 1;
        searchPanel.add(searchField, gbc);
        
        // Marks panel
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        searchPanel.add(marksPanel, gbc);
        
        // Add instruction label
        JLabel instructionLabel = new JLabel("Tip: For marks search, enter min and/or max marks");
        instructionLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        instructionLabel.setForeground(new Color(100, 100, 100));
        gbc.gridy = 3;
        searchPanel.add(instructionLabel, gbc);
        
        // Wrap search panel in scroll pane
        JScrollPane scrollPane = new JScrollPane(searchPanel);
        scrollPane.setBorder(null);
        scrollPane.setPreferredSize(new Dimension(450, 350));
        mainSearchPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Show/hide based on selection
        searchByCombo.addActionListener(e -> {
            boolean isMarks = searchByCombo.getSelectedItem().equals("Marks");
            marksPanel.setVisible(isMarks);
            searchField.setVisible(!isMarks);
            instructionLabel.setVisible(isMarks);
            
            // Repack the dialog
            SwingUtilities.getWindowAncestor(searchPanel).pack();
        });
        
        int result = JOptionPane.showConfirmDialog(this, mainSearchPanel, "Advanced Search", 
                                                   JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String searchBy = (String) searchByCombo.getSelectedItem();
            String keyword = searchField.getText().trim();
            
            try {
                String sql = "";
                PreparedStatement pstmt;
                
                if (searchBy.equals("Name")) {
                    if (keyword.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter a name to search");
                        return;
                    }
                    sql = "SELECT * FROM students WHERE name LIKE ? ORDER BY id";
                    pstmt = connection.prepareStatement(sql);
                    pstmt.setString(1, "%" + keyword + "%");
                    
                } else if (searchBy.equals("Course")) {
                    if (keyword.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter a course to search");
                        return;
                    }
                    sql = "SELECT * FROM students WHERE course LIKE ? ORDER BY id";
                    pstmt = connection.prepareStatement(sql);
                    pstmt.setString(1, "%" + keyword + "%");
                    
                } else { // Marks
                    String minMarksStr = minMarksField.getText().trim();
                    String maxMarksStr = maxMarksField.getText().trim();
                    
                    if (minMarksStr.isEmpty() && maxMarksStr.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter min or max marks to search");
                        return;
                    }
                    
                    StringBuilder sqlBuilder = new StringBuilder("SELECT * FROM students WHERE ");
                    boolean hasCondition = false;
                    
                    if (!minMarksStr.isEmpty()) {
                        try {
                            float minMarks = Float.parseFloat(minMarksStr);
                            if (minMarks < 0 || minMarks > 100) {
                                JOptionPane.showMessageDialog(this, "Min marks must be between 0 and 100");
                                return;
                            }
                            sqlBuilder.append("marks >= ? ");
                            hasCondition = true;
                        } catch (NumberFormatException e) {
                            JOptionPane.showMessageDialog(this, "Invalid min marks format");
                            return;
                        }
                    }
                    
                    if (!maxMarksStr.isEmpty()) {
                        try {
                            float maxMarks = Float.parseFloat(maxMarksStr);
                            if (maxMarks < 0 || maxMarks > 100) {
                                JOptionPane.showMessageDialog(this, "Max marks must be between 0 and 100");
                                return;
                            }
                            if (hasCondition) {
                                sqlBuilder.append("AND marks <= ? ");
                            } else {
                                sqlBuilder.append("marks <= ? ");
                                hasCondition = true;
                            }
                        } catch (NumberFormatException e) {
                            JOptionPane.showMessageDialog(this, "Invalid max marks format");
                            return;
                        }
                    }
                    
                    // Validate min <= max if both provided
                    if (!minMarksStr.isEmpty() && !maxMarksStr.isEmpty()) {
                        float minMarks = Float.parseFloat(minMarksStr);
                        float maxMarks = Float.parseFloat(maxMarksStr);
                        if (minMarks > maxMarks) {
                            JOptionPane.showMessageDialog(this, "Min marks cannot be greater than max marks");
                            return;
                        }
                    }
                    
                    sqlBuilder.append("ORDER BY marks");
                    sql = sqlBuilder.toString();
                    pstmt = connection.prepareStatement(sql);
                    
                    int paramIndex = 1;
                    if (!minMarksStr.isEmpty()) {
                        pstmt.setFloat(paramIndex++, Float.parseFloat(minMarksStr));
                    }
                    if (!maxMarksStr.isEmpty()) {
                        pstmt.setFloat(paramIndex++, Float.parseFloat(maxMarksStr));
                    }
                }
                
                ResultSet rs = pstmt.executeQuery();
                tableModel.setRowCount(0);
                
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getInt("id"), 
                        rs.getString("name"), 
                        rs.getString("email"),
                        rs.getString("course"), 
                        rs.getFloat("marks")
                    });
                }
                
                String searchInfo = "";
                if (searchBy.equals("Marks")) {
                    String minStr = minMarksField.getText().trim();
                    String maxStr = maxMarksField.getText().trim();
                    if (!minStr.isEmpty() && !maxStr.isEmpty()) {
                        searchInfo = " between " + minStr + " and " + maxStr;
                    } else if (!minStr.isEmpty()) {
                        searchInfo = " >= " + minStr;
                    } else if (!maxStr.isEmpty()) {
                        searchInfo = " <= " + maxStr;
                    }
                } else {
                    searchInfo = " containing '" + keyword + "'";
                }
                
                statusLabel.setText("Found " + tableModel.getRowCount() + " student(s) with " + 
                                   searchBy.toLowerCase() + searchInfo);
                
                if (tableModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(this, "No students found matching your search criteria");
                }
                
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Search error: " + e.getMessage());
            }
        }
    }
    
    private void loadStudentData() {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM students ORDER BY id");
            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                    rs.getString("course"), rs.getFloat("marks")
                });
            }
            statusLabel.setText("Loaded " + tableModel.getRowCount() + " students");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading: " + e.getMessage());
        }
    }
    
    private void loadSelectedStudent() {
        int row = table.getSelectedRow();
        if (row != -1) {
            txtName.setText(tableModel.getValueAt(row, 1).toString());
            txtEmail.setText(tableModel.getValueAt(row, 2).toString());
            cmbCourse.setSelectedItem(tableModel.getValueAt(row, 3).toString());
            txtMarks.setText(tableModel.getValueAt(row, 4).toString());
        }
    }
    
    private void clearFields() {
        txtName.setText("");
        txtEmail.setText("");
        txtMarks.setText("");
        cmbCourse.setSelectedIndex(0);
        table.clearSelection();
        statusLabel.setText("Fields cleared");
    }
    
        private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(25, 25, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel totalLabel = new JLabel("Total Students: ");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setForeground(Color.WHITE);
        
        JLabel avgLabel = new JLabel("Average Marks: ");
        avgLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        avgLabel.setForeground(Color.WHITE);
        
        JLabel passLabel = new JLabel("Passing Rate: ");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        passLabel.setForeground(Color.WHITE);
        
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(46, 204, 113));
        progressBar.setBackground(new Color(60, 60, 70));
        progressBar.setPreferredSize(new Dimension(300, 30));
        
        JButton refreshBtn = createStyledButton("Refresh Statistics", new Color(52, 152, 219));
        refreshBtn.addActionListener(e -> refreshDashboardStats());
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(totalLabel, gbc);
        gbc.gridy = 1;
        panel.add(avgLabel, gbc);
        gbc.gridy = 2;
        panel.add(passLabel, gbc);
        gbc.gridy = 3;
        panel.add(progressBar, gbc);
        gbc.gridy = 4;
        panel.add(refreshBtn, gbc);
        
        return panel;
    }
    
    private JPanel createAboutPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(25, 25, 30));
        
        JTextArea text = new JTextArea();
        text.setText(
            "========================================\n" +
            "   STUDENT MANAGEMENT SYSTEM\n" +
            "   Version 2.0 with SQLite Database\n" +
            "========================================\n\n" +
            "Database Schema:\n" +
            "  - name: VARCHAR(25) NOT NULL\n" +
            "  - email: VARCHAR(30) NOT NULL UNIQUE\n" +
            "  - course: VARCHAR(10) NOT NULL\n" +
            "  - marks: FLOAT(4) NOT NULL\n\n" +
            "Features:\n" +
            "  - Dashboard with Real-time Statistics\n" +
            "  - Add, Update, Delete Students\n" +
            "  - Advanced Search (by Name, Course, Marks Range)\n" +
            "  - Persistent Data Storage\n" +
            "  - Dark Theme UI\n" +
            "  - Remember Me Functionality\n\n" +
            "Search Capabilities:\n" +
            "  - Search by Name (partial match)\n" +
            "  - Search by Course (partial match)\n" +
            "  - Search by Marks Range (min/max)\n\n" +
            "Login Credentials:\n" +
            "  Username: admin\n" +
            "  Password: admin123\n\n" +
            "Database File: students.db\n" +
            "========================================"
        );
        text.setFont(new Font("Monospaced", Font.PLAIN, 12));
        text.setEditable(false);
        text.setBackground(new Color(35, 35, 40));
        text.setForeground(new Color(200, 200, 200));
        text.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(text, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this, 
            "========================================\n" +
            "   STUDENT MANAGEMENT SYSTEM\n" +
            "   Version 2.0\n" +
            "========================================\n\n" +
            "Database: SQLite\n" +
            "Data persists in students.db\n\n" +
            "Features:\n" +
            "  - Dashboard with real-time stats\n" +
            "  - CRUD operations (Add, Update, Delete)\n" +
            "  - Advanced Search (Name, Course, Marks Range)\n" +
            "  - Dark theme design\n" +
            "  - Remember Me functionality\n" +
            "  - Data validation (VARCHAR 25, VARCHAR 30, FLOAT 4)\n\n" +
            "Search Options:\n" +
            "  - By Name: Partial match (e.g., 'john' finds John Doe)\n" +
            "  - By Course: Partial match (e.g., 'CSE' finds all CSE students)\n" +
            "  - By Marks: Range search (e.g., 70 to 90)\n\n" +
            "Developed for CSE Year 2\n" +
            "Student Management System Project\n" +
            "========================================",
            "About", JOptionPane.INFORMATION_MESSAGE);
    }
}