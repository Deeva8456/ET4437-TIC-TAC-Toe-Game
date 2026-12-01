    
package com.mycompany.tiptactoeclient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
// Theme colours
private static final Color BACKGROUND = Color.decode("#1E2430");
private static final Color X_COLOR = Color.decode("#4FC3F7");
private static final Color O_COLOR = Color.decode("#FF8A65");
private static final Color BACKGROUND_CELL = Color.decode("#2B3242");
private static final Color DIMMED_CELL = Color.decode("#3C465C");
private static final Color TEXT = Color.decode("#E2E8F0");
    // Text fields for the user's login details
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {

        // Set up the login window
        setTitle("Tic Tac Toe - Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create the main panel
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // Create heading
        JLabel title = new JLabel(
            "Login to Tic Tac Toe",
            SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(X_COLOR);

        // Create form panel
        JPanel formPanel = new JPanel(
            new GridLayout(3, 2, 10, 10)
        );
        formPanel.setBackground(BACKGROUND);
        formPanel.setBorder(new EmptyBorder(10, 5, 10, 5));
        // Username
        JLabel usernameLabel = new JLabel("Username:");
        usernameField = new JTextField();
        usernameField.setBackground(BACKGROUND_CELL);
        usernameField.setForeground(TEXT);
        usernameField.setCaretColor(TEXT);
        usernameLabel.setForeground(TEXT);
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14));

        // Password
        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField();
        passwordField.setBackground(BACKGROUND_CELL);
        passwordField.setForeground(TEXT);
        passwordField.setCaretColor(TEXT);
        passwordLabel.setForeground(TEXT);
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));
        // Buttons
       JButton loginButton = new JButton("Login");
         styleButton(loginButton, X_COLOR);

    JButton backButton = new JButton("Back");
    styleButton(backButton, O_COLOR);
        // Add components to form
        formPanel.add(usernameLabel);
        formPanel.add(usernameField);

        formPanel.add(passwordLabel);
        formPanel.add(passwordField);

        formPanel.add(loginButton);
        formPanel.add(backButton);

        // Add everything to main panel
        panel.add(title, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);

        add(panel);

        // Login button action
        loginButton.addActionListener(e -> {

            String username = usernameField.getText().trim();
            char[] password = passwordField.getPassword();

            // Check if any fields are empty
            if (username.isEmpty() || password.length == 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter your username and password."
                );

} else {

    try {
        // Connect to the web service
        WebServiceClient client = new WebServiceClient();

        // Check username and password
        int userId = client.login(
            username,
            new String(password)
        );

        if (userId > 0) {

            // Login successful
            JOptionPane.showMessageDialog(
                this,
                "Login successful! Welcome " + username
            );

            // We will open the Main Menu here later
            
            new MainFrame (client,userId,username).setVisible(true);
            dispose();

        } else if (userId == 0) {

            // Incorrect login details
            JOptionPane.showMessageDialog(
                this,
                "Incorrect username or password."
            );

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Login could not be completed."
            );
        }

    } catch (Exception ex) {

        JOptionPane.showMessageDialog(
            this,
            "Could not connect to the web service."
        );
    }
}

            java.util.Arrays.fill(password, '\0');
        });

        // Back button returns to Welcome Screen
        backButton.addActionListener(e -> {
            new WelcomeFrame().setVisible(true);
            dispose();
        });
    }
     // Reusable button styling method
    private void styleButton(JButton button, Color buttonColor) {
        button.setBackground(buttonColor);
        button.setForeground(BACKGROUND);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }


}
