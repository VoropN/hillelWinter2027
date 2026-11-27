package hw_15;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Product {
    private static long count;
    private final long id;
    private ProductType type;
    private BigDecimal price;
    private boolean discountAvailable;
    private LocalDateTime createDate;

    public Product(ProductType type, BigDecimal price) {
        this(type, price, false);
    }

    public Product(ProductType type, BigDecimal price, boolean discountAvailable) {
        this(type, price, discountAvailable, LocalDateTime.now());
    }

    public Product(ProductType type, BigDecimal price, boolean discountAvailable, LocalDateTime createDate) {
        id = ++count;
        this.type = type;
        this.price = price;
        this.discountAvailable = discountAvailable;
        this.createDate = createDate;
    }

    public long getId() {
        return id;
    }

    public ProductType getType() {
        return type;
    }

    public void setType(ProductType type) {
        this.type = type;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getFullPrice() {
        return price;
    }

    public void setFullPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isDiscountAvailable() {
        return discountAvailable;
    }

    public void setDiscountAvailable(boolean discountAvailable) {
        this.discountAvailable = discountAvailable;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }

    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    Product withTenPercentDiscountApplied() {
        return new Product(type, price.multiply(new BigDecimal("0.90")), false, createDate);
    }

    @Override
    public String toString() {
        return "Product{" +
            "id=" + id +
            ", type=" + type +
            ", price=" + price +
            ", discountAvailable=" + discountAvailable +
            ", createDate=" + createDate +
            '}';
    }
}