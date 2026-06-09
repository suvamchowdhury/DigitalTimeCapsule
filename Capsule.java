import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

public class Capsule implements Serializable {
    private static final long serialVersionUID = -7194849152548459464L;

    public String username;
    public String title;
    public String category;
    public String message; // Encrypted text
    public String unlockDate;
    public String imagePath; // Legacy, keep for backward compatibility or single image
    public ArrayList<String> imagePaths; // New support for multiple images
    public String videoPath;
    public String voicePath;
    public ArrayList<String> attachmentPaths;
    public String email;
    public boolean isBookmarked;
    public boolean isDelivered;
    public ArrayList<String> sharedWith;
    public String createdAt;

    // Unique expansion pack additions
    public ArrayList<String> goals;
    public ArrayList<Boolean> goalCompletions;
    public boolean hasPuzzleLock;
    public ArrayList<String> contributingFriends;
    public ArrayList<String> coMessages;

    public Capsule(String username, String title, String category,
                   String message, String unlockDate,
                   String imagePath, String email) {

        this.username = username;
        this.title = title;
        this.category = category;
        // Encrypt message on creation/save
        this.message = CryptoUtils.encrypt(message);
        this.unlockDate = unlockDate;
        this.imagePath = imagePath;
        this.imagePaths = new ArrayList<>();
        if (imagePath != null && !imagePath.isEmpty()) {
            this.imagePaths.add(imagePath);
        }
        this.email = email;
        this.videoPath = "";
        this.voicePath = "";
        this.attachmentPaths = new ArrayList<>();
        this.isBookmarked = false;
        this.isDelivered = false;
        this.sharedWith = new ArrayList<>();
        this.createdAt = LocalDate.now().toString();

        // Initialize additions
        this.goals = new ArrayList<>();
        this.goalCompletions = new ArrayList<>();
        this.hasPuzzleLock = false;
        this.contributingFriends = new ArrayList<>();
        this.coMessages = new ArrayList<>();
    }

    public String getDecryptedMessage() {
        return CryptoUtils.decrypt(this.message);
    }

    public void setDecryptedMessage(String plainText) {
        this.message = CryptoUtils.encrypt(plainText);
    }
}