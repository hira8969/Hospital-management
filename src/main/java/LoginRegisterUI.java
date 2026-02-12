

import com.mycompany.hospital.management.system.Main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginRegisterUI extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private Connection conn;

    public LoginRegisterUI() {
        setTitle("🏥 Hospital Management System - Login/Register");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JLabel titleLabel = new JLabel("Hospital Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(25, 111, 61));
        add(titleLabel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        formPanel.add(userLabel);

        usernameField = new JTextField();
        formPanel.add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        formPanel.add(passLabel);

        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        styleButton(loginBtn, new Color(39, 174, 96));
        styleButton(registerBtn, new Color(52, 152, 219));

        formPanel.add(loginBtn);
        formPanel.add(registerBtn);

        add(formPanel, BorderLayout.CENTER);

        // Database Connection
        connectDatabase();

        // Button Actions
        loginBtn.addActionListener(e -> handleLogin());
        registerBtn.addActionListener(e -> handleRegister());

        setVisible(true);
    }

    private void connectDatabase() {
        try {
            Class.forName("com.cj.mysql.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/Hospital", "root", "Hira2006@");
            System.out.println("✅ Connected to MySQL successfully!");
        } catch (SQLException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, " Database Connection Failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please enter username and password!");
            return;
        }

        String query = "SELECT * FROM users WHERE username=? AND password=?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, " Login Successful!");

                this.dispose();
                SwingUtilities.invokeLater(() -> {
                    Main dashboard = new Main();
                    dashboard.setVisible(true);
                });



            } else {
                JOptionPane.showMessageDialog(this, " Invalid Username or Password!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Error: " + e.getMessage());
        }
    }

    private void handleRegister() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill all fields!");
            return;
        }

        String checkQuery = "SELECT * FROM users WHERE username=?";
        String insertQuery = "INSERT INTO users (username, password) VALUES (?, ?)";

        try (PreparedStatement check = conn.prepareStatement(checkQuery)) {
            check.setString(1, username);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, " Username already exists!");
                return;
            }

            try (PreparedStatement insert = conn.prepareStatement(insertQuery)) {
                insert.setString(1, username);
                insert.setString(2, password);
                insert.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Registration Successful! You can now login.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Error: " + e.getMessage());
        }
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginRegisterUI::new);
    }
}
