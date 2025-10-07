package org.example.automata;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Resultado detallado de la evaluación de una cadena por un autómata determinista.
 */
public final class AutomatonRun {
    private final String automatonName;
    private final String input;
    private final List<AutomatonStep> steps;
    private final boolean accepted;
    private final String finalState;
    private final String reason;
    private final boolean haltedByMissingTransition;

    public AutomatonRun(String automatonName,
                        String input,
                        List<AutomatonStep> steps,
                        boolean accepted,
                        String finalState,
                        String reason,
                        boolean haltedByMissingTransition) {
        this.automatonName = Objects.requireNonNull(automatonName, "El nombre del autómata no puede ser nulo");
        this.input = Objects.requireNonNull(input, "La cadena evaluada no puede ser nula");
        this.steps = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(steps, "La lista de pasos no puede ser nula")));
        this.accepted = accepted;
        this.finalState = finalState;
        this.reason = Objects.requireNonNull(reason, "La justificación no puede ser nula");
        this.haltedByMissingTransition = haltedByMissingTransition;
    }

    public String getAutomatonName() {
        return automatonName;
    }

    public String getInput() {
        return input;
    }

    public List<AutomatonStep> getSteps() {
        return steps;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public String getFinalState() {
        return finalState;
    }

    public String getReason() {
        return reason;
    }

    public boolean isHaltedByMissingTransition() {
        return haltedByMissingTransition;
    }

    public List<String> toLogLines() {
        List<String> lines = new ArrayList<>();
        lines.add("Procesando cadena \"" + input + "\" con el autómata \"" + automatonName + "\".");
        if (steps.isEmpty()) {
            lines.add("No se leyó ningún símbolo; el autómata permaneció en el estado inicial \"" + finalState + "\".");
        } else {
            for (AutomatonStep step : steps) {
                if (step.isTransitionFound()) {
                    lines.add("Paso " + step.getIndex() + ": estado actual \"" + step.getFromState() + "\", símbolo '"
                            + step.getSymbol() + "', siguiente estado \"" + step.getToState() + "\".");
                } else {
                    lines.add("Paso " + step.getIndex() + ": no existe transición desde \"" + step.getFromState()
                            + "\" con el símbolo '" + step.getSymbol() + "'.");
                }
            }
        }
        lines.add((accepted ? "Resultado: Cadena aceptada. " : "Resultado: Cadena rechazada. ") + reason);
        return lines;
    }
}
