import java.io.*;
import java.util.ArrayList;

public class UserManager {
    private static final String DATA_FILE = "users.dat";
    private static final String LEGACY_FILE = "users.txt";
    public static ArrayList<User> users = new ArrayList<>();

    static {
        loadUsers();
    }

    public static synchronized void saveUsers() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(users);
        } catch (Exception e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static synchronized void loadUsers() {
        File datFile = new File(DATA_FILE);
        if (datFile.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(datFile))) {
                users = (ArrayList<User>) in.readObject();
                // Ensure default admin exists
                ensureAdminExists();
                return;
            } catch (Exception e) {
                System.err.println("Error reading users.dat, resetting: " + e.getMessage());
                users = new ArrayList<>();
            }
        }
        
        // If dat file does not exist, check legacy users.txt
        users = new ArrayList<>();
        migrateLegacyUsers();
        ensureAdminExists();
        saveUsers();
    }

    private static void ensureAdminExists() {
        if (getUser("admin") == null) {
            User admin = new User("admin", "admin", "admin@capsule.com");
            admin.isVerified = true;
            users.add(admin);
        }
    }

    private static void migrateLegacyUsers() {
        File txtFile = new File(LEGACY_FILE);
        if (txtFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(txtFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] data = line.split(",");
                    if (data.length >= 2) {
                        String username = data[0].trim();
                        String password = data[1].trim();
                        if (getUser(username) == null && !username.isEmpty()) {
                            User u = new User(username, password, username + "@example.com");
                            u.isVerified = true; // Auto-verify legacy users
                            users.add(u);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Legacy migration error: " + e.getMessage());
            }
        }
    }

    public static User getUser(String username) {
        for (User u : users) {
            if (u.username.equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public static User registerUser(String username, String password, String email) {
        if (username == null || username.trim().isEmpty()) return null;
        if (getUser(username) != null) return null;
        
        User newUser = new User(username.trim(), password, email.trim());
        // Generate a 6-digit verification code
        int code = (int)(Math.random() * 900000) + 100000;
        newUser.verificationCode = String.valueOf(code);
        
        users.add(newUser);
        saveUsers();
        return newUser;
    }

    public static User authenticateUser(String username, String password) {
        User u = getUser(username);
        if (u != null && u.password.equals(password)) {
            return u;
        }
        return null;
    }

    public static void deleteUser(String username) {
        User u = getUser(username);
        if (u != null) {
            users.remove(u);
            saveUsers();
        }
    }
}
