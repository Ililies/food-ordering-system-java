package foodorderingsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CustomerDashboard extends JFrame {
    private int userId;
    private String customerName;
    private JPanel contentPanel;
    private DefaultTableModel ordersModel;

    public CustomerDashboard(int userId) {
        this.userId = userId;
        this.customerName = fetchCustomerName(userId);

        setTitle("Customer Dashboard");
        setSize(450, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== Top Panel =====
        JPanel topPanel = new JPanel(new BorderLayout());

        JLabel welcomeLabel = new JLabel("Welcome, " + customerName, SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(welcomeLabel, BorderLayout.CENTER);

        JPanel controlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("Logout");
        JButton exitButton = new JButton("Exit");
        controlButtons.add(logoutButton);
        controlButtons.add(exitButton);
        topPanel.add(controlButtons, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ===== Side Panel =====
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new GridLayout(5, 1, 10, 10));
        sidePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel restaurantLabel = new JLabel("Restaurant List");
        JLabel ordersLabel = new JLabel("My Orders");

        restaurantLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ordersLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        sidePanel.add(restaurantLabel);
        sidePanel.add(ordersLabel);
        add(sidePanel, BorderLayout.WEST);

        // ===== Content Panel =====
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setPreferredSize(new Dimension(400, 400));
        add(contentPanel, BorderLayout.CENTER);

        // ===== Events =====
        ordersLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showOrders();
            }
        });

        restaurantLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new RestaurantListingForm(userId);  // تأكد من تمرير userId هنا
            }
        });

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginForm();
        });

        exitButton.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    private String fetchCustomerName(int userId) {
        String name = "Customer";
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/FoodOrderingSystem", "root", "Ll123456@")) {
            PreparedStatement ps = con.prepareStatement("SELECT name FROM Users WHERE id = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                name = rs.getString("name");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return name;
    }

    private void showOrders() {
        contentPanel.removeAll();

        ordersModel = new DefaultTableModel(new String[]{"Order ID", "Status", "Price"}, 0);
        JTable ordersTable = new JTable(ordersModel);
        contentPanel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        // ===== تعديل هنا إذا لم يكن هناك طلبات للمستخدم =====
        boolean hasOrders = false;

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/FoodOrderingSystem", "root", "Ll123456@")) {
            PreparedStatement ps = con.prepareStatement("SELECT order_id, status, total_price FROM Orders WHERE user_id = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                hasOrders = true;
                int orderId = rs.getInt("order_id");
                String status = rs.getString("status");
                double price = rs.getDouble("total_price");
                ordersModel.addRow(new Object[]{orderId, status, price});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading orders.");
        }

        if (!hasOrders) {
            // إذا لم يكن هناك طلبات سابقة، نعرض رسالة
            JOptionPane.showMessageDialog(this, "You have no previous orders.");
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    
}
