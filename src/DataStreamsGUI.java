import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

public class DataStreamsGUI extends JFrame {

    private JTextArea originalArea;
    private JTextArea filteredArea;
    private JTextField searchField;

    private Path loadedFile;

    public DataStreamsGUI() {
        super("Data Streams Lab 09");

        // ----- GUI Layout -----
        originalArea = new JTextArea();
        filteredArea = new JTextArea();

        originalArea.setEditable(false);
        filteredArea.setEditable(false);

        JScrollPane scrollLeft = new JScrollPane(originalArea);
        JScrollPane scrollRight = new JScrollPane(filteredArea);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2));
        centerPanel.add(scrollLeft);
        centerPanel.add(scrollRight);

        searchField = new JTextField(20);

        JButton loadButton = new JButton("Load File");
        JButton searchButton = new JButton("Search");
        JButton quitButton = new JButton("Quit");

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Search: "));
        topPanel.add(searchField);
        topPanel.add(searchButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(loadButton);
        bottomPanel.add(quitButton);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // ----- Button Actions -----

        // Load File
        loadButton.addActionListener(e -> loadFile());

        // Search File
        searchButton.addActionListener(e -> searchFile());

        // Quit
        quitButton.addActionListener(e -> System.exit(0));

        // Window setup
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            loadedFile = chooser.getSelectedFile().toPath();

            try (Stream<String> lines = Files.lines(loadedFile)) {
                List<String> textLines = lines.toList();
                originalArea.setText(String.join("\n", textLines));
                filteredArea.setText("");  // clear filtered
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage());
            }
        }
    }

    private void searchFile() {
        if (loadedFile == null) {
            JOptionPane.showMessageDialog(this, "Load a file first.");
            return;
        }

        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a search string.");
            return;
        }

        try (Stream<String> lines = Files.lines(loadedFile)) {
            List<String> matches = lines
                    .filter(line -> line.toLowerCase().contains(keyword))  // STREAM + FILTER + LAMBDA
                    .toList();

            filteredArea.setText(String.join("\n", matches));

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error filtering file: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new DataStreamsGUI();
    }
}
