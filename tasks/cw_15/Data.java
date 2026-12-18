package cw_15;

import java.time.LocalDate;
import java.util.List;

public class Data {
    public static List<Student> students = List.of(
        new Student("Олена", 19, "КН-21", 91.5, List.of("Java", "SQL", "Англійська")),
        new Student("Максим", 20, "КН-21", 74.0, List.of("Java", "Математика")),
        new Student("Ірина", 18, "КН-22", 88.0, List.of("Python", "SQL")),
        new Student("Андрій", 21, "КН-22", 65.5, List.of("Java", "Python", "Алгоритми")),
        new Student("Софія", 19, "КН-21", 95.0, List.of("Алгоритми", "Java")),
        new Student("Дмитро", 22, "КН-23", 58.0, List.of("Математика", "SQL"))
    );
    public static List<Employee> employees = List.of(
        new Employee("Анна", "IT", 52000, 5, "Київ"),
        new Employee("Богдан", "IT", 38000, 2, "Львів"),
        new Employee("Віктор", "Продажі", 30000, 7, "Київ"),
        new Employee("Галина", "HR", 27000, 3, "Одеса"),
        new Employee("Денис", "IT", 61000, 9, "Київ"),
        new Employee("Євгенія", "Продажі", 34000, 4, "Львів"),
        new Employee("Захар", "HR", 25000, 1, "Київ")
    );

    public enum OrderStatus {NEW, PAID, SHIPPED, DELIVERED, CANCELLED}

    public record Student(String name, int age, String group, double averageGrade, List<String> courses) {
    }

    public record Employee(String name, String department, double salary, int experienceYears, String city) {
    }

    public record Product(String name, String category, double price, int quantity) {
    }

    public record Order(int id, String customer, LocalDate date, List<Product> products, OrderStatus status) {
    }
}