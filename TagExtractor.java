import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

public class TagExtractor extends JFrame {
    private JButton selectTextFile, selectStopFile, process, save;
    private JTextArea displayArea;
    private JScrollPane scrollPane;
    private JLabel fileNameLabel;
    private JFileChooser fileChooser;
    private File textFile, stopFile;
    private Map<String, Integer> tagFreq;

    public TagExtractor() {
        setTitle("Tag Extractor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top panel for buttons
        JPanel topPanel = new JPanel();
        selectTextFile = new JButton("Select Text File");
        selectStopFile = new JButton("Select Stop Words File");
        process = new JButton("Process");
        save = new JButton("Save Results");
        topPanel.add(selectTextFile);
        topPanel.add(selectStopFile);
        topPanel.add(process);
        topPanel.add(save);
        add(topPanel, BorderLayout.NORTH);

        // Center for display
        displayArea = new JTextArea(20, 50);
        displayArea.setEditable(false);
        scrollPane = new JScrollPane(displayArea);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom for file name
        fileNameLabel = new JLabel("No file selected");
        add(fileNameLabel, BorderLayout.SOUTH);

        // File chooser
        fileChooser = new JFileChooser();

        // Action listeners
        selectTextFile.addActionListener(e -> selectFile(true));
        selectStopFile.addActionListener(e -> selectFile(false));
        process.addActionListener(e -> processFiles());
        save.addActionListener(e -> saveResults());

        pack();
        setVisible(true);
    }

    private void selectFile(boolean isText) {
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            if (isText) {
                textFile = fileChooser.getSelectedFile();
                fileNameLabel.setText("Selected: " + textFile.getName());
            } else {
                stopFile = fileChooser.getSelectedFile();
            }
        }
    }

    private void processFiles() {
        if (textFile == null || stopFile == null) {
            JOptionPane.showMessageDialog(this, "Please select both files.");
            return;
        }
        try {
            // Read stop words
            Set<String> stopWords = new HashSet<>();
            BufferedReader br = new BufferedReader(new FileReader(stopFile));
            String line;
            while ((line = br.readLine()) != null) {
                stopWords.add(line.trim().toLowerCase());
            }
            br.close();

            // Read text file and count frequencies
            Map<String, Integer> freq = new HashMap<>();
            br = new BufferedReader(new FileReader(textFile));
            while ((line = br.readLine()) != null) {
                String[] words = line.split("\\W+");
                for (String word : words) {
                    word = word.toLowerCase();
                    if (!word.isEmpty() && !stopWords.contains(word)) {
                        freq.put(word, freq.getOrDefault(word, 0) + 1);
                    }
                }
            }
            br.close();

            tagFreq = freq;

            // Display results
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, Integer> entry : freq.entrySet()) {
                sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
            displayArea.setText(sb.toString());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error processing files: " + e.getMessage());
        }
    }

    private void saveResults() {
        if (tagFreq == null) {
            JOptionPane.showMessageDialog(this, "No results to save.");
            return;
        }
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File saveFile = fileChooser.getSelectedFile();
            try {
                PrintWriter pw = new PrintWriter(new FileWriter(saveFile));
                for (Map.Entry<String, Integer> entry : tagFreq.entrySet()) {
                    pw.println(entry.getKey() + ": " + entry.getValue());
                }
                pw.close();
                JOptionPane.showMessageDialog(this, "Results saved.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error saving: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TagExtractor::new);
    }
}
