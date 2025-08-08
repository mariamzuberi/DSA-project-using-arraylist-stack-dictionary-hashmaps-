package computer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class InventoryGUI extends JFrame {
    private Inventory inventory;
    private JTable computerTable;
    private JTextField nameField;
    private JTextField priceField;
    private DefaultTableModel tableModel;

    public InventoryGUI() {
        inventory = new Inventory(10);
        createUI();
    }

    private void createUI() {
        setTitle("Advanced Computer Inventory");
        setSize(1200, 600);
        setResizable(false); // Make the window size permanent
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Add gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(0, 0, Color.LIGHT_GRAY, getWidth(), getHeight(), Color.WHITE);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        setContentPane(mainPanel);

        // Create and customize table for displaying inventory
        String[] columnNames = {"Name", "Price"};
        tableModel = new DefaultTableModel(columnNames, 0);
        computerTable = new JTable(tableModel);
        computerTable.setFillsViewportHeight(true);
        computerTable.setBackground(Color.WHITE);
        computerTable.setForeground(Color.BLACK);

        // Set alternating row colors
        computerTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(row % 2 == 0 ? Color.LIGHT_GRAY : Color.WHITE);
                return c;
            }
        });

        // Customize table header
        JTableHeader tableHeader = computerTable.getTableHeader();
        tableHeader.setFont(new Font("Arial", Font.BOLD, 14));
        tableHeader.setBackground(Color.DARK_GRAY);
        tableHeader.setForeground(Color.WHITE);

        JScrollPane tableScrollPane = new JScrollPane(computerTable);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        // Create and customize input fields and buttons
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        inputPanel.setOpaque(false);

        nameField = new JTextField(15);
        nameField.setBackground(Color.WHITE);
        nameField.setForeground(Color.BLACK);
        nameField.setToolTipText("Enter the name of the computer");

        priceField = new JTextField(15);
        priceField.setBackground(Color.WHITE);
        priceField.setForeground(Color.BLACK);
        priceField.setToolTipText("Enter the price of the computer");

        JButton addButton = new JButton("Add Computer");
        JButton removeButton = new JButton("Remove Computer");
        JButton updateButton = new JButton("Update Computer");
        JButton searchButton = new JButton("Search Computer");
        JButton sortButton = new JButton("Sort by Price");
        JButton stackViewButton = new JButton("View Stack");

        // Set consistent button styles
        Color buttonColor = new Color(211, 211, 211);  // Light grey color
        Color buttonTextColor = Color.BLACK;  // Black text for better contrast

        JButton[] buttons = {addButton, removeButton, updateButton, searchButton, sortButton, stackViewButton};
        for (JButton button : buttons) {
            button.setBackground(buttonColor);  // Apply light grey background
            button.setForeground(buttonTextColor);  // Apply black text
            button.setFocusPainted(false);
            button.setFont(new Font("Arial", Font.BOLD, 12));
        }

        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Price:"));
        inputPanel.add(priceField);
        inputPanel.add(addButton);
        inputPanel.add(removeButton);
        inputPanel.add(updateButton);
        inputPanel.add(searchButton);
        inputPanel.add(sortButton);
        inputPanel.add(stackViewButton);

        mainPanel.add(inputPanel, BorderLayout.SOUTH);

        // Action listeners
        addButton.addActionListener(this::addComputer);
        removeButton.addActionListener(this::removeComputer);
        updateButton.addActionListener(this::updateComputer);
        searchButton.addActionListener(this::searchComputer);
        sortButton.addActionListener(this::sortInventory);
        stackViewButton.addActionListener(this::viewStack);
    }

    private void addComputer(ActionEvent e) {
        String name = nameField.getText();
        try {
            double price = Double.parseDouble(priceField.getText());
            Computer computer = new Computer(name, price);
            inventory.addComputer(computer);
            updateTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price. Please enter a number.");
        }
    }

    private void removeComputer(ActionEvent e) {
        String name = nameField.getText();
        inventory.removeComputer(name);
        updateTable();
    }

    private void updateComputer(ActionEvent e) {
        String name = nameField.getText();
        try {
            double newPrice = Double.parseDouble(priceField.getText());
            Computer existingComputer = inventory.searchByName(name);
            if (existingComputer != null) {
                inventory.removeComputer(name);
                Computer updatedComputer = new Computer(name, newPrice);
                inventory.addComputer(updatedComputer);
                updateTable();
                JOptionPane.showMessageDialog(this, "Computer updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Computer not found: " + name);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price. Please enter a number.");
        }
    }

    private void searchComputer(ActionEvent e) {
        String name = nameField.getText();
        Computer computer = inventory.searchByName(name);
        if (computer != null) {
            JOptionPane.showMessageDialog(this, "Found: " + computer);
        } else {
            JOptionPane.showMessageDialog(this, "Computer not found: " + name);
        }
    }

    private void sortInventory(ActionEvent e) {
        inventory.sortByPrice();
        updateTable();
    }

    private void viewStack(ActionEvent e) {
        StringBuilder stackList = new StringBuilder("Stack Inventory:\n");
        for (Computer computer : inventory.getStackInventory()) {
            stackList.append(computer).append("\n");
        }
        JOptionPane.showMessageDialog(this, stackList.toString());
    }

    private void updateTable() {
        tableModel.setRowCount(0); // Clear the table
        for (Computer computer : inventory.getInventory()) {
            if (computer != null) {
                tableModel.addRow(new Object[]{computer.getName(), computer.getPrice()});
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InventoryGUI gui = new InventoryGUI();
            gui.setVisible(true);
        });
    }
}