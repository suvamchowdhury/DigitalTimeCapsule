import java.io.*;
import java.util.ArrayList;

public class CapsuleManager {

    public static ArrayList<Capsule> capsules = new ArrayList<>();

    static {
        loadCapsules();
    }

    public static synchronized void saveCapsules() {
        try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream("capsules.dat"))) {
            out.writeObject(capsules);
        } catch (Exception e) {
            System.err.println("Save Error in CapsuleManager: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static synchronized void loadCapsules() {
        File f = new File("capsules.dat");
        if (f.exists()) {
            try (ObjectInputStream in =
                         new ObjectInputStream(new FileInputStream(f))) {
                capsules = (ArrayList<Capsule>) in.readObject();
                // Safe checks for arrays in migrated models
                for (Capsule c : capsules) {
                    if (c.imagePaths == null) {
                        c.imagePaths = new ArrayList<>();
                        if (c.imagePath != null && !c.imagePath.isEmpty()) {
                            c.imagePaths.add(c.imagePath);
                        }
                    }
                    if (c.attachmentPaths == null) c.attachmentPaths = new ArrayList<>();
                    if (c.sharedWith == null) c.sharedWith = new ArrayList<>();
                    if (c.goals == null) c.goals = new ArrayList<>();
                    if (c.goalCompletions == null) c.goalCompletions = new ArrayList<>();
                    if (c.contributingFriends == null) c.contributingFriends = new ArrayList<>();
                    if (c.coMessages == null) c.coMessages = new ArrayList<>();
                }
            } catch (Exception e) {
                System.err.println("Deserialization mismatch or error in capsules.dat, resetting: " + e.getMessage());
                capsules = new ArrayList<>();
                saveCapsules();
            }
        } else {
            capsules = new ArrayList<>();
        }
    }

    public static ArrayList<Capsule> getUserCapsules(String user) {
        ArrayList<Capsule> list = new ArrayList<>();
        for (Capsule c : capsules) {
            if (c.username.equals(user)) {
                list.add(c);
            }
        }
        return list;
    }

    public static ArrayList<Capsule> getSharedCapsules(String user) {
        ArrayList<Capsule> list = new ArrayList<>();
        for (Capsule c : capsules) {
            if (c.sharedWith != null && c.sharedWith.contains(user)) {
                list.add(c);
            }
        }
        return list;
    }

    public static void deleteCapsule(Capsule c) {
        capsules.remove(c);
        saveCapsules();
    }
}