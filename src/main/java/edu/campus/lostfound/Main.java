package edu.campus.lostfound;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Main {
    private static final String DB_URL = "jdbc:sqlite:campus_lost_found.db";
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField item = new JTextField(15);
    private final JTextField category = new JTextField(15);
    private final JTextField location = new JTextField(15);
    private final JTextField contact = new JTextField(15);
    private final JTextField search = new JTextField(15);
    private final JComboBox<String> type = new JComboBox<>(new String[]{"Lost", "Found"});

    public Main() {
        createTable();
        JFrame frame = new JFrame("Campus Lost and Found Portal");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(850, 550);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("Campus Lost and Found Portal", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 23));
        frame.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Report an Item"));
        form.add(new JLabel("Report type:")); form.add(type);
        form.add(new JLabel("Item name:")); form.add(item);
        form.add(new JLabel("Category:")); form.add(category);
        form.add(new JLabel("Location:")); form.add(location);
        form.add(new JLabel("Contact details:")); form.add(contact);
        JButton submit = new JButton("Submit Report");
        submit.addActionListener(e -> addItem());
        form.add(new JLabel()); form.add(submit);

        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search by item/category/location:"));
        searchPanel.add(search);
        JButton find = new JButton("Search");
        find.addActionListener(e -> loadItems(search.getText().trim()));
        searchPanel.add(find);
        JButton all = new JButton("Show All");
        all.addActionListener(e -> { search.setText(""); loadItems(""); });
        searchPanel.add(all);

        model = new DefaultTableModel(
                new String[]{"ID", "Type", "Item", "Category", "Location", "Contact", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Reported Items"));

        JButton returned = new JButton("Mark Selected as Returned");
        returned.addActionListener(e -> markReturned());
        JPanel bottom = new JPanel();
        bottom.add(returned);

        JPanel center = new JPanel(new BorderLayout(6, 6));
        center.add(form, BorderLayout.NORTH);
        center.add(searchPanel, BorderLayout.CENTER);
        center.add(scroll, BorderLayout.SOUTH);
        frame.add(center, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);

        loadItems("");
        frame.setVisible(true);
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "type TEXT NOT NULL, item_name TEXT NOT NULL, " +
                "category TEXT NOT NULL, location TEXT NOT NULL, " +
                "contact TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'Open')";
        try (Connection con = DriverManager.getConnection(DB_URL);
             Statement st = con.createStatement()) {
            st.execute(sql);
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void addItem() {
        String itemName = item.getText().trim();
        String cat = category.getText().trim();
        String place = location.getText().trim();
        String phone = contact.getText().trim();
        if (itemName.isEmpty() || cat.isEmpty() || place.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please fill in all fields.");
            return;
        }
        String sql = "INSERT INTO items(type,item_name,category,location,contact) VALUES(?,?,?,?,?)";
        try (Connection con = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, (String) type.getSelectedItem());
            ps.setString(2, itemName);
            ps.setString(3, cat);
            ps.setString(4, place);
            ps.setString(5, phone);
            ps.executeUpdate();
            item.setText(""); category.setText(""); location.setText(""); contact.setText("");
            loadItems("");
            JOptionPane.showMessageDialog(null, "Report submitted successfully.");
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void loadItems(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT * FROM items WHERE item_name LIKE ? OR category LIKE ? OR location LIKE ? ORDER BY id DESC";
        try (Connection con = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = con.prepareStatement(sql)) {
            String key = "%" + keyword + "%";
            ps.setString(1, key); ps.setString(2, key); ps.setString(3, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{rs.getInt("id"), rs.getString("type"),
                            rs.getString("item_name"), rs.getString("category"),
                            rs.getString("location"), rs.getString("contact"),
                            rs.getString("status")});
                }
            }
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void markReturned() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Select an item first.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        try (Connection con = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = con.prepareStatement("UPDATE items SET status='Returned' WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadItems(search.getText().trim());
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}