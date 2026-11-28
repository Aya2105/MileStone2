import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;

/** Secure login: salted SHA-256 hashes, lockout after 3 failures for 5 minutes, session. */
public class AuthService {
    // TOPIC: Variables - constants
    private static final int MAX_FAILS = 3;
    private static final long LOCK_MS = 5L * 60L * 1000L;
    private static final String MANAGER_SALT = "5c8233319764fa44f9396ccb2efaaa6a";
    private static final String MANAGER_HASH = "3915fa7cdf5b1a05011794f62d53c7accd966c033d2c6b99f6dd845b0e639d12";
    private static final String WEB_SALT = "e7d2edbeb3b8ee0ee839da72615e6746";
    private static final String WEB_HASH = "dc6b975ea4eb46f736fbc9c9a9ff226643390e9f7dba02120ba09e863cc6ba5f";
    private static final String DUMMY_SALT = "0f0f0f0f0f0f0f0f0f0f0f0f0f0f0f0f";

    private final ArrayList<User> users = new ArrayList<>();
    private final HashMap<String, Integer> failCounts = new HashMap<>();
    private final HashMap<String, Long> lockedUntil = new HashMap<>();
    private User currentUser = null;

    public AuthService() {
        users.add(new User("manager", MANAGER_SALT, hash(MANAGER_SALT, "Test123!"), Role.MANAGER));
        users.add(new User("webadmin", WEB_SALT, WEB_HASH, Role.WEB_ADMIN));
    }

    public User getCurrentUser() { return currentUser; }
    public void logout() { currentUser = null; }

    /** Salted, repeated SHA-256 (TOPIC: Secure login). */
    public static String hash(String saltHex, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] cur = md.digest((saltHex + password).getBytes(StandardCharsets.UTF_8));
            for (int i = 0; i < 10000; i++) cur = md.digest(cur);
            StringBuilder sb = new StringBuilder();
            for (byte b : cur) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Hashing unavailable");
        }
    }

    /** Recursive check that a username uses only allowed characters (TOPIC: Recursion). */
    private static boolean validChars(String s, int index) {
        if (index == s.length()) return true;
        char c = s.charAt(index);
        boolean ok = Character.isLetterOrDigit(c) || c == '_' || c == '.';
        return ok && validChars(s, index + 1);
    }

    private User findUser(String name) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equals(name)) return users.get(i);
        }
        return null;
    }

    /** Runs the login dialogue. Returns the user on success, null otherwise. */
    public User login() {
        String raw = InputHelper.readLine("Username: ");
        boolean validName = !raw.isEmpty() && raw.length() <= 30 && validChars(raw, 0);
        String key = validName ? raw.toLowerCase() : "?invalid";
        long now = System.currentTimeMillis();

        Long until = lockedUntil.get(key);
        if (until != null) {
            if (now < until) {
                long secs = (until - now + 999) / 1000;
                System.out.println("Too many failed attempts. Try again in " + (secs / 60) + " min " + (secs % 60) + " sec.");
                return null;
            }
            lockedUntil.remove(key);
            failCounts.remove(key);
        }

        String password = InputHelper.readPassword("Password: ");
        User found = validName ? findUser(key) : null;
        String salt = (found != null) ? found.getSaltHex() : DUMMY_SALT;
        String computed = hash(salt, password);
        boolean ok = found != null && MessageDigest.isEqual(
                computed.getBytes(StandardCharsets.UTF_8), found.getHashHex().getBytes(StandardCharsets.UTF_8));

        if (ok) {
            failCounts.remove(key);
            currentUser = found;
            System.out.println("Login successful. Welcome, " + found.getUsername() + " (" + found.getRole() + ").");
            return found;
        }

        System.out.println("Incorrect username or password.");
        int count = failCounts.getOrDefault(key, 0) + 1;
        if (count >= MAX_FAILS) {
            lockedUntil.put(key, now + LOCK_MS);
            failCounts.remove(key);
            System.out.println("Too many failed attempts. Login is locked for 5 minutes.");
        } else {
            failCounts.put(key, count);
        }
        return null;
    }

    /** Central permission check (TOPIC: Selection - switch). Least privilege by role. */
    public static boolean hasPermission(User user, String action) {
        if (user == null) return false;
        switch (action) {
            case "VIEW_ORDERS":
            case "VIEW_STOCK":
                return true;
            case "CREATE_ORDER":
            case "UPDATE_ORDER":
            case "ADD_STOCK":
            case "REMOVE_STOCK":
            case "VIEW_CUSTOMERS":
                return user.getRole() == Role.MANAGER;
            default:
                return false;
        }
    }
}