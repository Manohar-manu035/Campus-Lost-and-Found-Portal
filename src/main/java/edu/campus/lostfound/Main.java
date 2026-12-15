package edu.campus.lostfound;

import javax.swing.*;
import java.awt.*;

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

    Item items[] = new Item[50];
    int count = 0;
    JTextArea area;

    Main() {
        setTitle("Campus Lost and Found Portal");
        setSize(650, 520);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 244, 248));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel header = new JPanel();
        header.setBackground(new Color(25, 55, 95));

        JLabel title = new JLabel("CAMPUS LOST AND FOUND PORTAL");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        header.add(title);
        add(header, BorderLayout.NORTH);

        area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Arial", Font.PLAIN, 15));
        area.setBackground(Color.WHITE);
        area.setMargin(new Insets(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createTitledBorder("Item Details"));
        add(scroll, BorderLayout.CENTER);

        JPanel panel = new JPanel(new GridLayout(2, 3, 10, 10));
        panel.setBackground(new Color(240, 244, 248));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 12, 12, 12));

        JButton lost = new JButton("Report Lost Item");
        JButton found = new JButton("Report Found Item");
        JButton display = new JButton("Display Items");
        JButton search = new JButton("Search Item");
        JButton update = new JButton("Mark as Returned");
        JButton match = new JButton("Match Items");

        JButton buttons[] = {lost, found, display, search, update, match};

        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setFont(new Font("Arial", Font.BOLD, 13));
            buttons[i].setBackground(new Color(45, 110, 170));
            buttons[i].setForeground(Color.WHITE);
            buttons[i].setFocusPainted(false);
            panel.add(buttons[i]);
        }

        add(panel, BorderLayout.SOUTH);

        lost.addActionListener(e -> addItem("Lost"));
        found.addActionListener(e -> addItem("Found"));
        display.addActionListener(e -> displayItems());
        search.addActionListener(e -> searchItem());
        update.addActionListener(e -> updateStatus());
        match.addActionListener(e -> matchItems());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void addItem(String type) {
        if (count == 50) {
            JOptionPane.showMessageDialog(this, "Storage is Full!");
            return;
        }

        String name = JOptionPane.showInputDialog("Enter Item Name:");
        if (name == null || name.trim().isEmpty())
            return;

        String location = JOptionPane.showInputDialog("Enter Location:");
        if (location == null || location.trim().isEmpty())
            return;

        items[count] = new Item(count + 1, name, type, location);
        count++;

        JOptionPane.showMessageDialog(this, "Item Added Successfully!");
    }

    void displayItems() {
        area.setText("");

        for (int i = 0; i < count; i++) {
            area.append("ID: " + items[i].id + "\n");
            area.append("Name: " + items[i].name + "\n");
            area.append("Type: " + items[i].type + "\n");
            area.append("Location: " + items[i].location + "\n");
            area.append("Status: " + items[i].status + "\n\n");
        }

        if (count == 0)
            area.setText("No Items Available");
    }

    void searchItem() {
        String name = JOptionPane.showInputDialog("Enter Item Name:");
        if (name == null)
            return;

        area.setText("");
        boolean found = false;

        for (int i = 0; i < count; i++) {
            if (items[i].name.equalsIgnoreCase(name.trim())) {
                area.append("ID: " + items[i].id + "\n");
                area.append("Name: " + items[i].name + "\n");
                area.append("Type: " + items[i].type + "\n");
                area.append("Location: " + items[i].location + "\n");
                area.append("Status: " + items[i].status + "\n\n");
                found = true;
            }
        }

        if (!found)
            area.setText("Item Not Found!");
    }


    void matchItems() {
        area.setText("Possible Matching Items:\n\n");
        boolean matchFound = false;

        for (int i = 0; i < count; i++) {
            for (int j = i + 1; j < count; j++) {

                String name1 = items[i].name.toLowerCase().trim();
                String name2 = items[j].name.toLowerCase().trim();

                boolean sameName = name1.contains(name2) || name2.contains(name1);
                boolean differentType = !items[i].type.equals(items[j].type);

                if (sameName && differentType) {

                    if (items[i].type.equals("Lost")) {
                        area.append("Lost Item ID: " + items[i].id + "\n");
                        area.append("Found Item ID: " + items[j].id + "\n");
                    } else {
                        area.append("Lost Item ID: " + items[j].id + "\n");
                        area.append("Found Item ID: " + items[i].id + "\n");
                    }

                    area.append("Item Name: " + items[i].name + " / " + items[j].name + "\n");
                    area.append("Lost Location: " + (items[i].type.equals("Lost") ? items[i].location : items[j].location) + "\n");
                    area.append("Found Location: " + (items[i].type.equals("Found") ? items[i].location : items[j].location) + "\n");
                    area.append("Please verify this possible match.\n\n");

                    matchFound = true;
                }
            }
        }

        if (!matchFound)
            area.setText("No Possible Matches Found!");
    }
    void updateStatus() {
        String input = JOptionPane.showInputDialog("Enter Item ID:");
        if (input == null)
            return;

        int id;

        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid ID!");
            return;
        }

        for (int i = 0; i < count; i++) {
            if (items[i].id == id) {
                items[i].status = "Returned";
                JOptionPane.showMessageDialog(this, "Status Updated!");
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "Item Not Found!");
    }

    public static void main(String args[]) {
        new Main();
    }
}
