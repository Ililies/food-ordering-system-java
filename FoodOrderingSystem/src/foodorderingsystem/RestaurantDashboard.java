package foodorderingsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class RestaurantDashboard extends JFrame {
    private JTextField dishNameField;
    private JTextField dishPriceField;
    private JTextArea dishDescriptionField;
    private JTable dishesTable;
    private DefaultTableModel tableModel;
    private Connection conn;
    private int restaurantId;

    public RestaurantDashboard(int userId) {
        connectToDatabase();

        try {
            // استعلام للحصول على restaurant_id من user_id
            String sql = "SELECT restaurant_id FROM Restaurants WHERE user_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                restaurantId = rs.getInt("restaurant_id");
                System.out.println("Restaurant ID: " + restaurantId); // تأكيد
            } else {
                JOptionPane.showMessageDialog(this, "Restaurant ID not found for user.");
                dispose();
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            return;
        }

        setTitle("Restaurant Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setVisible(true);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(4, 2));

        JLabel dishNameLabel = new JLabel("Dish Name:");
        JLabel dishPriceLabel = new JLabel("Dish Price:");
        JLabel dishDescriptionLabel = new JLabel("Dish Description:");

        dishNameField = new JTextField();
        dishPriceField = new JTextField();
        dishDescriptionField = new JTextArea();
        JScrollPane descriptionScroll = new JScrollPane(dishDescriptionField);

        JButton addDishButton = new JButton("Add Dish");
        addDishButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addDish();
            }
        });

        inputPanel.add(dishNameLabel);
        inputPanel.add(dishNameField);
        inputPanel.add(dishPriceLabel);
        inputPanel.add(dishPriceField);
        inputPanel.add(dishDescriptionLabel);
        inputPanel.add(descriptionScroll);
        inputPanel.add(addDishButton);

        String[] columnNames = {"Dish Name", "Price", "Description"};
        tableModel = new DefaultTableModel(columnNames, 0);
        dishesTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(dishesTable);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        JButton trackOrdersButton = new JButton("Order Tracking");
        trackOrdersButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new OrderTrackingForm(restaurantId);
            }
        });
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(trackOrdersButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadDishes();
    }

    private void connectToDatabase() {
        conn = DatabaseConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Failed to connect to database.");
            System.exit(1);  // إنهاء البرنامج إذا فشل الاتصال
        }
    }

    private void addDish() {
        String dishName = dishNameField.getText().trim();
        String dishPrice = dishPriceField.getText().trim();
        String dishDescription = dishDescriptionField.getText().trim();

        if (dishName.isEmpty() || dishPrice.isEmpty() || dishDescription.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        try {
            // تحقق من وجود المطعم في جدول Restaurants
            String checkRestaurantQuery = "SELECT COUNT(*) FROM Restaurants WHERE restaurant_id = ?";
            PreparedStatement checkRestaurantStmt = conn.prepareStatement(checkRestaurantQuery);
            checkRestaurantStmt.setInt(1, restaurantId);
            ResultSet rs = checkRestaurantStmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                JOptionPane.showMessageDialog(this, "Restaurant ID not found.");
                return;
            }

            // إذا كان المطعم موجودًا، أضف الطبق
            double price = Double.parseDouble(dishPrice);
            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Price must be greater than zero.");
                return;
            }

            String query = "INSERT INTO Dishes (name, description, price, restaurant_id) VALUES (?, ?, ?, ?)";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, dishName);
            statement.setString(2, dishDescription);
            statement.setDouble(3, price);
            statement.setInt(4, restaurantId);
            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Dish added successfully.");
                loadDishes();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add the dish.");
            }

            // إعادة تعيين الحقول
            dishNameField.setText("");
            dishPriceField.setText("");
            dishDescriptionField.setText("");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid price format.");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }

    private void loadDishes() {
        try {
            String query = "SELECT * FROM Dishes WHERE restaurant_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, restaurantId);
            ResultSet rs = stmt.executeQuery();

            tableModel.setRowCount(0);
            while (rs.next()) {
                String dishName = rs.getString("name");
                double dishPrice = rs.getDouble("price");
                String dishDescription = rs.getString("description");
                tableModel.addRow(new Object[]{dishName, dishPrice, dishDescription});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
}
