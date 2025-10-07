package org.example.automata;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutomatonLoaderTest {

    @Test
    void loadExamplesReturnsTenAutomata() {
        List<DeterministicAutomaton> automata = AutomatonLoader.loadExamples();
        assertEquals(10, automata.size(), "Se esperaban 10 autómatas de ejemplo");
    }

    @Test
    void examplesRespectSampleChains() {
        List<DeterministicAutomaton> automata = AutomatonLoader.loadExamples();
        for (DeterministicAutomaton automaton : automata) {
            String acceptedExample = automaton.getAcceptedExample();
            String rejectedExample = automaton.getRejectedExample();
            assertNotNull(acceptedExample, "El autómata " + automaton.getName() + " no tiene cadena aceptada configurada");
            assertNotNull(rejectedExample, "El autómata " + automaton.getName() + " no tiene cadena rechazada configurada");

            AutomatonRun acceptedRun = automaton.evaluate(acceptedExample);
            assertTrue(acceptedRun.isAccepted(), "La cadena aceptada de " + automaton.getName() + " debería ser válida");

            AutomatonRun rejectedRun = automaton.evaluate(rejectedExample);
            assertFalse(rejectedRun.isAccepted(), "La cadena rechazada de " + automaton.getName() + " no debería ser aceptada");
        }
    }
}
