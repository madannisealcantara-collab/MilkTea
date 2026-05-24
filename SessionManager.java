package Dannise;

/**
 * SessionManager — lightweight singleton that holds the currently
 * logged-in user's data for the lifetime of the application.
 *
 * CHANGES:
 *  • isAdmin() helper added — returns true when role is "admin".
 *    LogIn.java sets the role from the `users` table on login.
 */
public class SessionManager {

    private static SessionManager instance;

    private String username;
    private String role;      // "admin" or "user"

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    // ── Getters & Setters ─────────────────────────────────────────

    public String  getUsername()              { return username; }
    public void    setUsername(String u)      { this.username = u; }

    public String  getRole()                  { return role; }
    public void    setRole(String r)          { this.role = r; }

    /** True when the logged-in user has the "admin" role. */
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }

    public boolean isLoggedIn() { return username != null; }

    /** Call this on logout to wipe the session. */
    public void clear() {
        username = null;
        role     = null;
    }
}