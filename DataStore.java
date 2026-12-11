import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Saves orders and stock to text files so nothing is lost when the program closes. */
public class DataStore {
    private static final Path ORDERS_FILE = Paths.get("orders.txt");
    private static final Path PERFUMES_FILE = Paths.get("perfumes.txt");
    // A tab separates the fields. InputHelper rejects tabs in typed text, so a value can never break a line.
    private static final String SEP = "\t";

    public static void saveOrders(ArrayList<Order> orders) {
        ArrayList<String> lines = new ArrayList<>();
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            lines.add(o.getId() + SEP + o.getCustomerName() + SEP + o.getPerfumeCode() + SEP
                    + o.getBottleCount() + SEP + o.getStatus());
        }
        write(ORDERS_FILE, lines);
    }

    public static void savePerfumes(ArrayList<Perfume> perfumes) {
        ArrayList<String> lines = new ArrayList<>();
        for (int i = 0; i < perfumes.size(); i++) {
            Perfume p = perfumes.get(i);
            lines.add(p.getCode() + SEP + p.getName() + SEP + p.getFragrance() + SEP + p.getCount("BOTTLE")
                    + SEP + p.getCount("PACKAGING") + SEP + p.getCount("SPRAY"));
        }
        write(PERFUMES_FILE, lines);
    }

    /** Returns the saved orders, or null if there is no saved file yet. */
    public static ArrayList<Order> loadOrders() {
        ArrayList<String[]> rows = read(ORDERS_FILE, 5);
        if (rows == null) return null;
        ArrayList<Order> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            String[] f = rows.get(i);
            try {
                result.add(new Order(f[0], f[1], f[2], Integer.parseInt(f[3]), f[4]));
            } catch (NumberFormatException e) {
                System.out.println("Warning: skipped a damaged order line in " + ORDERS_FILE);
            }
        }
        return result;
    }

    /** Returns the saved perfumes, or null if there is no saved file yet. */
    public static ArrayList<Perfume> loadPerfumes() {
        ArrayList<String[]> rows = read(PERFUMES_FILE, 6);
        if (rows == null) return null;
        ArrayList<Perfume> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            String[] f = rows.get(i);
            try {
                result.add(new Perfume(f[0], f[1], f[2], Integer.parseInt(f[3]),
                        Integer.parseInt(f[4]), Integer.parseInt(f[5])));
            } catch (NumberFormatException e) {
                System.out.println("Warning: skipped a damaged perfume line in " + PERFUMES_FILE);
            }
        }
        return result;
    }

    /** Writes to a temporary file first, then replaces the real file, so a crash mid-save cannot wipe it. */
    private static void write(Path file, List<String> lines) {
        Path temp = Paths.get(file.toString() + ".tmp");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.out.println("Warning: could not save " + file + ". The last change is only in memory.");
        }
    }

    /** Reads the file into rows of fields. Returns null if the file does not exist. */
    private static ArrayList<String[]> read(Path file, int fieldCount) {
        if (!Files.exists(file)) return null;
        ArrayList<String[]> rows = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).isEmpty()) continue;
                String[] fields = lines.get(i).split(SEP, -1);
                if (fields.length == fieldCount) rows.add(fields);
                else System.out.println("Warning: skipped a damaged line in " + file);
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read " + file + ".");
        }
        return rows;
    }
}