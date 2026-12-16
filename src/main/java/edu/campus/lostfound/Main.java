package edu.campus.lostfound;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

class Item {
    int id;
    String name, type, location, status;

    Item(int id, String name, String type, String location) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.location = location;
        status = "Not Returned";
    }
}

public class Main extends JFrame {
    ArrayList<Item> items = new ArrayList<>();
    JTextArea area;

    Main() {
        setTitle("Campus Lost and Found System");
        setSize(600, 450);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("CAMPUS LOST AND FOUND SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        area = new JTextArea();
        area.setEditable(false);
        add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel panel = new JPanel(new GridLayout(2, 3, 8, 8));

        String names[] = {
            "Report Lost Item", "Report Found Item", "Display Items",
            "Search Item", "Mark as Returned", "Match Items"
        };

        JButton buttons[] = new JButton[6];

        for (int i = 0; i < buttons.length; i++) {
            buttons[i] = new JButton(names[i]);
            panel.add(buttons[i]);
        }

        add(panel, BorderLayout.SOUTH);

        buttons[0].addActionListener(e -> addItem("Lost"));
        buttons[1].addActionListener(e -> addItem("Found"));
        buttons[2].addActionListener(e -> displayItems());
        buttons[3].addActionListener(e -> searchItem());
        buttons[4].addActionListener(e -> updateStatus());
        buttons[5].addActionListener(e -> matchItems());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void addItem(String type) {
        String name = JOptionPane.showInputDialog("Enter item name:");
        if (name == null || name.trim().isEmpty())
            return;

        String location = JOptionPane.showInputDialog("Enter location:");
        if (location == null || location.trim().isEmpty())
            return;

        int id = items.size() + 1;
        items.add(new Item(id, name, type, location));
        JOptionPane.showMessageDialog(this, "Item added successfully!");
    }

    void displayItems() {
        area.setText("");

        for (Item item : items) {
            showItem(item);
        }

        if (items.isEmpty())
            area.setText("No items available.");
    }

    void searchItem() {
        String name = JOptionPane.showInputDialog("Enter item name:");
        if (name == null)
            return;

        area.setText("");
        boolean found = false;

        for (Item item : items) {
            if (item.name.equalsIgnoreCase(name.trim())) {
                showItem(item);
                found = true;
            }
        }

        if (!found)
            area.setText("Item not found.");
    }

    void matchItems() {
        area.setText("Possible Matching Items:\n\n");
        boolean found = false;

        for (int i = 0; i < items.size(); i++) {
            for (int j = i + 1; j < items.size(); j++) {
                Item a = items.get(i);
                Item b = items.get(j);

                if (!a.type.equals(b.type)
                        && a.name.equalsIgnoreCase(b.name)
                        && a.location.equalsIgnoreCase(b.location)) {
                    area.append("Lost Item ID: " + (a.type.equals("Lost") ? a.id : b.id) + "\n");
                    area.append("Found Item ID: " + (a.type.equals("Found") ? a.id : b.id) + "\n");
                    area.append("Item: " + a.name + "\n");
                    area.append("Location: " + a.location + "\n\n");
                    found = true;
                }
            }
        }

        if (!found)
            area.setText("No matching items found.");
    }

    void updateStatus() {
        String input = JOptionPane.showInputDialog("Enter item ID:");
        if (input == null)
            return;

        try {
            int id = Integer.parseInt(input);

            for (Item item : items) {
                if (item.id == id) {
                    item.status = "Returned";
                    JOptionPane.showMessageDialog(this, "Item marked as returned.");
                    return;
                }
            }

            JOptionPane.showMessageDialog(this, "Item not found.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid ID.");
        }
    }

    void showItem(Item item) {
        area.append("ID: " + item.id + "\n");
        area.append("Name: " + item.name + "\n");
        area.append("Type: " + item.type + "\n");
        area.append("Location: " + item.location + "\n");
        area.append("Status: " + item.status + "\n\n");
    }

    public static void main(String[] args) {
        new Main();
    }
}
