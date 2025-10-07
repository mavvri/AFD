package org.example.automata;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Carga definiciones de autómatas deterministas desde archivos de texto.
 */
public final class AutomatonLoader {
    private AutomatonLoader() {
    }

    public static List<DeterministicAutomaton> load(File file) {
        Objects.requireNonNull(file, "El archivo no puede ser nulo");
        if (!file.isFile()) {
            throw new IllegalArgumentException("No se encontró el archivo: " + file.getAbsolutePath());
        }
        try (InputStream stream = new FileInputStream(file)) {
            return parse(stream, file.getName());
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer el archivo: " + file.getAbsolutePath(), ex);
        }
    }

    public static List<DeterministicAutomaton> loadExamples() {
        String resourcePath = "/automatas/ejemplos.afd";
        InputStream stream = AutomatonLoader.class.getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new IllegalStateException("No se encontró el recurso de ejemplos: " + resourcePath);
        }
        try (InputStream resourceStream = stream) {
            return parse(resourceStream, "ejemplos.afd");
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer el recurso de ejemplos", ex);
        }
    }

    private static List<DeterministicAutomaton> parse(InputStream stream, String sourceName) throws IOException {
        List<DeterministicAutomaton> automata = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            ParserState state = null;
            boolean readingTransitions = false;
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                if ("---".equals(trimmed)) {
                    if (state != null) {
                        automata.add(state.build(sourceName));
                        state = null;
                    }
                    readingTransitions = false;
                    continue;
                }

                if (trimmed.startsWith("AFD:")) {
                    if (state != null) {
                        automata.add(state.build(sourceName));
                    }
                    String name = trimmed.substring(4).trim();
                    if (name.isEmpty()) {
                        throw new IllegalArgumentException("El archivo " + sourceName + " contiene un autómata sin nombre en la línea " + lineNumber);
                    }
                    state = new ParserState(name);
                    readingTransitions = false;
                    continue;
                }

                if (state == null) {
                    throw new IllegalArgumentException("El archivo " + sourceName + " contiene contenido inesperado antes de definir un autómata (línea " + lineNumber + ")");
                }

                if (trimmed.startsWith("ESTADOS:")) {
                    readingTransitions = false;
                    state.parseStates(trimmed.substring(8), sourceName, lineNumber);
                    continue;
                }

                if (trimmed.startsWith("ALFABETO:")) {
                    readingTransitions = false;
                    state.parseAlphabet(trimmed.substring(9), sourceName, lineNumber);
                    continue;
                }

                if (trimmed.startsWith("ESTADO_INICIAL:")) {
                    readingTransitions = false;
                    state.setInitialState(trimmed.substring(15).trim(), sourceName, lineNumber);
                    continue;
                }

                if (trimmed.startsWith("ESTADOS_FINALES:")) {
                    readingTransitions = false;
                    state.parseFinalStates(trimmed.substring(16), sourceName, lineNumber);
                    continue;
                }

                if (trimmed.startsWith("EJEMPLO_ACEPTA:")) {
                    readingTransitions = false;
                    state.setAcceptedExample(trimmed.substring(15), sourceName, lineNumber);
                    continue;
                }

                if (trimmed.startsWith("EJEMPLO_RECHAZA:")) {
                    readingTransitions = false;
                    state.setRejectedExample(trimmed.substring(16), sourceName, lineNumber);
                    continue;
                }

                if (trimmed.startsWith("TRANSICIONES")) {
                    readingTransitions = true;
                    continue;
                }

                if (readingTransitions) {
                    state.parseTransition(trimmed, sourceName, lineNumber);
                    continue;
                }

                throw new IllegalArgumentException("Etiqueta desconocida en la línea " + lineNumber + " del archivo " + sourceName + ": " + trimmed);
            }

            if (state != null) {
                automata.add(state.build(sourceName));
            }
        }

        if (automata.isEmpty()) {
            throw new IllegalStateException("El origen " + sourceName + " no contiene definiciones de autómatas");
        }

        return automata;
    }

    private static final class ParserState {
        private final DeterministicAutomaton.Builder builder;
        private final Set<String> states = new LinkedHashSet<>();
        private final Set<Character> alphabet = new LinkedHashSet<>();
        private final Set<String> finals = new LinkedHashSet<>();
        private final Map<String, Map<Character, String>> transitions = new LinkedHashMap<>();

        private ParserState(String name) {
            this.builder = DeterministicAutomaton.builder(name);
        }

        private void parseStates(String rawStates, String sourceName, int lineNumber) {
            states.clear();
            for (String token : rawStates.split(",")) {
                String value = token.trim();
                if (!value.isEmpty()) {
                    states.add(value);
                }
            }
            if (states.isEmpty()) {
                throw new IllegalArgumentException("No se definieron estados en la línea " + lineNumber + " del archivo " + sourceName);
            }
        }

        private void parseAlphabet(String rawAlphabet, String sourceName, int lineNumber) {
            alphabet.clear();
            for (String token : rawAlphabet.split(",")) {
                String value = token.trim();
                if (!value.isEmpty()) {
                    if (value.length() != 1) {
                        throw new IllegalArgumentException("El símbolo \"" + value + "\" debe tener exactamente un carácter (archivo " + sourceName + ", línea " + lineNumber + ")");
                    }
                    alphabet.add(value.charAt(0));
                }
            }
            if (alphabet.isEmpty()) {
                throw new IllegalArgumentException("No se definió alfabeto en la línea " + lineNumber + " del archivo " + sourceName);
            }
        }

        private void setInitialState(String value, String sourceName, int lineNumber) {
            String trimmed = value.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("El estado inicial no puede estar vacío (archivo " + sourceName + ", línea " + lineNumber + ")");
            }
            builder.withInitialState(trimmed);
        }

        private void parseFinalStates(String rawFinals, String sourceName, int lineNumber) {
            finals.clear();
            for (String token : rawFinals.split(",")) {
                String value = token.trim();
                if (!value.isEmpty()) {
                    finals.add(value);
                }
            }
            if (finals.isEmpty()) {
                throw new IllegalArgumentException("Se requiere al menos un estado final (archivo " + sourceName + ", línea " + lineNumber + ")");
            }
        }

        private void setAcceptedExample(String rawValue, String sourceName, int lineNumber) {
            builder.withAcceptedExample(rawValue.trim());
        }

        private void setRejectedExample(String rawValue, String sourceName, int lineNumber) {
            builder.withRejectedExample(rawValue.trim());
        }

        private void parseTransition(String rawTransition, String sourceName, int lineNumber) {
            String[] parts = rawTransition.split(",");
            if (parts.length != 3) {
                throw new IllegalArgumentException("La transición debe tener tres elementos separados por comas (archivo " + sourceName + ", línea " + lineNumber + ")");
            }
            String origin = parts[0].trim();
            String symbolText = parts[1].trim();
            String destination = parts[2].trim();
            if (origin.isEmpty() || destination.isEmpty() || symbolText.isEmpty()) {
                throw new IllegalArgumentException("Los elementos de la transición no pueden estar vacíos (archivo " + sourceName + ", línea " + lineNumber + ")");
            }
            if (symbolText.length() != 1) {
                throw new IllegalArgumentException("El símbolo de transición debe ser un único carácter (archivo " + sourceName + ", línea " + lineNumber + ")");
            }
            char symbol = symbolText.charAt(0);
            Map<Character, String> row = transitions.get(origin);
            if (row == null) {
                row = new LinkedHashMap<>();
                transitions.put(origin, row);
            }
            row.put(symbol, destination);
        }

        private DeterministicAutomaton build(String sourceName) {
            if (states.isEmpty()) {
                throw new IllegalArgumentException("No se definieron estados para un autómata en el archivo " + sourceName);
            }
            builder.withStates(states);
            builder.withAlphabet(alphabet);
            builder.withFinalStates(finals);
            builder.withTransitions(transitions);
            try {
                return builder.build();
            } catch (IllegalStateException ex) {
                throw new IllegalArgumentException("Error al construir el autómata desde " + sourceName + ": " + ex.getMessage(), ex);
            }
        }
    }
}
