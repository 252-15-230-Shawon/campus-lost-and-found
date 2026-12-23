public class Admin extends User {
    public Admin(String id, String name) {
        super(id, name, "ADMIN");
    }

    @Override
    public boolean canDeleteItem() {
        return true;
    }
}