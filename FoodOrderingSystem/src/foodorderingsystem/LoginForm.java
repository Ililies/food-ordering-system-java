package foodorderingsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginForm extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton, forgotPasswordButton;

    public LoginForm() {
        setTitle("Login");
        setSize(350, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 2, 10, 10));

        JLabel emailLabel = new JLabel("Email:");
        emailField = new JTextField();

        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField();

        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        forgotPasswordButton = new JButton("Forgot Password?");

        add(emailLabel); add(emailField);
        add(passwordLabel); add(passwordField);
        add(registerButton); add(loginButton);
        add(forgotPasswordButton);

        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loginUser();
            }
        });

        registerButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new RegisterForm();
            }
        });

        forgotPasswordButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new ForgotPasswordForm();
            }
        });

        setVisible(true);
    }

    private void loginUser() {
        String email = emailField.getText().trim();
        String password = String.valueOf(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/FoodOrderingSystem", "root", "Ll123456@");
             PreparedStatement ps = con.prepareStatement("SELECT * FROM Users WHERE email=? AND password=?")) {

            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String name = rs.getString("name");
                String role = rs.getString("role");
                int userId = rs.getInt("user_id");

                JOptionPane.showMessageDialog(this, "Welcome, " + name + " (" + role + ")");
                dispose();
                
                switch (role) {
                    case "admin":
                        new AdminDashboard();
                        break;

                    case "customer":
                        new CustomerDashboard(userId);
                        break;

                    case "restaurant": {
                        // ✅ افتح كتلة مستقلة لتعريف المتغيرات
                        PreparedStatement restaurantStmt = con.prepareStatement("SELECT restaurant_id FROM Restaurants WHERE user_id = ?");
                        restaurantStmt.setInt(1, userId);
                        ResultSet restaurantRs = restaurantStmt.executeQuery();

                        if (restaurantRs.next()) {
                            int restaurantId = restaurantRs.getInt("restaurant_id");
                            new RestaurantDashboard(restaurantId);
                        } else {
                            JOptionPane.showMessageDialog(this, "Restaurant ID not found.");
                        }
                        break; // ✅ لا تنسَ الـ break داخل الكتلة
                    }

                    default:
                        JOptionPane.showMessageDialog(this, "Unknown role.");
                        break;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password.");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginForm();
            }
        });
    }
}
