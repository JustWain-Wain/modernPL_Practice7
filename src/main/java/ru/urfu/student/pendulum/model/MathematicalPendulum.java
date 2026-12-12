package ru.urfu.student.pendulum.model;

import java.util.Objects;

public class MathematicalPendulum extends Oscillator {
    private final double length;
    private final double g;

    public MathematicalPendulum(String name, double length, double g) {
        super(name);
        this.length = requirePositive(length, "Длина нити");
        this.g = requirePositive(g, "Ускорение свободного падения");
    }

    public double getLength() { return length; }
    public double getG() { return g; }

    @Override
    public double calculatePeriod() {
        return 2 * Math.PI * Math.sqrt(length / g);
    }

    @Override
    public PendulumType getType() {
        return PendulumType.MATHEMATICAL;
    }

    @Override
    public String toString() {
        return String.format("MathematicalPendulum{name='%s', l=%.2f м, g=%.2f м/с^2, T=%.2f с}",
                getName(), length, g, calculatePeriod());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        MathematicalPendulum that = (MathematicalPendulum) o;
        return Double.compare(length, that.length) == 0
                && Double.compare(g, that.g) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), length, g);
    }
}
