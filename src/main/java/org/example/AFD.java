package org.example;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.Set;

public class AFD {
    private final Map<String, String> transitions = new LinkedHashMap<>();
    private final Set<String> states = new LinkedHashSet<>();
    private final Set<Character> alphabet = new LinkedHashSet<>();
    private final Set<String> finalStates = new LinkedHashSet<>();
    private String initialState;

    public AFD(Map<String, Map<Character, String>> table, String initial, Set<String> finals) {
        Objects.requireNonNull(table, "Tabla de transicion");
        Objects.requireNonNull(initial, "Estado Inicial");
        Objects.requireNonNull(finals, "final states");

        table.forEach((state, row) -> {
            if (state == null) {
                return;
            }

            String cleanState = state.trim();
            if (!cleanState.isEmpty()) {
                states.add(cleanState);
            }

            if (row != null) {
                row.forEach((symbol, destination) -> addTransition(cleanState, symbol, destination));
            }
        });

        this.initialState = initial;
        states.add(initial);
        this.finalStates.addAll(finals);
        states.addAll(this.finalStates);
    }

    public AFD(String filePath) {
        Objects.requireNonNull(filePath, "file path");
        loadFromFile(new File(filePath));
    }

    public boolean accepts(String input) {
        Objects.requireNonNull(input, "input string");
        if (initialState == null) {
            throw new IllegalStateException("Initial state is not defined");
        }

        String current = initialState;
        for (char symbol : input.toCharArray()) {
            String next = transitions.get(key(current, symbol));
            if (next == null) {
                return false;
            }
            current = next;
        }

        return finalStates.contains(current);
    }

    private void loadFromFile(File file) {
        transitions.clear();
        states.clear();
        alphabet.clear();
        finalStates.clear();
        initialState = null;

        boolean readingTransitions = false;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    if (initialState != null && !finalStates.isEmpty() && !transitions.isEmpty()) {
                        break;
                    }
                    continue;
                }

                if (trimmed.toUpperCase(Locale.ROOT).startsWith("AFN")) {
                    if (!transitions.isEmpty()) {
                        break;
                    }
                    continue;
                }

                if (trimmed.startsWith("ESTADOS:")) {
                    for (String token : trimmed.substring(8).split(",")) {
                        String state = token.trim();
                        if (!state.isEmpty()) {
                            states.add(state);
                        }
                    }
                    readingTransitions = false;
                    continue;
                }

                if (trimmed.startsWith("ALFABETO:")) {
                    for (String token : trimmed.substring(9).split(",")) {
                        String symbolText = token.trim();
                        if (!symbolText.isEmpty()) {
                            alphabet.add(symbolText.charAt(0));
                        }
                    }
                    readingTransitions = false;
                    continue;
                }

                if (trimmed.startsWith("ESTADO_INICIAL:")) {
                    initialState = trimmed.substring(15).trim();
                    if (!initialState.isEmpty()) {
                        states.add(initialState);
                    }
                    readingTransitions = false;
                    continue;
                }

                if (trimmed.startsWith("ESTADOS_FINALES:")) {
                    for (String token : trimmed.substring(16).split(",")) {
                        String state = token.trim();
                        if (!state.isEmpty()) {
                            finalStates.add(state);
                            states.add(state);
                        }
                    }
                    readingTransitions = false;
                    continue;
                }

                if (trimmed.startsWith("TRANSICIONES")) {
                    readingTransitions = true;
                    continue;
                }

                if (readingTransitions) {
                    String[] parts = trimmed.split(",");
                    if (parts.length == 3) {
                        String origin = parts[0].trim();
                        String symbolText = parts[1].trim();
                        String destination = parts[2].trim();
                        if (!origin.isEmpty() && !symbolText.isEmpty() && !destination.isEmpty()) {
                            addTransition(origin, symbolText.charAt(0), destination);
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read file " + file.getAbsolutePath(), e);
        }

        if (initialState == null || initialState.isEmpty()) {
            throw new IllegalStateException("Missing ESTADO_INICIAL in file");
        }

        if (finalStates.isEmpty()) {
            throw new IllegalStateException("Missing ESTADOS_FINALES in file");
        }
    }

    private void addTransition(String from, char symbol, String to) {
        Objects.requireNonNull(from, "origin state");
        Objects.requireNonNull(to, "destination state");
        String origin = from.trim();
        String destination = to.trim();
        if (origin.isEmpty() || destination.isEmpty()) {
            throw new IllegalArgumentException("State names cannot be empty");
        }

        transitions.put(key(origin, symbol), destination);
        states.add(origin);
        states.add(destination);
        alphabet.add(symbol);
    }

    private static String key(String state, char symbol) {
        return state + ":" + symbol;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("States: ").append(states).append(System.lineSeparator());
        builder.append("Alphabet: ").append(alphabet).append(System.lineSeparator());
        builder.append("Initial: ").append(initialState).append(System.lineSeparator());
        builder.append("Finals: ").append(finalStates).append(System.lineSeparator());
        builder.append("Transitions:");
        transitions.forEach((key, value) -> builder.append(System.lineSeparator()).append("  ").append(key).append(" -> ").append(value));
        return builder.toString();
    }

    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "test.txt";
        AFD automaton = new AFD(file);

        System.out.println("Loaded automaton from file \"" + file + "\":");
        System.out.println(automaton);

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (true) {
                System.out.print("Enter a string to evaluate (empty to exit): ");
                String input = scanner.nextLine();
                if (input.isEmpty()) {
                    break;
                }

                boolean accepted = automaton.accepts(input);
                System.out.println(accepted ? "ACCEPTED" : "REJECTED");
            }
        }
    }
}