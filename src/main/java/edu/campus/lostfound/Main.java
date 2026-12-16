package edu.campus.lostfound;

import javax.swing.*;
import java.awt.*;

// Interface
interface ItemOperations {
    void displayItems();
    void matchItems();
}

// Class
class Item {
    // Encapsulation: private data members
    private int id;
    private String name, type, location, status;

    // Constructor
    Item(int id, String name, String type, String location) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.location = location;
        status = "Not Returned";
    }

    // Getter methods
    int getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getType() {
        return type;
    }

    String getLocation() {
        return location;
    }

    String getStatus() {
        return status;
    }

    void setStatus(String status) {
        this.status = status;
    }

    // Method overriding
    public String toString() {
        return "ID: " + id + "\nName: " + name + "\nType: " + type
                + "\nLocation: " + location + "\nStatus: " + status + "\n\n";
    }
}

// Inheritance and interface implementation
public class Main extends JFrame implements ItemOperations {

    // Array
    Item items[] = new Item[50];
    int count = 0;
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

        JButton lost = new JButton("Report Lost Item");
        JButton found = new JButton("Report Found Item");
        JButton display = new JButton("Display Items");
        JButton search = new JButton("Search Item");
        JButton update = new JButton("Mark as Returned");
        JButton match = new JButton("Match Items");

        panel.add(lost);
        panel.add(found);
        panel.add(display);
        panel.add(search);
        panel.add(update);
        panel.add(match);
        add(panel, BorderLayout.SOUTH);

        lost.addActionListener(e -> addItem());
        found.addActionListener(e -> addItem("Found"));
        display.addActionListener(e -> displayItems());
        search.addActionListener(e -> searchItem());
        update.addActionListener(e -> updateStatus());
        match.addActionListener(e -> matchItems());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Method overloading: no-argument method
    void addItem() {
        addItem("Lost");
    }

    // Method overloading: method with an argument
    void addItem(String type) {
        if (count == items.length) {
            JOptionPane.showMessageDialog(this, "Storage is full.");
            return;
        }

        String name = JOptionPane.showInputDialog("Enter item name:");
        if (name == null || name.trim().isEmpty())
            return;

        String location = JOptionPane.showInputDialog("Enter location:");
        if (location == null || location.trim().isEmpty())
            return;

        items[count] = new Item(count + 1, name, type, location);
        count++;
        JOptionPane.showMessageDialog(this, "Item added successfully.");
    }

    // Interface method
    public void displayItems() {
        area.setText("");

        for (int i = 0; i < count; i++) {
            area.append(items[i].toString());
        }

        if (count == 0)
            area.setText("No items available.");
    }

    void searchItem() {
        String name = JOptionPane.showInputDialog("Enter item name:");
        if (name == null)
            return;

        area.setText("");
        boolean found = false;

        for (int i = 0; i < count; i++) {
            if (items[i].getName().equalsIgnoreCase(name.trim())) {
                area.append(items[i].toString());
                found = true;
            }
        }

        if (!found)
            area.setText("Item not found.");
    }

    // Interface method
    public void matchItems() {
        area.setText("Possible Matching Items:\n\n");
        boolean found = false;

        for (int i = 0; i < count; i++) {
            for (int j = i + 1; j < count; j++) {
                Item a = items[i];
                Item b = items[j];

                if (!a.getType().equals(b.getType())
                        && a.getName().equalsIgnoreCase(b.getName())
                        && a.getLocation().equalsIgnoreCase(b.getLocation())) {
                    area.append("Lost Item ID: " + (a.getType().equals("Lost") ? a.getId() : b.getId()) + "\n");
                    area.append("Found Item ID: " + (a.getType().equals("Found") ? a.getId() : b.getId()) + "\n");
                    area.append("Item: " + a.getName() + "\n");
                    area.append("Location: " + a.getLocation() + "\n\n");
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

            for (int i = 0; i < count; i++) {
                if (items[i].getId() == id) {
                    items[i].setStatus("Returned");
                    JOptionPane.showMessageDialog(this, "Item marked as returned.");
                    return;
                }
            }

            JOptionPane.showMessageDialog(this, "Item not found.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid ID.");
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}
