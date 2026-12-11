import java.util.Scanner;

/** All keyboard input lives here. Every read re-asks until the value is valid. */
public class InputHelper {
    // TOPIC: Scanner - one shared Scanner for the whole program
    private static final Scanner SC = new Scanner(System.in);
    public static final int MAX_QTY = 100000;

    /** Reads one trimmed line. Ends the program cleanly if input is closed. */
    public static String readLine(String prompt) {
        System.out.print(prompt);
        if (!SC.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Goodbye.");
            System.exit(0);
        }
        return SC.nextLine().trim();
    }

    /** True if the text contains control characters (TOPIC: Loops, Security). */
    public static boolean hasControlChars(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isISOControl(s.charAt(i))) return true;
        }
        return false;
    }

    /** Reads non-blank text up to maxLen characters (TOPIC: Input validation). */
    public static String readText(String prompt, int maxLen) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) {
                System.out.println("Input cannot be blank.");
            } else if (s.length() > maxLen) {
                System.out.println("Input is too long (max " + maxLen + " characters).");
            } else if (hasControlChars(s)) {
                System.out.println("Input contains invalid characters.");
            } else {
                return s;
            }
        }
    }

    /** Reads a whole number between min and max. Letters, decimals and negatives are rejected. */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String s = readLine(prompt);
            if (!s.matches("[0-9]{1,9}")) {
                System.out.println("Enter a whole number (no letters, decimals or negatives).");
                continue;
            }
            int value = Integer.parseInt(s);
            if (value < min || value > max) {
                System.out.println("Number must be between " + min + " and " + max + ".");
            } else {
                return value;
            }
        }
    }

    /** Reads a perfume code in the format AM-### (example AM-102). */
    public static String readPerfumeCode(String prompt) {
        while (true) {
            String s = readText(prompt, 10).toUpperCase();
            if (s.matches("[A-Z]{2}-[0-9]{3}")) return s;
            System.out.println("Invalid code format. Use AM-### (example AM-102).");
        }
    }

    /** Reads an order ID: letters, digits and hyphens, up to 12 characters. */
    public static String readOrderId(String prompt) {
        while (true) {
            String s = readText(prompt, 12).toUpperCase();
            if (s.matches("[A-Z0-9][A-Z0-9-]*")) return s;
            System.out.println("Order ID may only use letters, digits and hyphens.");
        }
    }

    /** Reads a password without echo when a real console exists, otherwise via Scanner. */
    public static String readPassword(String prompt) {
        java.io.Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword(prompt);
            if (chars == null) System.exit(0);
            String pw = new String(chars);
            java.util.Arrays.fill(chars, ' ');
            return pw;
        }
        return readLine(prompt);
    }
}