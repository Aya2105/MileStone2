import java.util.ArrayList;

/** Perfume catalog and stock handling. */
public class StockService {
    private static final int MAX_STOCK = 1000000;
    private final ArrayList<Perfume> perfumes = new ArrayList<>();

    public StockService() {
        ArrayList<Perfume> saved = DataStore.loadPerfumes();
        if (saved != null) {            // a saved file exists: use it
            perfumes.addAll(saved);
            return;
        }
        // first run only: start with sample data and save it
        perfumes.add(new Perfume("AM-101", "Amazonia Oud", "Oud", 40, 60, 80));
        perfumes.add(new Perfume("AM-102", "Amazonia Amber", "Amber", 30, 50, 70));
        perfumes.add(new Perfume("AM-103", "Amazonia Rose", "Rose", 55, 70, 90));
        perfumes.add(new Perfume("AM-104", "Amazonia Vanilla", "Vanilla", 20, 30, 40));
        perfumes.add(new Perfume("AM-105", "Amazonia Musk", "Musk", 15, 25, 35));
        perfumes.add(new Perfume("AM-106", "Amazonia Citrus", "Citrus", 60, 80, 100));
        save();
    }

    /** Writes the current stock to perfumes.txt. */
    public void save() {
        DataStore.savePerfumes(perfumes);
    }

    /** Recursive search by code (TOPIC: Recursion). Returns null if not found. */
    public Perfume findPerfume(String code, int index) {
        if (index >= perfumes.size()) return null;
        if (perfumes.get(index).getCode().equals(code)) return perfumes.get(index);
        return findPerfume(code, index + 1);
    }

    /** Recursive total of all bottles in stock (TOPIC: Recursion). */
    public int totalBottles(int index) {
        if (index >= perfumes.size()) return 0;
        return perfumes.get(index).getBottles() + totalBottles(index + 1);
    }

    /** Prints the stock report. Allowed for both roles (no confidential data). */
    public void printReport(User user) {
        if (!AuthService.hasPermission(user, "VIEW_STOCK")) { System.out.println("Access denied."); return; }
        System.out.printf("%-8s %-18s %-9s %8s %10s %8s%n", "Code", "Name", "Fragrance", "Bottles", "Packaging", "Sprays");
        for (int i = 0; i < perfumes.size(); i++) {
            Perfume p = perfumes.get(i);
            System.out.printf("%-8s %-18s %-9s %8d %10d %8d%n", p.getCode(), p.getName(), p.getFragrance(),
                    p.getCount("BOTTLE"), p.getCount("PACKAGING"), p.getCount("SPRAY"));
        }
        System.out.println("Total bottles in stock: " + totalBottles(0));
    }

    /** Reads BOTTLE, PACKAGING or SPRAY (TOPIC: Selection - switch with default). */
    private String readItemType() {
        while (true) {
            String t = InputHelper.readText("Item type (BOTTLE / PACKAGING / SPRAY): ", 10).toUpperCase();
            switch (t) {
                case "BOTTLE":
                case "PACKAGING":
                case "SPRAY":
                    return t;
                default:
                    System.out.println("Invalid item type. Please try again.");
            }
        }
    }

    /** Adds (add=true) or removes stock. Manager only. */
    public void changeStock(User user, boolean add) {
        String action = add ? "ADD_STOCK" : "REMOVE_STOCK";
        if (!AuthService.hasPermission(user, action)) { System.out.println("Access denied."); return; }
        Perfume p = null;
        while (p == null) {
            String code = InputHelper.readPerfumeCode("Perfume code: ");
            p = findPerfume(code, 0);
            if (p == null) System.out.println("Perfume code not found.");
        }
        String type = readItemType();
        String verb = add ? "add" : "remove";
        String label = type.equals("BOTTLE") ? "Bottles" : "Quantity";
        int qty = InputHelper.readInt(label + " to " + verb + ": ", 1, InputHelper.MAX_QTY);
        int current = p.getCount(type);
        if (add && current + qty > MAX_STOCK) { System.out.println("Error: stock limit exceeded."); return; }
        if (!add && qty > current) { System.out.println("Error: not enough stock to remove."); return; }
        p.changeCount(type, add ? qty : -qty);
        save();
        System.out.println("OK: stock updated.");
    }

    /** Menu for option 2 (TOPIC: Loops, switch). */
    public void menu(User user) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Stock ---\n1) Stock report\n2) Add stock\n3) Remove stock\n4) Back");
            switch (InputHelper.readLine("Enter choice: ")) {
                case "1": printReport(user); break;
                case "2": changeStock(user, true); break;
                case "3": changeStock(user, false); break;
                case "4": back = true; break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}