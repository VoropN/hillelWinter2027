package hw_15;

public enum ProductType {
    BOOK("Book"),
    FURNITURE("Furniture"),
    FOOD("Food"),
    ELECTRONICS("Electronics");

    private final String displayName;

    ProductType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
