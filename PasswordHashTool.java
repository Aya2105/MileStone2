import java.security.SecureRandom;

/** Run once to make a salt and hash for a new password. Paste the two printed lines into AuthService. */
public class PasswordHashTool {
    public static void main(String[] args) {
        String password = InputHelper.readPassword("New password: ");
        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);
        StringBuilder salt = new StringBuilder();
        for (byte b : saltBytes) salt.append(String.format("%02x", b));
        System.out.println("SALT = \"" + salt + "\"");
        System.out.println("HASH = \"" + AuthService.hash(salt.toString(), password) + "\"");
    }
}