package ru.urfu.student.pendulum.model;

import java.util.Objects;

public class SpringPendulum extends Oscillator {
    private final double m;
    private final double k;

    public SpringPendulum(String name, double mass, double stiffness) {
        super(name);
        this.m = requirePositive(mass, "Масса");
        this.k = requirePositive(stiffness, "Жёсткость пружины");
    }

    public double getM() { return m; }
    public double getK() { return k; }

    @Override
    public double calculatePeriod() {
        return 2 * Math.PI * Math.sqrt(m / k);
    }

    @Override
    public PendulumType getType() {
        return PendulumType.SPRING;
    }

    @Override
    public String toString() {
        return String.format("SpringPendulum{name='%s', m=%.2f кг, k=%.2f Н/м, T=%.2f с}",
                getName(), m, k, calculatePeriod());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        SpringPendulum that = (SpringPendulum) o;
        return Double.compare(m, that.m) == 0
                && Double.compare(k, that.k) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), m, k);
    }
}
