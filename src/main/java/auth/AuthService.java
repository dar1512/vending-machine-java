package auth;

public class AuthService {

    private final Admin admin = new Admin("admin", "1234");

    public boolean login(String user, String pass) {
        return admin.getUsername().equals(user)
                && admin.getPassword().equals(pass);
    }
}
