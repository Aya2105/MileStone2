import java.util.ArrayList;

/** Order handling. Stock is checked before an order is accepted. */
public class OrderService {
    private final ArrayList<Order> orders = new ArrayList<>();
    private final StockService stock;

    public OrderService(StockService stock) {
        this.stock = stock;
        ArrayList<Order> saved = DataStore.loadOrders();
        if (saved != null) {            // a saved file exists: use it
            orders.addAll(saved);
            return;
        }
        // first run only: start with sample data and save it
        orders.add(new Order("ORD-1001", "Mona Hassan", "AM-101", 2, "PENDING"));
        orders.add(new Order("ORD-1002", "Karim Adel", "AM-103", 5, "PREPARING"));
        orders.add(new Order("ORD-1003", "Salma Nabil", "AM-102", 1, "PACKED"));
        orders.add(new Order("ORD-1004", "Youssef Samir", "AM-106", 10, "SHIPPED"));
        orders.add(new Order("ORD-1005", "Dina Fouad", "AM-104", 3, "CANCELLED"));
        save();
    }

    /** Writes all orders to orders.txt. */
    private void save() {
        DataStore.saveOrders(orders);
    }

    /** Recursive search by order ID (TOPIC: Recursion). Returns null if not found. */
    private Order findOrder(String id, int index) {
        if (index >= orders.size()) return null;
        if (orders.get(index).getId().equals(id)) return orders.get(index);
        return findOrder(id, index + 1);
    }

    private void printOrder(User user, Order o) {
        // Customer names are visible to the manager only (least privilege)
        String customer = AuthService.hasPermission(user, "VIEW_CUSTOMERS") ? o.getCustomerName() : "(hidden)";
        System.out.printf("%-10s %-8s %5d  %-10s %s%n", o.getId(), o.getPerfumeCode(), o.getBottleCount(), o.getStatus(), customer);
    }

    private void listOrders(User user) {
        if (!AuthService.hasPermission(user, "VIEW_ORDERS")) { System.out.println("Access denied."); return; }
        System.out.printf("%-10s %-8s %5s  %-10s %s%n", "Order ID", "Perfume", "Qty", "Status", "Customer");
        for (int i = 0; i < orders.size(); i++) printOrder(user, orders.get(i));
    }

    private void searchOrder(User user) {
        if (!AuthService.hasPermission(user, "VIEW_ORDERS")) { System.out.println("Access denied."); return; }
        Order o = findOrder(InputHelper.readOrderId("Order ID: "), 0);
        if (o == null) System.out.println("Order not found.");
        else printOrder(user, o);
    }

    /** Reads a status from the whitelist (TOPIC: Selection - switch with default). */
    private String readStatus(String prompt) {
        while (true) {
            String s = InputHelper.readText(prompt, 12).toUpperCase();
            switch (s) {
                case "PENDING":
                case "PREPARING":
                case "PACKED":
                case "SHIPPED":
                case "CANCELLED":
                    return s;
                default:
                    System.out.println("Invalid status. Use PENDING, PREPARING, PACKED, SHIPPED or CANCELLED.");
            }
        }
    }

    private void createOrder(User user) {
        if (!AuthService.hasPermission(user, "CREATE_ORDER")) { System.out.println("Access denied."); return; }
        String id = InputHelper.readOrderId("Order ID: ");
        if (findOrder(id, 0) != null) { System.out.println("Error: that order ID already exists."); return; }
        Perfume p = stock.findPerfume(InputHelper.readPerfumeCode("Perfume code: "), 0);
        if (p == null) { System.out.println("Perfume code not found."); return; }
        int qty = InputHelper.readInt("Bottle count: ", 1, InputHelper.MAX_QTY);
        if (qty > p.getBottles()) {
            System.out.println("Error: not enough bottles in stock (" + p.getBottles() + " available).");
            return;
        }
        String status = readStatus("Order status: ");
        if (status.equals("CANCELLED")) { System.out.println("A new order cannot start as CANCELLED."); return; }
        String customer = InputHelper.readText("Customer name: ", 40);
        orders.add(new Order(id, customer, p.getCode(), qty, status));
        p.changeCount("BOTTLE", -qty);
        save();
        stock.save();
        System.out.println("OK: order created and stock updated.");
    }

    private void updateStatus(User user) {
        if (!AuthService.hasPermission(user, "UPDATE_ORDER")) { System.out.println("Access denied."); return; }
        Order o = findOrder(InputHelper.readOrderId("Order ID: "), 0);
        if (o == null) { System.out.println("Order not found."); return; }
        if (o.getStatus().equals("SHIPPED") || o.getStatus().equals("CANCELLED")) {
            System.out.println("Error: this order is final and cannot be changed.");
            return;
        }
        String status = readStatus("New status: ");
        if (status.equals("CANCELLED")) {
            Perfume p = stock.findPerfume(o.getPerfumeCode(), 0);
            if (p != null) p.changeCount("BOTTLE", o.getBottleCount());   // return bottles to stock
        }
        o.setStatus(status);
        save();
        stock.save();
        System.out.println("OK: order updated.");
    }

    /** Menu for option 1 (TOPIC: Loops, switch). */
    public void menu(User user) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Orders ---\n1) List orders\n2) Search order\n3) Create order\n4) Update order status\n5) Back");
            switch (InputHelper.readLine("Enter choice: ")) {
                case "1": listOrders(user); break;
                case "2": searchOrder(user); break;
                case "3": createOrder(user); break;
                case "4": updateStatus(user); break;
                case "5": back = true; break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}