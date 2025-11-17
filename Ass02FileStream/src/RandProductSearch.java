import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductSearch extends JFrame {
    private JTextField searchField;
    private JTextArea resultArea;
    private JButton searchButton, quitButton;
    private RandomAccessFile raf;

    public RandProductSearch() {
        setTitle("Random Access Product Search");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setLayout(new BorderLayout(5,5));

        JPanel top = new JPanel();
        top.add(new JLabel("Search Name Contains:"));
        searchField = new JTextField(20);
        top.add(searchField);
        searchButton = new JButton("Search");
        quitButton = new JButton("Quit");
        top.add(searchButton);
        top.add(quitButton);
        add(top, BorderLayout.NORTH);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        // Open RAF
        try {
            raf = new RandomAccessFile("products.dat", "r");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error opening file: " + ex.getMessage());
        }

        // Search action
        searchButton.addActionListener(e -> {
            String key = searchField.getText().trim().toLowerCase();
            if (key.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a search string.");
                return;
            }
            resultArea.setText("");
            try {
                long nRecords = raf.length() / Product.RECORD_SIZE;
                for (int i = 0; i < nRecords; i++) {
                    raf.seek(i * Product.RECORD_SIZE);
                    Product p = Product.readFromRAF(raf);
                    if (p.getName().toLowerCase().contains(key)) {
                        resultArea.append(p + "\n");
                    }
                }
            } catch (IOException ex2) {
                JOptionPane.showMessageDialog(this, "Error reading records: " + ex2.getMessage());
            }
        });

        // Quit
        quitButton.addActionListener(e -> {
            try { raf.close(); } catch (Exception ignored) {}
            System.exit(0);
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RandProductSearch::new);
    }
}
