public class Item {
    private int id;
    private String title;
    private String type;
    private String location;
    private String date;
    private String contact;
    private String description;
    private String status;

    public Item(int id, String title, String type, String location, String date,
                String contact, String description, String status) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.location = location;
        this.date = date;
        this.contact = contact;
        this.description = description;
        this.status = status;
    }

    public int getId() { return id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toFileString() {
        return id + "|" + clean(title) + "|" + clean(type) + "|" + clean(location) + "|"
                + clean(date) + "|" + clean(contact) + "|" + clean(description) + "|" + clean(status);
    }

    private String clean(String s) {
        return s == null ? "" : s.replace("|", " ").replace("\n", " ").trim();
    }

    public String toJson() {
        return "{"
                + "\"id\":" + id + ","
                + "\"title\":\"" + esc(title) + "\","
                + "\"type\":\"" + esc(type) + "\","
                + "\"location\":\"" + esc(location) + "\","
                + "\"date\":\"" + esc(date) + "\","
                + "\"contact\":\"" + esc(contact) + "\","
                + "\"description\":\"" + esc(description) + "\","
                + "\"status\":\"" + esc(status) + "\""
                + "}";
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }

    public static Item fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 8) return null;
        return new Item(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], p[5], p[6], p[7]);
    }
}