package edu.campus.lostfound;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class Main {
    private static final Path DATA_FILE = Path.of("items.txt");
    private final List<Item> items = new ArrayList<>();
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField itemName = new JTextField(16);
    private final JTextField category = new JTextField(16);
    private final JTextField location = new JTextField(16);
    private final JTextField contact = new JTextField(16);
    private final JTextField search = new JTextField(16);
    private final JComboBox<String> type = new JComboBox<>(new String[]{"Lost", "Found"});

    public Main() {
        loadItems();

        JFrame frame = new JFrame("Campus Lost and Found Portal");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 620);
        frame.setMinimumSize(new Dimension(760, 520));
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(new Color(245, 247, 251));
        frame.setLayout(new BorderLayout(12, 12));

        JLabel heading = new JLabel("CAMPUS LOST & FOUND", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(31, 55, 85));
        heading.setBorder(BorderFactory.createEmptyBorder(18, 10, 8, 10));
        frame.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Report a Lost or Found Item"),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        form.setBackground(Color.WHITE);
        addField(form, "Report type:", type);
        addField(form, "Item name:", itemName);
        addField(form, "Category:", category);
        addField(form, "Last seen / found location:", location);
        addField(form, "Contact details:", contact);

        JButton submit = new JButton("Submit Report");
        submit.addActionListener(e -> addItem());

        JPanel formPanel = new JPanel(new BorderLayout(8, 8));
        formPanel.setBackground(new Color(245, 247, 251));
        formPanel.add(form, BorderLayout.CENTER);
        JPanel submitPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        submitPanel.setBackground(new Color(245, 247, 251));
        submitPanel.add(submit);
        formPanel.add(submitPanel, BorderLayout.SOUTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createTitledBorder("Find an Item"));
        searchPanel.add(new JLabel("Search name, category or location:"));
        searchPanel.add(search);
        JButton find = new JButton("Search");
        find.addActionListener(e -> refreshTable(search.getText().trim()));
        searchPanel.add(find);
        JButton showAll = new JButton("Show All");
        showAll.addActionListener(e -> {
            search.setText("");
            refreshTable("");
        });
        searchPanel.add(showAll);

        model = new DefaultTableModel(
                new String[]{"ID", "Type", "Item", "Category", "Location", "Contact", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Lost and Found Records"));

        JButton returned = new JButton("Mark as Returned");
        returned.addActionListener(e -> markReturned());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(new Color(245, 247, 251));
        bottom.add(returned);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        center.setBackground(new Color(245, 247, 251));
        center.add(formPanel, BorderLayout.NORTH);
        JPanel records = new JPanel(new BorderLayout(8, 8));
        records.setBackground(new Color(245, 247, 251));
        records.add(searchPanel, BorderLayout.NORTH);
        records.add(tableScroll, BorderLayout.CENTER);
        center.add(records, BorderLayout.CENTER);

        frame.add(center, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        refreshTable("");
        frame.setVisible(true);
    }

    private void addField(JPanel panel, String label, JComponent field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private void addItem() {
        String name = itemName.getText().trim();
        String itemCategory = category.getText().trim();
        String place = location.getText().trim();
        String phone = contact.getText().trim();

        if (name.isEmpty() || itemCategory.isEmpty() || place.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please fill in all fields.");
            return;
        }

        int nextId = items.stream().mapToInt(record -> record.id).max().orElse(0) + 1;
        items.add(new Item(nextId, (String) type.getSelectedItem(), name,
                itemCategory, place, phone, "Open"));

        if (saveItems()) {
            itemName.setText("");
            category.setText("");
            location.setText("");
            contact.setText("");
            search.setText("");
            refreshTable("");
            JOptionPane.showMessageDialog(null, "Report submitted successfully!");
        }
    }

    private void refreshTable(String keyword) {
        model.setRowCount(0);
        String key = keyword.toLowerCase();
        for (Item record : items) {
            boolean matches = record.name.toLowerCase().contains(key)
                    || record.category.toLowerCase().contains(key)
                    || record.location.toLowerCase().contains(key);
            if (matches) {
                model.addRow(new Object[]{record.id, record.type, record.name,
                        record.category, record.location, record.contact, record.status});
            }
        }
    }

    private void markReturned() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(null, "Please select a record first.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        for (Item record : items) {
            if (record.id == id) {
                record.status = "Returned";
                break;
            }
        }

        if (saveItems()) {
            refreshTable(search.getText().trim());
            JOptionPane.showMessageDialog(null, "Item status updated.");
        }
    }

    private void loadItems() {
        if (!Files.exists(DATA_FILE)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] fields = line.split(",", -1);
                if (fields.length != 7) continue;
                items.add(new Item(Integer.parseInt(fields[0]),
                        decode(fields[1]), decode(fields[2]), decode(fields[3]),
                        decode(fields[4]), decode(fields[5]), decode(fields[6])));
            }
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, "Could not read saved records: " + ex.getMessage());
        }
    }

    private boolean saveItems() {
        List<String> lines = new ArrayList<>();
        for (Item record : items) {
            lines.add(record.id + "," + encode(record.type) + "," + encode(record.name)
                    + "," + encode(record.category) + "," + encode(record.location)
                    + "," + encode(record.contact) + "," + encode(record.status));
        }
        try {
            Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Could not save records: " + ex.getMessage());
            return false;
        }
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private static class Item {
        int id;
        String type;
        String name;
        String category;
        String location;
        String contact;
        String status;

        Item(int id, String type, String name, String category,
             String location, String contact, String status) {
            this.id = id;
            this.type = type;
            this.name = name;
            this.category = category;
            this.location = location;
            this.contact = contact;
            this.status = status;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
