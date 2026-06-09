import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public String username;
    public String password;
    public String email;
    public boolean isVerified;
    public String verificationCode;
    public String themeName;
    public String profilePicPath;
    public LocalDate joinedDate;
    public ArrayList<String> friends;
    public ArrayList<String> sentRequests;
    public ArrayList<String> receivedRequests;

    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.isVerified = false;
        this.verificationCode = "";
        this.themeName = "Cyberpunk Neon";
        this.profilePicPath = "";
        this.joinedDate = LocalDate.now();
        this.friends = new ArrayList<>();
        this.sentRequests = new ArrayList<>();
        this.receivedRequests = new ArrayList<>();
    }
}
