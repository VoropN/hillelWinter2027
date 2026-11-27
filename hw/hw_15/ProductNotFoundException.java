package hw_15;

public class ProductNotFoundException extends Exception {
    ProductNotFoundException(ProductType type) {
        super("Продукт [категорія: %s] не знайдено".formatted(type.getDisplayName()));
    }
}
