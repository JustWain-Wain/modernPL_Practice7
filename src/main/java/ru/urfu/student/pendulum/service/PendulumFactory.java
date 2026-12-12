package ru.urfu.student.pendulum.service;

import ru.urfu.student.pendulum.exception.PendulumCreationException;
import ru.urfu.student.pendulum.model.MathematicalPendulum;
import ru.urfu.student.pendulum.model.Oscillator;
import ru.urfu.student.pendulum.model.PendulumType;
import ru.urfu.student.pendulum.model.SpringPendulum;

/**
 * Фабрика маятников. Проверяет предметные правила и сообщает об ошибке
 * проверяемым исключением {@link PendulumCreationException}.
 */
public final class PendulumFactory {

    private PendulumFactory() {
    }

    public static Oscillator create(PendulumType type, String name, double first, double second)
            throws PendulumCreationException {
        if (type == null) {
            throw new PendulumCreationException("Не указан тип маятника.");
        }
        try {
            return switch (type) {
                case MATHEMATICAL -> new MathematicalPendulum(name, first, second);
                case SPRING -> new SpringPendulum(name, first, second);
            };
        } catch (IllegalArgumentException e) {
            throw new PendulumCreationException(
                    "Не удалось создать «" + name + "» (" + type.title() + "): " + e.getMessage(), e);
        }
    }

    public static Oscillator create(PendulumType type, double first, double second)
            throws PendulumCreationException {
        return create(type, type == null ? "Маятник" : type.title(), first, second);
    }
}
