package main.model;

public class Visit {

    private int id;
    private int restaurantId;
    private String visitDate;
    private String dishOrdered;
    private int rating;
    private String notes;

    // ─── CONSTRUCTORS ──────────────────────────────────────

    // Empty constructor — needed for JDBC
    public Visit() {}

    // Full constructor
    public Visit(int id, int restaurantId, String visitDate, String dishOrdered, int rating, String notes) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.visitDate = visitDate;
        this.dishOrdered = dishOrdered;
        this.rating = rating;
        this.notes = notes;
    }

    // ─── GETTERS ───────────────────────────────────────────

    public int getId() {
        return id;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public String getVisitDate() {
        return visitDate;
    }

    public String getDishOrdered() {
        return dishOrdered;
    }

    public int getRating() {
        return rating;
    }

    public String getNotes() {
        return notes;
    }

    // ─── SETTERS ───────────────────────────────────────────

    public void setId(int id) {
        this.id = id;
    }

    public void setRestaurantId(int restaurantId) {
        this.restaurantId = restaurantId;
    }

    public void setVisitDate(String visitDate) {
        this.visitDate = visitDate;
    }

    public void setDishOrdered(String dishOrdered) {
        this.dishOrdered = dishOrdered;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // ─── toString ──────────────────────────────────────────

    @Override
    public String toString() {
        return "Visit{" +
                "id=" + id +
                ", restaurantId=" + restaurantId +
                ", visitDate='" + visitDate + '\'' +
                ", dishOrdered='" + dishOrdered + '\'' +
                ", rating=" + rating +
                ", notes='" + notes + '\'' +
                '}';
    }
}