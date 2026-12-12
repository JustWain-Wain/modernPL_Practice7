package ru.urfu.student.pendulum.service;

import java.util.NoSuchElementException;
import java.util.Scanner;

public final class InputReader {
    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Сканер ввода не может быть null.");
        }
        this.scanner = scanner;
    }

    public String readToken() {
        if (!scanner.hasNext()) {
            throw new NoSuchElementException("Поток ввода завершён: данные для чтения отсутствуют.");
        }
        return scanner.next();
    }

    public int readInt() {
        return Integer.parseInt(readToken());
    }

    public double readDouble() {
        return Double.parseDouble(readToken().replace(',', '.'));
    }
}
