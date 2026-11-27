package hw_15;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class Program {
    static void main() throws ProductNotFoundException {
        List<Product> products = new ArrayList<>();
        Random rn = new Random();
        for (int i = 0; i < 100; i++) {
            ProductType[] types = ProductType.values();
            int size = types.length;
            ProductType type = types[rn.nextInt(size)];
            BigDecimal price = BigDecimal.valueOf(rn.nextInt(500));
            boolean discountAvailable = rn.nextBoolean();
            products.add(new Product(type, price, discountAvailable));
        }
        System.out.println("Books with price > 250: " + getBooks(products, BigDecimal.valueOf(250)));
        System.out.println("Books with discount 10%: " + getBooksWithDiscount(products));
        System.out.println("Cheapest book: " + getCheapestBook(products));
        System.out.println("3 last added products: " + getLastAddedProducts(products, 3));
        System.out.println("3 last added products for 2: " + getLastAddedProducts(products.stream().limit(2).toList(), 3));
        System.out.println("3 last added products for 0: " + getLastAddedProducts(List.of(), 3));
        System.out.println("---Exceptions---");
        try {
            System.err.println("Exception for Cheapest book: ");
            getCheapestBook(List.of());
        } catch (ProductNotFoundException e) {
            e.printStackTrace();
        }
        System.out.printf("Books total for this year product when price <= 75: %.2f%n", getTotalForThisYearProduct(products, BigDecimal.valueOf(75)));
        System.out.println("Grouped products: " + groupByProductType(products));
    }

    public static List<Product> getBooks(List<Product> products, BigDecimal minPrice) {
        return products.stream()
            .filter(product -> product.getType().equals(ProductType.BOOK)
                && product.getPrice().compareTo(minPrice) > 0)
            .toList();
    }

    public static List<Product> getBooksWithDiscount(List<Product> products) {
        return products.stream()
            .filter(product -> product.getType().equals(ProductType.BOOK) && product.isDiscountAvailable())
            .map(Product::withTenPercentDiscountApplied)
            .toList();
    }

    public static List<Product> getLastAddedProducts(List<Product> products, long limit) {
        return products.stream()
            .sorted(Comparator.comparing(Product::getCreateDate).reversed())
            .limit(Math.max(0, limit))
            .toList();
    }

    public static Product getCheapestBook(List<Product> products) throws ProductNotFoundException {
        return products.stream().filter(product -> product.getType().equals(ProductType.BOOK)).min(Comparator.comparing(Product::getPrice)).orElseThrow(() -> new ProductNotFoundException(ProductType.BOOK));
    }

    public static BigDecimal getTotalForThisYearProduct(List<Product> products, BigDecimal maxPrice) {
        LocalDate currentDate = LocalDate.now();
        LocalDateTime startOfTheYear = currentDate.withDayOfYear(1).atStartOfDay();
        LocalDateTime startOfNextYear = currentDate.plusYears(1).withDayOfYear(1).atStartOfDay();
        return products
            .stream()
            .filter(product -> product
                .getType().equals(ProductType.BOOK)
                && product.getPrice().compareTo(maxPrice) <= 0
                && !product.getCreateDate().isBefore(startOfTheYear)
                && product.getCreateDate().isBefore(startOfNextYear))
            .map(Product::getPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static Map<ProductType, List<Product>> groupByProductType(List<Product> products) {
        return products.stream().collect(Collectors.groupingBy(Product::getType));
    }
}
