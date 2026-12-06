public class Admin extends User {
    private String username;
    private String password;

    public Admin(String name, String email, String username, String password) {
        super(name, email);
        this.username = username;
        this.password = password;
    }

    public boolean login(String u, String p) {
        return username.equals(u) && password.equals(p);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}