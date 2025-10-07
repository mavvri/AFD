package org.example.ui;

import org.example.automata.AutomatonLoader;
import org.example.automata.AutomatonRun;
import org.example.automata.DeterministicAutomaton;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.JFileChooser;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Ventana principal para la exploración y ejecución de autómatas deterministas.
 */
public final class AutomatonFrame extends JFrame {
    private final JLabel sourceLabel = new JLabel("Fuente actual: ejemplos integrados");
    private final DefaultComboBoxModel<DeterministicAutomaton> automatonModel = new DefaultComboBoxModel<>();
    private final JComboBox<DeterministicAutomaton> automatonCombo = new JComboBox<>(automatonModel);
    private final JTextArea detailsArea = new JTextArea();
    private final JLabel acceptedSampleLabel = new JLabel("Cadena aceptada de ejemplo: ");
    private final JLabel rejectedSampleLabel = new JLabel("Cadena rechazada de ejemplo: ");
    private final JTextField inputField = new JTextField();
    private final JTextArea logArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("Resultado pendiente", SwingConstants.LEFT);
    private final StringBuilder history = new StringBuilder();

    private List<DeterministicAutomaton> currentAutomata = new ArrayList<>();

    public AutomatonFrame() {
        super("Procesador de AFD deterministas");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        setMinimumSize(new Dimension(980, 620));
        initComponents();
        loadExamples();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(new EmptyBorder(12, 12, 0, 12));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton selectFileButton = new JButton("Seleccionar archivo...");
    selectFileButton.addActionListener(this::handleChooseFile);
    JButton loadExamplesButton = new JButton("Recargar ejemplos integrados");
    loadExamplesButton.addActionListener(this::handleReloadExamples);
        buttonPanel.add(selectFileButton);
        buttonPanel.add(loadExamplesButton);

        sourceLabel.setFont(sourceLabel.getFont().deriveFont(Font.BOLD));

        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(sourceLabel, BorderLayout.CENTER);
        return topPanel;
    }

    private JSplitPane buildCenterPanel() {
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBorder(new EmptyBorder(0, 12, 12, 6));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new javax.swing.BoxLayout(formPanel, javax.swing.BoxLayout.Y_AXIS));

        JLabel automatonLabel = new JLabel("Autómata disponible:");
        automatonLabel.setAlignmentX(LEFT_ALIGNMENT);
        automatonCombo.setAlignmentX(LEFT_ALIGNMENT);
    automatonCombo.addActionListener(this::handleAutomatonChange);

        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailsArea.setOpaque(false);

        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        detailsScroll.setBorder(javax.swing.BorderFactory.createTitledBorder("Descripción"));
        detailsScroll.setAlignmentX(LEFT_ALIGNMENT);
        detailsScroll.setPreferredSize(new Dimension(320, 220));

        acceptedSampleLabel.setAlignmentX(LEFT_ALIGNMENT);
        rejectedSampleLabel.setAlignmentX(LEFT_ALIGNMENT);

