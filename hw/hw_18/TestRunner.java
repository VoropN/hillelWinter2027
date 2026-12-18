package hw_18;

import hw_18.annotations.AfterSuite;
import hw_18.annotations.BeforeSuite;
import hw_18.annotations.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class TestRunner {
    static void main() throws Exception {
        start(MyTest.class);
        try {
            start(MyTest1.class);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
        start(MyTest2.class);
        try {
            start(MyTest3.class);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    public static void start(Class<?> cls) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException, InstantiationException {
        Object instance = cls.getDeclaredConstructor().newInstance();
        Method[] methods = cls.getDeclaredMethods();
        
        List<Method> before = getMethodsByAnnotation(methods, BeforeSuite.class);
        if (before.size() > 1) {
            throw new RuntimeException(cls.getName() + ": Only one BeforeSuite annotation allowed per class");
        }

        List<Method> after = getMethodsByAnnotation(methods, AfterSuite.class);
        if (after.size() > 1) {
            throw new RuntimeException(cls.getName() + ": Only one AfterSuite annotation allowed per class");
        }

        List<Method> tests = getMethodsByAnnotation(methods, Test.class).stream().sorted(Comparator.comparingInt(m -> m.getAnnotation(Test.class).priority())).toList();
        for (Method test : tests) {
            int priority = test.getAnnotation(Test.class).priority();
            if (priority <= 0 || priority > 10) {
                throw new RuntimeException(cls.getName() + " " + test.getName() + ": Test has out of range priority (%d), allowed value should be in diapason from 1 to 10".formatted(priority));
            }
        }

        for (Method b : before) {
            b.setAccessible(true);
            b.invoke(instance);
        }
        for (Method test : tests) {
            test.setAccessible(true);
            test.invoke(instance);
        }
        for (Method a : after) {
            a.setAccessible(true);
            a.invoke(instance);
        }
    }

    private static List<Method> getMethodsByAnnotation(Method[] methods, Class<? extends Annotation> annotationClass) {
        return Arrays.stream(methods).filter(m -> m.isAnnotationPresent(annotationClass)).toList();
    }
}


class MyTest {
    @BeforeSuite
    public void before() {
        System.out.println("MyTest before;");
    }

    @AfterSuite
    public void after() {
        System.out.println("MyTest after;");
    }

    @Test
    public void print() {
        System.out.println("MyTest print;");
    }

    @Test(priority = 1)
    public void jum() {
        System.out.println("MyTest jump; with 1 priority");
    }

    @Test(priority = 10)
    public void run() {
        System.out.println("MyTest run; with 10 priority");
    }
}

class MyTest1 {
    @BeforeSuite
    public void before() {
        System.out.println("MyTest1 before;");
    }

    @BeforeSuite
    public void after() {
        System.out.println("MyTest1 after;");
    }

    @Test
    public void print() {
        System.out.println("MyTest1 print;");
    }
}

class MyTest2 {
    @Test
    static private void print() {
        System.out.println("MyTest2 print;");
    }

    @AfterSuite
    private void before() {
        System.out.println("MyTest2 before;");
    }
}

class MyTest3 {
    @Test(priority = 11)
    static private void print() {
        System.out.println("MyTest2 print; with 0 priority");
    }

    @AfterSuite
    private void before() {
        System.out.println("MyTest2 before;");
    }
}