/** One account. Only a salted hash of the password is stored, never the password. */
public class User {
    private final String username;
    private final String saltHex;
    private final String hashHex;
    private final Role role;

    public User(String username, String saltHex, String hashHex, Role role) {
        this.username = username;
        this.saltHex = saltHex;
        this.hashHex = hashHex;
        this.role = role;
    }
    public String getUsername() { return username; }
    public String getSaltHex() { return saltHex; }
    public String getHashHex() { return hashHex; }
    public Role getRole() { return role; }
}