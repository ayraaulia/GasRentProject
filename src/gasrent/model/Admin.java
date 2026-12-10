package gasrent.model;

public class Admin extends User {
    public Admin(int id, String username) {
        super(id, username, Role.ADMIN);
    }

    @Override
    public String[] getDashboard() {
        return new String[] { "Katalog", "Kelola Kendaraan", "Laporan" };
    }
}
