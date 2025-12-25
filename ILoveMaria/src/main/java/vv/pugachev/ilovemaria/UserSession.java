package vv.pugachev.ilovemaria;

public class UserSession {
    private static UserSession instance;
    private int id;
    private String login;
    private String fullName;
    private String role;

    private UserSession() {}

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void setUserData(int id, String login, String fullName, String role) {
        this.id = id;
        this.login = login;
        this.fullName = fullName;
        this.role = role;
    }

    public void clear() {
        this.id = 0;
        this.login = null;
        this.fullName = null;
        this.role = null;
    }

    public int getId() { return id; }
    public String getLogin() { return login; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "admin".equals(role); }
    public boolean isAuthenticated() { return login != null; }
}