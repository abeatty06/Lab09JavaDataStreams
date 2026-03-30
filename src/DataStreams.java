import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataStreams extends JFrame {

    private JTextArea originalArea;
    private JTextArea filteredArea;
    private JTextField searchField;

    private Path loadedFilePath = null;

    public DataStreams() {
        super("Lab 09 – Java Data Streams");

        // --- GUI COMPONENTS ---
        originalArea = new JTextArea();
        filteredArea = new JTextArea();
        searchField = new JTextField(20);

        originalArea.setEditable(false);
        filteredArea.setEditable(false);

        JScrollPane leftScroll = new JScrollPane(originalArea);
        JScrollPane rightScroll = new JScrollPane(filteredArea);

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);

        JButton loadBtn = new JButton("Load File");
        JButton searchBtn = new JButton("Search");
        JButton quitBtn = new JButton("Quit");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loadBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(quitBtn);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2));
        centerPanel.add(leftScroll);
        centerPanel.add(rightScroll);
        add(centerPanel, BorderLayout.CENTER);

        add(buttonPanel, BorderLayout.SOUTH);

        // --- BUTTON ACTIONS ---
        loadBtn.addActionListener(this::loadFile);
        searchBtn.addActionListener(this::searchFile);
        quitBtn.addActionListener(e -> System.exit(0));

        // --- WINDOW SETTINGS ---
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void loadFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            loadedFilePath = chooser.getSelectedFile().toPath();

            try (Stream<String> lines = Files.lines(
                    loadedFilePath,
                    Charset.forName("Windows-1252")   // FIX FOR MALFORMED INPUT
            )) {
                List<String> allLines = lines.collect(Collectors.toList());
                originalArea.setText(String.join("\n", allLines));
                filteredArea.setText(""); // clear previous results
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error loading file: " + ex.getMessage());
            }
        }
    }

    private void searchFile(ActionEvent e) {
        if (loadedFilePath == null) {
            JOptionPane.showMessageDialog(this,
                    "Load a file first!");
            return;
        }

        String search = searchField.getText().trim();

        if (search.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter a search string.");
            return;
        }

        try (Stream<String> lines = Files.lines(
                loadedFilePath,
                Charset.forName("Windows-1252")   // FIX FOR MALFORMED INPUT
        )) {

            // --- REQUIRED STREAM + FILTER + LAMBDA ---
            List<String> matches = lines
                    .filter(line -> line.toLowerCase().contains(search.toLowerCase()))
                    .collect(Collectors.toList());

            filteredArea.setText(String.join("\n", matches));

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error searching file: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DataStreams::new);
    }
}
