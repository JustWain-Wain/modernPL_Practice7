package ru.urfu.student.pendulum.app;

import ru.urfu.student.pendulum.exception.ExperimentClosedException;
import ru.urfu.student.pendulum.exception.PendulumCreationException;
import ru.urfu.student.pendulum.model.Describable;
import ru.urfu.student.pendulum.model.MathematicalPendulum;
import ru.urfu.student.pendulum.model.OscillationResult;
import ru.urfu.student.pendulum.model.Oscillator;
import ru.urfu.student.pendulum.model.PendulumType;
import ru.urfu.student.pendulum.model.SpringPendulum;
import ru.urfu.student.pendulum.service.Experiment;
import ru.urfu.student.pendulum.service.InputReader;
import ru.urfu.student.pendulum.service.PendulumFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static final String MENU = """
            ------------------
            Выберите действие:
            1. Информация о программе.
            2. Информация о разработчике.
            3. Посчитать период колебаний.
            4. Демонстрация (массив, toString, equals, hashCode, запись).
            5. Сортировка (Comparable: классы и запись).
            6. Журнал эксперимента (свои исключения).
            7. Демонстрация обработки исключений.
            8. Выход.
            ------------------""";

    private static final String DEVELOPER = "Разработчик: Багриновский Георгий Олегович РИ-250911";

    public static void main(String[] args) {
        InputReader input = new InputReader(new Scanner(System.in));

        while (true) {
            System.out.println(MENU);

            int choice;
            try {
                choice = input.readInt();
            } catch (NumberFormatException e) {
                System.out.println("Ошибка ввода: номер пункта меню должен быть целым числом.");
                continue;
            } catch (NoSuchElementException e) {
                System.out.println("Ввод завершён. Работа программы остановлена.");
                return;
            }

            try {
                switch (choice) {
                    case 1 -> System.out.println(
                            "Программа считает период колебаний математического и пружинного маятников.");
                    case 2 -> System.out.println(DEVELOPER);
                    case 3 -> handleCalculation(input);
                    case 4 -> demo();
                    case 5 -> sortDemo();
                    case 6 -> experimentDemo();
                    case 7 -> exceptionDemo();
                    case 8 -> {
                        return;
                    }
                    default -> System.out.println("Некорректный ввод. Повторите попытку.");
                }
            } catch (NoSuchElementException e) {
                System.out.println("Ввод завершён. Работа программы остановлена.");
                return;
            }
        }
    }

    /**
     * Основной сценарий расчёта. Здесь обрабатываются:
     * NumberFormatException — некорректный ввод числа;
     * IllegalArgumentException — неизвестный тип маятника;
     * PendulumCreationException — проверяемое исключение фабрики.
     */
    static void handleCalculation(InputReader input) {
        System.out.println("Тип маятника: " + PendulumType.menuOptions());

        PendulumType type;
        try {
            type = PendulumType.fromMenuNumber(input.readInt());
        } catch (NumberFormatException e) {
            System.out.println("Ошибка ввода: номер типа маятника должен быть целым числом.");
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
            return;
        }

        try {
            Oscillator oscillator;

            switch (type) {
                case MATHEMATICAL -> {
                    System.out.println("Введите длину нити l (м):");
                    double l = input.readDouble();
                    System.out.println("Введите ускорение свободного падения g (м/с^2):");
                    double g = input.readDouble();
                    oscillator = PendulumFactory.create(type, "Маятник на нити", l, g);
                }
                case SPRING -> {
                    System.out.println("Введите массу m (кг):");
                    double m = input.readDouble();
                    System.out.println("Введите жёсткость k (Н/м):");
                    double k = input.readDouble();
                    oscillator = PendulumFactory.create(type, "Груз на пружине", m, k);
                }
                default -> throw new IllegalStateException("Неподдерживаемый тип маятника: " + type);
            }

            OscillationResult result = OscillationResult.of(oscillator);
            System.out.printf("Период колебаний T (с): %.2f%n", result.periodSeconds());
            System.out.println("Результат: " + result.describe());
        } catch (NumberFormatException e) {
            System.out.println("Ошибка ввода: ожидалось число (" + e.getMessage() + ").");
        } catch (PendulumCreationException e) {
            System.out.println("Не удалось создать маятник: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Причина: " + e.getCause().getMessage());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    static void demo() {
        Oscillator[] items = {
                new MathematicalPendulum("Маятник на Земле", 1.0, 9.81),
                new SpringPendulum("Пружина", 0.5, 20),
                new MathematicalPendulum("Маятник на Луне", 1.0, 1.62)
        };

        System.out.println("- Полиморфная обработка массива:");
        for (Oscillator o : items) {
            System.out.printf("  %-40s %s | %s | T = %.2f с%n",
                    o.getName(), o.getType().title(), o.getType().formula(), o.calculatePeriod());
        }

        System.out.println("- equals и hashCode:");
        Oscillator a = new MathematicalPendulum("Маятник", 1.0, 9.81);
        Oscillator b = new MathematicalPendulum("Маятник", 1.0, 9.81);
        Oscillator c = new MathematicalPendulum("Маятник", 2.0, 9.81);
        Oscillator d = new SpringPendulum("Маятник", 1.0, 9.81);

        System.out.println("a.equals(b) = " + a.equals(b));
        System.out.println("a.equals(c) = " + a.equals(c));
        System.out.println("a.equals(d) = " + a.equals(d) + " (разные классы)");
        System.out.println("a.hashCode() = " + a.hashCode());
        System.out.println("b.hashCode() = " + b.hashCode());
        System.out.println("c.hashCode() = " + c.hashCode());

        System.out.println("- Проверка параметров (IllegalArgumentException):");
        try {
            new SpringPendulum("Ошибка", -1, 10);
        } catch (IllegalArgumentException e) {
            System.out.println("  " + e.getMessage());
        }

        System.out.println("- Неизменяемая запись OscillationResult:");
        OscillationResult result = OscillationResult.of(items[0]);
        System.out.println("  toString(): " + result);
        System.out.println("  describe(): " + result.describe());
        System.out.println("  frequencyHz(): " + String.format("%.3f Гц", result.frequencyHz()));

        Describable describable = result;
        System.out.println("  через интерфейс Describable: " + describable.describe());

        try {
            new OscillationResult(items[0].getType(), " ", 1.0);
        } catch (IllegalArgumentException e) {
            System.out.println("  Проверка компонентов записи: " + e.getMessage());
        }
    }

    static void sortDemo() {
        List<Oscillator> items = new ArrayList<>();
        items.add(new SpringPendulum("Пружина (m=0.5, k=20)", 0.5, 20));
        items.add(new MathematicalPendulum("Маятник на Земле", 1.0, 9.81));
        items.add(new MathematicalPendulum("Маятник на Луне", 1.0, 1.62));
        items.add(new SpringPendulum("Мягкая пружина (m=2, k=5)", 2.0, 5));

        System.out.println("- Список List<Oscillator> до сортировки:");
        printAll(items);

        Collections.sort(items);
        System.out.println("- После Collections.sort (порядок задаёт Comparable):");
        printAll(items);

        Oscillator[] array = {
                new SpringPendulum("Массив: жёсткая пружина", 1.0, 100),
                new MathematicalPendulum("Массив: длинный маятник", 4.0, 9.81),
                new MathematicalPendulum("Массив: короткий маятник", 0.25, 9.81)
        };

        System.out.println("- Массив Oscillator[] до Arrays.sort:");
        printAll(Arrays.asList(array));

        Arrays.sort(array);
        System.out.println("- После Arrays.sort (по возрастанию периода):");
        printAll(Arrays.asList(array));

        List<OscillationResult> results = new ArrayList<>();
        for (Oscillator oscillator : array) {
            results.add(OscillationResult.of(oscillator));
        }

        Collections.sort(results);
        System.out.println("- Записи OscillationResult после Collections.sort (Comparable записи):");
        printResults(results);

        results.sort(Comparator.comparingDouble(OscillationResult::periodSeconds).reversed());
        System.out.println("- Те же записи, отсортированные по убыванию периода через Comparator:");
        printResults(results);
    }


    static void experimentDemo() {
        Experiment experiment = new Experiment("Сравнение маятников");
        System.out.println("- Создан эксперимент «" + experiment.getTitle() + "», состояние: открыт.");

        try {
            experiment.addResult(OscillationResult.of(
                    new MathematicalPendulum("Маятник на Земле", 1.0, 9.81)));
            experiment.addResult(OscillationResult.of(
                    new SpringPendulum("Пружина", 0.5, 20)));

            System.out.println("  Добавленные результаты:");
            for (OscillationResult result : experiment.results()) {
                System.out.println("    " + result.describe());
            }

            System.out.printf("  Средний период: %.3f с%n", experiment.averagePeriod());
            System.out.println("  Самый быстрый: " + experiment.fastest().describe());

            experiment.close();
            System.out.println("  Эксперимент закрыт.");

            System.out.println("  Пробуем добавить результат в закрытый эксперимент:");
            experiment.addResult(OscillationResult.of(
                    new MathematicalPendulum("Маятник на Луне", 1.0, 1.62)));
        } catch (ExperimentClosedException e) {
            System.out.println("  [ExperimentClosedException] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  [IllegalArgumentException] " + e.getMessage());
        }

        System.out.println("- Статистика пустого эксперимента:");
        Experiment empty = new Experiment("Пустой эксперимент");
        try {
            empty.averagePeriod();
        } catch (IllegalStateException e) {
            System.out.println("  [IllegalStateException] " + e.getMessage());
        }

        System.out.println("- Повторный результат для того же маятника:");
        Experiment duplicates = new Experiment("Повторные измерения");
        try {
            duplicates.addResult(OscillationResult.of(
                    new SpringPendulum("Пружина", 0.5, 20)));
            duplicates.addResult(OscillationResult.of(
                    new SpringPendulum("Пружина", 1.0, 10)));
        } catch (IllegalArgumentException e) {
            System.out.println("  [IllegalArgumentException] " + e.getMessage());
        }
    }

    static void exceptionDemo() {
        System.out.println("1) NumberFormatException — разбор числа из ввода:");
        String raw = "abc";
        try {
            double value = Double.parseDouble(raw.replace(',', '.'));
            System.out.println("  Получено число: " + value);
        } catch (NumberFormatException e) {
            System.out.println("  [NumberFormatException] «" + raw + "» не является числом.");
            System.out.println("  Сообщение: " + e.getMessage());
        }

        System.out.println("2) IllegalArgumentException — параметры предметной области:");
        try {
            new SpringPendulum("Пружина", -1, 10);
        } catch (IllegalArgumentException e) {
            System.out.println("  [IllegalArgumentException] " + e.getMessage());
        }

        System.out.println("3) PendulumCreationException (checked) — операция фабрики:");
        try {
            PendulumFactory.create(PendulumType.SPRING, "Некорректная пружина", -5, 10);
        } catch (PendulumCreationException e) {
            System.out.println("  [PendulumCreationException] " + e.getMessage());
            System.out.println("  Причина: " + e.getCause().getMessage());
        }

        System.out.println("4) ExperimentClosedException (unchecked) — состояние эксперимента:");
        Experiment experiment = new Experiment("Закрытый эксперимент");
        experiment.close();
        try {
            experiment.addResult(OscillationResult.of(
                    new MathematicalPendulum("Маятник", 1.0, 9.81)));
        } catch (ExperimentClosedException e) {
            System.out.println("  [ExperimentClosedException] " + e.getMessage());
        }

        System.out.println("5) IllegalArgumentException — неизвестный тип маятника:");
        try {
            PendulumType.fromMenuNumber(99);
        } catch (IllegalArgumentException e) {
            System.out.println("  [IllegalArgumentException] " + e.getMessage());
        }

        System.out.println("Все исключения обработаны, программа продолжает работу.");
    }

    static void printAll(List<Oscillator> items) {
        for (Oscillator o : items) {
            System.out.printf("  %-40s T = %.2f с%n", o.getName(), o.calculatePeriod());
        }
    }

    static void printResults(List<OscillationResult> results) {
        for (OscillationResult result : results) {
            System.out.println("  " + result.describe());
        }
    }
}
