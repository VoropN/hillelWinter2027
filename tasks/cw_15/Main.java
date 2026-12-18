package cw_15;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

public class Main {
    static void main() throws InvocationTargetException, IllegalAccessException {
        Method[] ms = Main.class.getDeclaredMethods();
        for (var m : ms) {
            if (m.isSynthetic() || m.getName().equals("main")) continue;
            m.invoke(null);
        }
    }

    public static void task1() {
        List<Integer> input = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<Integer> output = input.stream().filter(v -> v % 2 == 0).toList();
        System.out.println(output);
    }

    public static void task2() {
        List<Integer> input = List.of(1, 2, 3, 4, 5);
        List<Integer> output = input.stream().map(v -> v * v).toList();
        System.out.println(output);
    }

    public static void task3() {
        List<String> input = List.of("java", "stream", "api");
        List<String> output = input.stream().map(String::toUpperCase).toList();
        System.out.println(output);
    }
}
