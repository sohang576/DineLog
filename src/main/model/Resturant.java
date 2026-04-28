package main.model;

public class Resturant {

    private int id;
    private String name;
    private String cuisine;
    private String location;
    private String priceRange;
    private String addedOn;

    // ─── CONSTRUCTORS ──────────────────────────────────────

    // Empty constructor — needed for JDBC (we set fields one by one)
    public Resturant() {}

    // Full constructor — when you want to create object with all fields at once
    public Resturant(int id, String name, String cuisine, String location, String priceRange, String addedOn) {
        this.id = id;
        this.name = name;
        this.cuisine = cuisine;
        this.location = location;
        this.priceRange = priceRange;
        this.addedOn = addedOn;
    }

    // ─── GETTERS ───────────────────────────────────────────

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCuisine() {
        return cuisine;
    }

    public String getLocation() {
        return location;
    }

    public String getPriceRange() {
        return priceRange;
    }

    public String getAddedOn() {
        return addedOn;
    }

    // ─── SETTERS ───────────────────────────────────────────

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = cuisine;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setPriceRange(String priceRange) {
        this.priceRange = priceRange;
    }

    public void setAddedOn(String addedOn) {
        this.addedOn = addedOn;
    }

    // ─── toString ──────────────────────────────────────────
    // Useful for debugging — just print the object

    @Override
    public String toString() {
        return "Resturant{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", cuisine='" + cuisine + '\'' +
                ", location='" + location + '\'' +
                ", priceRange='" + priceRange + '\'' +
                ", addedOn='" + addedOn + '\'' +
                '}';
    }
}