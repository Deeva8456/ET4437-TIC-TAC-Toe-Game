
package com.mycompany.tiptactoeclient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;

public class RegisterFrame extends JFrame {
// Theme colours
private static final Color BACKGROUND = Color.decode("#1E2430");
private static final Color X_COLOR = Color.decode("#4FC3F7");
private static final Color O_COLOR = Color.decode("#FF8A65");
private static final Color BACKGROUND_CELL = Color.decode("#2B3242");
private static final Color DIMMED_CELL = Color.decode("#3C465C");
private static final Color TEXT = Color.decode("#E2E8F0");
    // Fields for user information
    private JTextField firstNameField;
    private JTextField surnameField;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public RegisterFrame() {

        // Set up the window
        setTitle("Tic Tac Toe - Register");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create the main panel
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // Create heading
        JLabel title = new JLabel(
            "Create an Account",
            SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 22));
    title.setForeground(X_COLOR);
        // Create the registration form
        JPanel formPanel = new JPanel(
            new GridLayout(5, 2, 10, 10)
        );
        formPanel.setBackground(BACKGROUND);
        formPanel.setBorder(new EmptyBorder(10, 5, 10, 5));
        // Create input fields
        firstNameField = new JTextField();
        surnameField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        firstNameField.setBackground(BACKGROUND_CELL);
        firstNameField.setForeground(TEXT);
        firstNameField.setCaretColor(TEXT);
    
        surnameField.setBackground(BACKGROUND_CELL);
        surnameField.setForeground(TEXT);
        surnameField.setCaretColor(TEXT);

        usernameField.setBackground(BACKGROUND_CELL);
        usernameField.setForeground(TEXT);
        usernameField.setCaretColor(TEXT);
        
        passwordField.setBackground(BACKGROUND_CELL);
        passwordField.setForeground(TEXT);
        passwordField.setCaretColor(TEXT);
        // Create buttons
        JButton registerButton = new JButton("Register");
        styleButton(registerButton, X_COLOR);

        JButton backButton = new JButton("Back");
        styleButton(backButton, O_COLOR);
      // Add labels and fields
        JLabel firstNameLabel = new JLabel("First Name:");
        JLabel surnameLabel = new JLabel("Surname:");
        JLabel usernameLabel = new JLabel("Username:");
        JLabel passwordLabel = new JLabel("Password:");

        JLabel[] labels = {firstNameLabel, surnameLabel, usernameLabel, passwordLabel};

for (JLabel label : labels) {
    label.setForeground(TEXT);
    label.setFont(new Font("Arial", Font.BOLD, 14));
}

formPanel.add(firstNameLabel);
formPanel.add(firstNameField);

formPanel.add(surnameLabel);
formPanel.add(surnameField);

formPanel.add(usernameLabel);
formPanel.add(usernameField);

formPanel.add(passwordLabel);
formPanel.add(passwordField);

        // Add buttons
        formPanel.add(registerButton);
        formPanel.add(backButton);

        // Add components to main panel
        panel.add(title, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);

        add(panel);

        // Register button action
        registerButton.addActionListener(e -> {

            String firstName = firstNameField.getText().trim();
            String surname = surnameField.getText().trim();
            String username = usernameField.getText().trim();
            char[] password = passwordField.getPassword();

            // Check for empty fields
            if (firstName.isEmpty() ||
                surname.isEmpty() ||
                username.isEmpty() ||
                password.length == 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields."
                );

           
} else {

    try {
        // Connect to the web service
        WebServiceClient client = new WebServiceClient();

        // Register the new user
        String result = client.register(
            username,
            new String(password),
            firstName,
            surname
        );

        if ("ERROR-REPEAT".equals(result)) {

            JOptionPane.showMessageDialog(
                this,
                "Username already exists. Please choose another."
            );

        } else {

            try {
                int userId = Integer.parseInt(result);

                if (userId > 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Registration successful! Welcome " + username
                    );

                    // Main menu will open here later
                    new MainFrame(client,userId,username).setVisible(true);
                    dispose();

                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Registration failed."
                    );
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Registration failed: " + result
                );
            }
        }

    } catch (Exception ex) {

        JOptionPane.showMessageDialog(
            this,
            "Could not connect to the web service."
        );
    }
}

            Arrays.fill(password, '\0');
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