        JPanel inputPanel = new JPanel(new BorderLayout(6, 4));
        inputPanel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel inputLabel = new JLabel("Cadena a procesar:");
        inputPanel.add(inputLabel, BorderLayout.NORTH);
        inputField.setColumns(20);
        inputPanel.add(inputField, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton processButton = new JButton("Procesar cadena");
    processButton.addActionListener(this::handleProcess);
        JButton runAcceptedButton = new JButton("Probar cadena aceptada");
    runAcceptedButton.addActionListener(this::handleRunAccepted);
        JButton runRejectedButton = new JButton("Probar cadena rechazada");
    runRejectedButton.addActionListener(this::handleRunRejected);
        buttonsPanel.add(processButton);
        buttonsPanel.add(runAcceptedButton);
        buttonsPanel.add(runRejectedButton);
        buttonsPanel.setAlignmentX(LEFT_ALIGNMENT);

        formPanel.add(automatonLabel);
        formPanel.add(javax.swing.Box.createVerticalStrut(4));
        formPanel.add(automatonCombo);
        formPanel.add(javax.swing.Box.createVerticalStrut(10));
        formPanel.add(detailsScroll);
        formPanel.add(javax.swing.Box.createVerticalStrut(10));
        formPanel.add(acceptedSampleLabel);
        formPanel.add(javax.swing.Box.createVerticalStrut(4));
        formPanel.add(rejectedSampleLabel);
        formPanel.add(javax.swing.Box.createVerticalStrut(12));
        formPanel.add(inputPanel);
        formPanel.add(javax.swing.Box.createVerticalStrut(8));
        formPanel.add(buttonsPanel);

        leftPanel.add(formPanel, BorderLayout.CENTER);

        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(javax.swing.BorderFactory.createTitledBorder("Bitácora de procesamiento"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, logScroll);
        splitPane.setResizeWeight(0.38);
        splitPane.setBorder(new EmptyBorder(0, 6, 12, 12));
        return splitPane;
    }

    private JPanel buildBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(new EmptyBorder(0, 12, 12, 12));
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD));
        statusLabel.setForeground(new Color(0x37474F));
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        return bottomPanel;
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar archivo de autómatas");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto", "txt", "afd", "csv"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            try {
                List<DeterministicAutomaton> automata = AutomatonLoader.load(selectedFile);
                setAutomata(automata, "Archivo: " + selectedFile.getName());
            } catch (RuntimeException ex) {
                showError("No se pudo cargar el archivo seleccionado.\n" + ex.getMessage());
            }
        }
    }

    private void loadExamples() {
        try {
            List<DeterministicAutomaton> automata = AutomatonLoader.loadExamples();
            setAutomata(automata, "Fuente actual: ejemplos integrados");
        } catch (RuntimeException ex) {
            showError("No se pudieron cargar los ejemplos integrados.\n" + ex.getMessage());
        }
    }

    private void setAutomata(List<DeterministicAutomaton> automata, String sourceDescription) {
        Objects.requireNonNull(automata, "La lista de autómatas no puede ser nula");
        currentAutomata = new ArrayList<>(automata);
        automatonModel.removeAllElements();
        currentAutomata.forEach(automatonModel::addElement);
        history.setLength(0);
        logArea.setText("");
        statusLabel.setText("Resultado pendiente");
        statusLabel.setForeground(new Color(0x37474F));
        inputField.setText("");

        if (!currentAutomata.isEmpty()) {
            automatonCombo.setSelectedIndex(0);
        }

        sourceLabel.setText(sourceDescription);
        updateDetails();
    }

    private void updateDetails() {
        DeterministicAutomaton automaton = (DeterministicAutomaton) automatonCombo.getSelectedItem();
        if (automaton == null) {
            detailsArea.setText("No hay autómatas cargados.");
            acceptedSampleLabel.setText("Cadena aceptada de ejemplo: n/d");
            rejectedSampleLabel.setText("Cadena rechazada de ejemplo: n/d");
            inputField.setEnabled(false);
            return;
        }

        inputField.setEnabled(true);
        detailsArea.setText(formatDetails(automaton));
        acceptedSampleLabel.setText("Cadena aceptada de ejemplo: " + formatExample(automaton.getAcceptedExample()));
        rejectedSampleLabel.setText("Cadena rechazada de ejemplo: " + formatExample(automaton.getRejectedExample()));
    }

    private String formatDetails(DeterministicAutomaton automaton) {
        Set<String> states = automaton.getStates();
        Set<Character> alphabet = automaton.getAlphabet();
        Set<String> finalStates = automaton.getFinalStates();
        return "Estados: " + states
                + System.lineSeparator() + "Alfabeto: " + alphabet.stream().map(String::valueOf).collect(Collectors.joining(", "))
                + System.lineSeparator() + "Estado inicial: " + automaton.getInitialState()
                + System.lineSeparator() + "Estados de aceptación: " + finalStates;
    }

    private String formatExample(String example) {
        return example == null || example.isEmpty() ? "(cadena vacía)" : example;
    }

    private void processInput() {
        DeterministicAutomaton automaton = (DeterministicAutomaton) automatonCombo.getSelectedItem();
        if (automaton == null) {
            showWarning("Selecciona un autómata antes de procesar una cadena.");
            return;
        }
        String input = inputField.getText();
        if (input == null) {
            input = "";
        }
        AutomatonRun run = automaton.evaluate(input);
        appendRun(run);
        updateStatus(run);
    }

    private void runExample(boolean accepted) {
        DeterministicAutomaton automaton = (DeterministicAutomaton) automatonCombo.getSelectedItem();
        if (automaton == null) {
            showWarning("Selecciona un autómata para ejecutar los ejemplos.");
            return;
        }
        String sample = accepted ? automaton.getAcceptedExample() : automaton.getRejectedExample();
        if (sample == null) {
            showWarning("No hay cadena de ejemplo disponible.");
            return;
        }
        inputField.setText(sample);
        processInput();
    }

    private void appendRun(AutomatonRun run) {
        if (history.length() > 0) {
            history.append(System.lineSeparator()).append(System.lineSeparator());
        }
        for (String line : run.toLogLines()) {
            history.append(line).append(System.lineSeparator());
        }
        logArea.setText(history.toString());
        logArea.setCaretPosition(history.length());
    }

    private void updateStatus(AutomatonRun run) {
        if (run.isAccepted()) {
            statusLabel.setText("Resultado: cadena aceptada");
            statusLabel.setForeground(new Color(0x2E7D32));
        } else {
            statusLabel.setText("Resultado: cadena rechazada");
            statusLabel.setForeground(new Color(0xC62828));
        }
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void handleChooseFile(@SuppressWarnings("unused") ActionEvent event) {
        chooseFile();
    }

    private void handleReloadExamples(@SuppressWarnings("unused") ActionEvent event) {
        loadExamples();
    }

    private void handleAutomatonChange(@SuppressWarnings("unused") ActionEvent event) {
        updateDetails();
    }

    private void handleProcess(@SuppressWarnings("unused") ActionEvent event) {
        processInput();
    }

    private void handleRunAccepted(@SuppressWarnings("unused") ActionEvent event) {
        runExample(true);
    }

    private void handleRunRejected(@SuppressWarnings("unused") ActionEvent event) {
        runExample(false);
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Si falla la configuración del Look&Feel se continua con el predeterminado.
            }
            AutomatonFrame frame = new AutomatonFrame();
            frame.setVisible(true);
        });
    }
}
