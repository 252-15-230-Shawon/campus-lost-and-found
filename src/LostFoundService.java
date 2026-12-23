import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class LostFoundService {
    private static final String FILE_NAME = "items.txt";
    private final List<Item> items = new ArrayList<>();
    private int nextId = 1;

    public LostFoundService() {
        loadFromFile();
    }

    public synchronized List<Item> getAllItems() {
        return new ArrayList<>(items);
    }

    public synchronized Item addItem(String title, String type, String location,
                                     String date, String contact, String description) {
        Item item = new Item(nextId++, title, type.toUpperCase(), location, date,
                contact, description, "OPEN");
        items.add(item);
        saveToFile();
        return item;
    }

    public synchronized boolean markClaimed(int id) {
        for (Item item : items) {
            if (item.getId() == id) {
                item.setStatus("CLAIMED");
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public synchronized boolean deleteItem(int id, User user) {
        if (!user.canDeleteItem()) return false;
        boolean removed = items.removeIf(i -> i.getId() == id);
        if (removed) saveToFile();
        return removed;
    }

    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Item item : items) {
                writer.write(item.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            addItem("Black Leather Wallet", "LOST", "DIU AB-4, 3rd Floor", "2026-12-23", "017XXXXXXXX", "Contains student ID card.");
            addItem("Wireless Earbuds Case", "FOUND", "Central Library, Desk 12", "2026-12-24", "018XXXXXXXX", "White charging case found near window.");
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Item item = Item.fromFileString(line);
                if (item != null) {
                    items.add(item);
                    if (item.getId() >= nextId) {
                        nextId = item.getId() + 1;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }
}