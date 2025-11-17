import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductMaker extends JFrame {
    private JTextField idField, nameField, descField, costField, countField;
    private JButton addButton, quitButton;
    private RandomAccessFile raf;
    private int recordCount = 0;

    public RandProductMaker() {
        setTitle("Random Access Product Maker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 300);
        setLayout(new GridLayout(6, 2, 5, 5));

        // Labels + fields
        add(new JLabel("ID (6 chars):"));
        idField = new JTextField();
        add(idField);

        add(new JLabel("Name (35 chars):"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Description (75 chars):"));
        descField = new JTextField();
        add(descField);

        add(new JLabel("Cost:"));
        costField = new JTextField();
        add(costField);

        add(new JLabel("Record Count:"));
        countField = new JTextField("0");
        countField.setEditable(false);
        add(countField);

        addButton = new JButton("Add Record");
        quitButton = new JButton("Quit");
        add(addButton);
        add(quitButton);

        // Open (or create) the RAF file
        try {
            raf = new RandomAccessFile("products.dat", "rw");
            recordCount = (int)(raf.length() / Product.RECORD_SIZE);
            countField.setText(String.valueOf(recordCount));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error opening file: " + ex.getMessage());
        }

        // Add button listener
        addButton.addActionListener(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();
            double cost;
            try {
                cost = Double.parseDouble(costField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid cost.");
                return;
            }
            if (id.isEmpty() || name.isEmpty() || desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields must be filled.");
                return;
            }
            // Pad ID to length 6
            if (id.length() > Product.ID_SIZE) {
                id = id.substring(0, Product.ID_SIZE);
            }

            // Write to end of file
            try {
                raf.seek(recordCount * Product.RECORD_SIZE);
                Product p = new Product(id, name, desc, cost);
                p.writeToRAF(raf);
                recordCount++;
                countField.setText(String.valueOf(recordCount));
                // Clear fields
                idField.setText("");
                nameField.setText("");
                descField.setText("");
                costField.setText("");
            } catch (IOException ex2) {
                JOptionPane.showMessageDialog(this, "Error writing record: " + ex2.getMessage());
            }
        });

        // Quit button
        quitButton.addActionListener(e -> {
            try { raf.close(); } catch (Exception ignored) {}
            System.exit(0);
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RandProductMaker::new);
    }
}