package gasrent.model;

public class Customer extends User {
    public Customer(int id, String username) {
        super(id, username, Role.CUSTOMER);
    }

    @Override
    public String[] getDashboard() {
        return new String[] { "Katalog", "Booking", "Rental Aktif", "Riwayat" };
    }
}
