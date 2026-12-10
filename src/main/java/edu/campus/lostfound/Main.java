package edu.campus.lostfound;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LostFoundPortal portal = new LostFoundPortal();
        portal.start();
    }
}

class LostFoundPortal {
    private Scanner input = new Scanner(System.in);
    private Item[] items = new Item[100];
    private int itemCount = 0;

    public void start() {
        int choice;

        do {
            System.out.println("\n====================================");
            System.out.println("     CAMPUS LOST AND FOUND PORTAL");
            System.out.println("====================================");
            System.out.println("1. Report a lost item");
            System.out.println("2. Report a found item");
            System.out.println("3. View all reports");
            System.out.println("4. Search for an item");
            System.out.println("5. Mark an item as returned");
            System.out.println("6. Exit");

            choice = readNumber("Enter your choice: ");

            switch (choice) {
                case 1:
                    reportItem("Lost");
                    break;
                case 2:
                    reportItem("Found");
                    break;
                case 3:
                    viewItems();
                    break;
                case 4:
                    searchItem();
                    break;
                case 5:
                    markAsReturned();
                    break;
                case 6:
                    System.out.println("Thank you for using the portal.");
                    break;
                default:
                    System.out.println("Invalid choice. Please select 1 to 6.");
            }
        } while (choice != 6);
    }

    private void reportItem(String type) {
        if (itemCount == items.length) {
            System.out.println("The report list is full.");
            return;
        }

        System.out.print("Enter item name: ");
        String name = input.nextLine();
        System.out.print("Enter category: ");
        String category = input.nextLine();
        System.out.print("Enter location: ");
        String location = input.nextLine();
        System.out.print("Enter contact details: ");
        String contact = input.nextLine();

        int id = itemCount + 1;

        if (type.equals("Lost")) {
            items[itemCount] = new LostItem(id, name, category, location, contact);
        } else {
            items[itemCount] = new FoundItem(id, name, category, location, contact);
        }

        itemCount++;
        System.out.println("Report added successfully. Your report ID is: " + id);
    }

    private void viewItems() {
        if (itemCount == 0) {
            System.out.println("No reports are available.");
            return;
        }

        System.out.println("\n----------- ALL REPORTS -----------");
        for (int i = 0; i < itemCount; i++) {
            items[i].displayDetails();
        }
    }

    private void searchItem() {
        if (itemCount == 0) {
            System.out.println("There are no reports to search.");
            return;
        }

        System.out.print("Enter item name to search: ");
        String searchName = input.nextLine();
        boolean found = false;

        for (int i = 0; i < itemCount; i++) {
            if (items[i].getName().toLowerCase().contains(searchName.toLowerCase())) {
                items[i].displayDetails();
                found = true;
            }
        }

        if (found == false) {
            System.out.println("No matching item found.");
        }
    }

    private void markAsReturned() {
        if (itemCount == 0) {
            System.out.println("There are no reports to update.");
            return;
        }

        int searchId = readNumber("Enter the report ID: ");
        boolean found = false;

        for (int i = 0; i < itemCount; i++) {
            if (items[i].getId() == searchId) {
                items[i].markReturned();
                System.out.println("Report status updated successfully.");
                found = true;
                break;
            }
        }

        if (found == false) {
            System.out.println("Report ID not found.");
        }
    }

    private int readNumber(String message) {
        int number = 0;
        boolean valid = false;

        while (valid == false) {
            System.out.print(message);
            String value = input.nextLine();

            try {
                number = Integer.parseInt(value);
                valid = true;
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }
        return number;
    }
}

class Item {
    private int id;
    private String name;
    private String category;
    private String location;
    private String contact;
    private String status;

    public Item(int id, String name, String category, String location, String contact) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.location = location;
        this.contact = contact;
        this.status = "Open";
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return "Item";
    }

    public void markReturned() {
        status = "Returned";
    }

    public void displayDetails() {
        System.out.println("\nReport ID : " + id);
        System.out.println("Type      : " + getType());
        System.out.println("Item      : " + name);
        System.out.println("Category  : " + category);
        System.out.println("Location  : " + location);
        System.out.println("Contact   : " + contact);
        System.out.println("Status    : " + status);
        System.out.println("-----------------------------------");
    }
}

class LostItem extends Item {
    public LostItem(int id, String name, String category, String location, String contact) {
        super(id, name, category, location, contact);
    }

    @Override
    public String getType() {
        return "Lost";
    }
}

class FoundItem extends Item {
    public FoundItem(int id, String name, String category, String location, String contact) {
        super(id, name, category, location, contact);
    }

    @Override
    public String getType() {
        return "Found";
    }
}