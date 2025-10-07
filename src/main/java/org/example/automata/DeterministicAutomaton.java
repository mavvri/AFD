package org.example.automata;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Representa un autómata finito determinista con metadatos auxiliares.
 */
public final class DeterministicAutomaton {
    private final String name;
    private final Set<String> states;
    private final Set<Character> alphabet;
    private final String initialState;
    private final Set<String> finalStates;
    private final Map<String, Map<Character, String>> transitions;
    private final String acceptedExample;
    private final String rejectedExample;

    private DeterministicAutomaton(Builder builder) {
        this.name = builder.name;
        this.states = Collections.unmodifiableSet(new LinkedHashSet<>(builder.states));
        this.alphabet = Collections.unmodifiableSet(new LinkedHashSet<>(builder.alphabet));
        this.initialState = builder.initialState;
        this.finalStates = Collections.unmodifiableSet(new LinkedHashSet<>(builder.finalStates));
        this.transitions = deepImmutableCopy(builder.transitions);
        this.acceptedExample = builder.acceptedExample;
        this.rejectedExample = builder.rejectedExample;
    }

    private static Map<String, Map<Character, String>> deepImmutableCopy(Map<String, Map<Character, String>> source) {
        Map<String, Map<Character, String>> copy = new LinkedHashMap<>();
        source.forEach((state, row) -> {
            Map<Character, String> rowCopy = new LinkedHashMap<>(row);
            copy.put(state, Collections.unmodifiableMap(rowCopy));
        });
        return Collections.unmodifiableMap(copy);
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public AutomatonRun evaluate(String input) {
        Objects.requireNonNull(input, "La cadena de entrada no puede ser nula");
        List<AutomatonStep> steps = new ArrayList<>();
        String current = initialState;
        boolean haltedByMissingTransition = false;
        String reason;

        for (int index = 0; index < input.length(); index++) {
            char symbol = input.charAt(index);
            Map<Character, String> row = transitions.get(current);
            String next = row != null ? row.get(symbol) : null;
            if (next == null) {
                steps.add(new AutomatonStep(index + 1, current, symbol, null, false));
                haltedByMissingTransition = true;
                reason = "No existe transición desde el estado \"" + current + "\" con el símbolo '" + symbol + "'.";
                return new AutomatonRun(name, input, steps, false, current, reason, true);
            }

            steps.add(new AutomatonStep(index + 1, current, symbol, next, true));
            current = next;
        }

        boolean accepted = finalStates.contains(current);
        if (accepted) {
            reason = "El estado final \"" + current + "\" pertenece a los estados de aceptación " + finalStates + ".";
        } else {
            reason = "El estado final \"" + current + "\" no pertenece a los estados de aceptación " + finalStates + ".";
        }

        return new AutomatonRun(name, input, steps, accepted, current, reason, haltedByMissingTransition);
    }

    public String getName() {
        return name;
    }

    public Set<String> getStates() {
        return states;
    }

    public Set<Character> getAlphabet() {
        return alphabet;
    }

    public String getInitialState() {
        return initialState;
    }

    public Set<String> getFinalStates() {
        return finalStates;
    }

    public Map<String, Map<Character, String>> getTransitions() {
        return transitions;
    }

    public String getAcceptedExample() {
        return acceptedExample;
    }

    public String getRejectedExample() {
        return rejectedExample;
    }

    @Override
    public String toString() {
        return name;
    }

    public static final class Builder {
        private final String name;
        private final Set<String> states = new LinkedHashSet<>();
        private final Set<Character> alphabet = new LinkedHashSet<>();
        private String initialState;
        private final Set<String> finalStates = new LinkedHashSet<>();
        private final Map<String, Map<Character, String>> transitions = new LinkedHashMap<>();
        private String acceptedExample;
        private String rejectedExample;

        private Builder(String name) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("El nombre del autómata no puede estar vacío");
            }
            this.name = name.trim();
        }

        public Builder withStates(Set<String> states) {
            Objects.requireNonNull(states, "El conjunto de estados no puede ser nulo");
            this.states.clear();
            states.stream().map(String::trim).filter(s -> !s.isEmpty()).forEach(this.states::add);
            return this;
        }

        public Builder withAlphabet(Set<Character> alphabet) {
            Objects.requireNonNull(alphabet, "El alfabeto no puede ser nulo");
            this.alphabet.clear();
            this.alphabet.addAll(alphabet);
            return this;
        }

        public Builder withInitialState(String initialState) {
            if (initialState == null || initialState.isBlank()) {
                throw new IllegalArgumentException("El estado inicial no puede estar vacío");
            }
            this.initialState = initialState.trim();
            return this;
        }

        public Builder withFinalStates(Set<String> finalStates) {
            Objects.requireNonNull(finalStates, "Los estados finales no pueden ser nulos");
            this.finalStates.clear();
            finalStates.stream().map(String::trim).filter(s -> !s.isEmpty()).forEach(this.finalStates::add);
            return this;
        }

        public Builder withTransitions(Map<String, Map<Character, String>> transitions) {
            Objects.requireNonNull(transitions, "Las transiciones no pueden ser nulas");
            this.transitions.clear();
            transitions.forEach((state, row) -> {
                Map<Character, String> rowCopy = new LinkedHashMap<>();
                row.forEach((symbol, destination) -> {
                    if (destination == null || destination.isBlank()) {
                        throw new IllegalArgumentException("Las transiciones no pueden apuntar a estados vacíos");
                    }
                    rowCopy.put(symbol, destination.trim());
                });
                this.transitions.put(state, rowCopy);
            });
            return this;
        }

        public Builder withAcceptedExample(String acceptedExample) {
            if (acceptedExample == null) {
                throw new IllegalArgumentException("El ejemplo aceptado no puede ser nulo");
            }
            this.acceptedExample = acceptedExample;
            return this;
        }

        public Builder withRejectedExample(String rejectedExample) {
            if (rejectedExample == null) {
                throw new IllegalArgumentException("El ejemplo rechazado no puede ser nulo");
            }
            this.rejectedExample = rejectedExample;
            return this;
        }

        public DeterministicAutomaton build() {
            if (states.isEmpty()) {
                throw new IllegalStateException("Se requiere al menos un estado");
            }
            if (!states.contains(initialState)) {
                throw new IllegalStateException("El estado inicial debe pertenecer al conjunto de estados");
            }
            if (!states.containsAll(finalStates)) {
                throw new IllegalStateException("Todos los estados finales deben estar definidos en el conjunto de estados");
            }
            if (alphabet.isEmpty()) {
                throw new IllegalStateException("El alfabeto no puede estar vacío");
            }
            if (acceptedExample == null || rejectedExample == null) {
                throw new IllegalStateException("Se requieren ejemplos de cadena aceptada y rechazada");
            }
            transitions.forEach((origin, row) -> {
                if (!states.contains(origin)) {
                    throw new IllegalStateException("La transición hace referencia a un estado inexistente: " + origin);
                }
                row.forEach((symbol, destination) -> {
                    if (!alphabet.contains(symbol)) {
                        throw new IllegalStateException("El símbolo '" + symbol + "' no pertenece al alfabeto declarado");
                    }
                    if (!states.contains(destination)) {
                        throw new IllegalStateException("La transición desde " + origin + " apunta a un estado inexistente: " + destination);
                    }
                });
            });
            return new DeterministicAutomaton(this);
        }
    }
}
