
package com.mycompany.tiptactoeclient;

import javax.swing.*;
import java.awt.*;

public class WelcomeFrame extends JFrame {
    // Theme colours
private static final Color BACKGROUND = Color.decode("#1E2430");
private static final Color X_COLOR = Color.decode("#4FC3F7");
private static final Color O_COLOR = Color.decode("#FF8A65");
private static final Color BACKGROUND_CELL = Color.decode("#2B3242");
private static final Color DIMMED_CELL = Color.decode("#3C465C");
private static final Color TEXT = Color.decode("#E2E8F0");

    public WelcomeFrame() {

        // Set up the window
        setTitle("Tic Tac Toe");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create the main panel
        JPanel panel = new JPanel();
        panel.setBackground(BACKGROUND);
        panel.setLayout(new GridLayout(4, 1, 10, 10));

        // Create title
        JLabel title = new JLabel(
            "Tic Tac Toe", SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(X_COLOR);

        // Welcome message
        JLabel welcome = new JLabel(
            "Welcome to Tic Tac Toe!",
            SwingConstants.CENTER
        );
        welcome.setForeground(TEXT);
        welcome.setFont(new Font("Arial", Font.PLAIN, 16));

        // Create buttons
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(X_COLOR);
        loginButton.setForeground(BACKGROUND);
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JButton registerButton = new JButton("Register");
        registerButton.setBackground(O_COLOR);
        registerButton.setForeground(BACKGROUND);
        registerButton.setFont(new Font("Arial", Font.BOLD, 16));
        registerButton.setFocusPainted(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
       // Open the Login window
        loginButton.addActionListener(e -> {
        new LoginFrame().setVisible(true);
        dispose();
    });

       
        // Open the Registration window
        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        // Add components
        panel.add(title);
        panel.add(welcome);
        panel.add(loginButton);
        panel.add(registerButton);

        // Show panel
        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new WelcomeFrame().setVisible(true);
        });
    }
}
