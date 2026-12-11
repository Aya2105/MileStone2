/** Amazonia Perfumes Management System - Milestone 2 (console application). */
public class Main {
    public static void main(String[] args) {
        AuthService auth = new AuthService();
        StockService stock = new StockService();
        OrderService orders = new OrderService(stock);
        boolean running = true;

        // TOPIC: Loops - main menu loop
        while (running) {
            User user = auth.getCurrentUser();
            System.out.println("\n=== AMAZONIA PERFUMES ===");
            System.out.println(user == null ? "Not logged in" : "Logged in: " + user.getUsername() + " (" + user.getRole() + ")");
            System.out.println("1) View & update orders\n2) Manage bottles & stock\n3) Login / Logout\n4) Exit");
            try {
                switch (InputHelper.readLine("Enter choice: ")) {
                    case "1":
                        if (user == null) { System.out.println("Please log in first."); auth.login(); }
                        else orders.menu(user);
                        break;
                    case "2":
                        if (user == null) { System.out.println("Please log in first."); auth.login(); }
                        else stock.menu(user);
                        break;
                    case "3":
                        if (user == null) auth.login();
                        else { auth.logout(); System.out.println("Logged out."); }
                        break;
                    case "4":
                        running = false;
                        System.out.println("Goodbye.");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Something went wrong. Please try again.");   // safe message, no details
            }
        }
    }
}