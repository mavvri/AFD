package org.example.automata;

import java.util.Objects;

/**
 * Representa un paso individual durante la evaluación de una cadena.
 */
public final class AutomatonStep {
    private final int index;
    private final String fromState;
    private final char symbol;
    private final String toState;
    private final boolean transitionFound;

    public AutomatonStep(int index, String fromState, char symbol, String toState, boolean transitionFound) {
        if (index <= 0) {
            throw new IllegalArgumentException("El índice del paso debe ser positivo");
        }
        this.index = index;
        this.fromState = Objects.requireNonNull(fromState, "El estado de origen no puede ser nulo");
        this.symbol = symbol;
        this.toState = toState;
        this.transitionFound = transitionFound;
    }

    public int getIndex() {
        return index;
    }

    public String getFromState() {
        return fromState;
    }

    public char getSymbol() {
        return symbol;
    }

    public String getToState() {
        return toState;
    }

    public boolean isTransitionFound() {
        return transitionFound;
    }
}
