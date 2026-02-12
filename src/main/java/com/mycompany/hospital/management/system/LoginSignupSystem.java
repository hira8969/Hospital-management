package com.mycompany.hospital.management.system;

import com.mycompany.hospital.management.system.Main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginSignupSystem extends JFrame implements ActionListener {
    // UI components
    CardLayout cardLayout;
    JPanel mainPanel, loginPanel, signupPanel;

    JTextField loginUserField, signupUserField;
    JPasswordField loginPassField, signupPassField;

    JButton loginBtn, gotoSignupBtn, signupBtn, gotoLoginBtn;

    // Database Connection info
    final String DB_URL = "jdbc:mysql://localhost:3306/Hospital";
    final String DB_USER = "root"; // your MySQL username
    final String DB_PASS = "Hira2006@"; // your MySQL password

    public LoginSignupSystem() {
        setTitle("Login & Signup System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // create both panels
        createLoginPanel();
        createSignupPanel();

        mainPanel.add(loginPanel, "Login");
        mainPanel.add(signupPanel, "Signup");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
    }

    private void createLoginPanel() {
        loginPanel = new JPanel();
        loginPanel.setLayout(null);
        loginPanel.setBackground(new Color(240, 248, 255));

        JLabel title = new JLabel("Login Page", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBounds(100, 30, 200, 30);
        loginPanel.add(title);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 90, 100, 25);
        loginPanel.add(userLabel);

        loginUserField = new JTextField();
        loginUserField.setBounds(150, 90, 180, 25);
        loginPanel.add(loginUserField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 130, 100, 25);
        loginPanel.add(passLabel);

        loginPassField = new JPasswordField();
        loginPassField.setBounds(150, 130, 180, 25);
        loginPanel.add(loginPassField);

        loginBtn = new JButton("Login");
        loginBtn.setBounds(80, 190, 100, 30);
        loginBtn.addActionListener(this);
        loginPanel.add(loginBtn);

        gotoSignupBtn = new JButton("Sign Up");
        gotoSignupBtn.setBounds(200, 190, 100, 30);
        gotoSignupBtn.addActionListener(this);
        loginPanel.add(gotoSignupBtn);
    }

    private void createSignupPanel() {
        signupPanel = new JPanel();
        signupPanel.setLayout(null);
        signupPanel.setBackground(new Color(245, 245, 250));

        JLabel title = new JLabel("Signup Page", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBounds(100, 30, 200, 30);
        signupPanel.add(title);

        JLabel userLabel = new JLabel("New Username:");
        userLabel.setBounds(50, 90, 100, 25);
        signupPanel.add(userLabel);

        signupUserField = new JTextField();
        signupUserField.setBounds(150, 90, 180, 25);
        signupPanel.add(signupUserField);

        JLabel passLabel = new JLabel("New Password:");
        passLabel.setBounds(50, 130, 100, 25);
        signupPanel.add(passLabel);

        signupPassField = new JPasswordField();
        signupPassField.setBounds(150, 130, 180, 25);
        signupPanel.add(signupPassField);

        signupBtn = new JButton("Sign Up");
        signupBtn.setBounds(80, 190, 100, 30);
        signupBtn.addActionListener(this);
        signupPanel.add(signupBtn);

        gotoLoginBtn = new JButton("Back to Login");
        gotoLoginBtn.setBounds(200, 190, 130, 30);
        gotoLoginBtn.addActionListener(this);
        signupPanel.add(gotoLoginBtn);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == gotoSignupBtn) {
            cardLayout.show(mainPanel, "Signup");
        } else if (e.getSource() == gotoLoginBtn) {
            cardLayout.show(mainPanel, "Login");
        } else if (e.getSource() == loginBtn) {
            handleLogin();
        } else if (e.getSource() == signupBtn) {
            handleSignup();
        }
    }

    private void handleLogin() {
        String username = loginUserField.getText();
        String password = new String(loginPassField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String query = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + username);
                this.dispose();
                SwingUtilities.invokeLater(() -> {
                    Main dashboard = new Main();
                    dashboard.setVisible(true);
                });


            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void handleSignup() {
        String username = signupUserField.getText();
        String password = new String(signupPassField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String checkQuery = "SELECT * FROM users WHERE username=?";
            PreparedStatement checkPst = con.prepareStatement(checkQuery);
            checkPst.setString(1, username);
            ResultSet rs = checkPst.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Username already exists!");
                return;
            }

            String query = "INSERT INTO users(username, password) VALUES(?, ?)";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Signup Successful! You can login now.");

            signupUserField.setText("");
            signupPassField.setText("");
            cardLayout.show(mainPanel, "Login");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "MySQL Driver not found!");
        }

        SwingUtilities.invokeLater(() -> {
            new LoginSignupSystem().setVisible(true);
        });
    }
}
