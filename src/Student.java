public class Student extends User {
    public Student(String id, String name) {
        super(id, name, "STUDENT");
    }

    @Override
    public boolean canDeleteItem() {
        return false;
    }
}