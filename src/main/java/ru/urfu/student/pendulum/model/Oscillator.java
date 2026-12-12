package ru.urfu.student.pendulum.model;

public abstract class Oscillator implements Comparable<Oscillator> {
    private final String name;

    protected Oscillator(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название не может быть пустым.");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract double calculatePeriod();

    public abstract PendulumType getType();

    protected static double requirePositive(double value, String title) {
        if (!(value > 0) || !Double.isFinite(value)) {
            throw new IllegalArgumentException(title + ": значение должно быть положительным конечным числом.");
        }
        return value;
    }

    @Override
    public int compareTo(Oscillator other) {
        int byPeriod = Double.compare(calculatePeriod(), other.calculatePeriod());
        if (byPeriod != 0) {
            return byPeriod;
        }
        return name.compareTo(other.name);
    }

    @Override
    public String toString() {
        return String.format("%s{name='%s', T=%.2f с}", getClass().getSimpleName(), name, calculatePeriod());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return name.equals(((Oscillator) o).name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
