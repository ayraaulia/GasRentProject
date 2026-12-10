package gasrent.model;

/** Kelas abstrak untuk semua pengguna aplikasi. */
public abstract class User {
    public enum Role { ADMIN, CUSTOMER }

    protected final int id;
    protected final String username;
    protected final Role role;

    protected User(int id, String username, Role role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    /** Daftar tab yang ditampilkan setelah login. Tiap peran memiliki tampilan yang berbeda. */
    public abstract String[] getDashboard();

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
