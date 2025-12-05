package com.aadin.addressbook.ui;

import com.aadin.addressbook.model.Contact;
import com.aadin.addressbook.service.ContactManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private ContactManager contactManager;

    private JTable contactTable;
    private DefaultTableModel tableModel;

    private JTextField nameField;
    private JTextField phoneField;
    private JTextField emailField;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;

    public MainFrame() {
        // create manager and load contacts
        contactManager = new ContactManager();

        // build window
        initComponents();
        initLayout();
        initListeners();
        loadContactsIntoTable();
    }

    private void initComponents() {
        setTitle("Address Book");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(null); // center window

        // Table + model
        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Phone", "Email"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // make table read-only
            }
        };
        contactTable = new JTable(tableModel);
        contactTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Input fields
        nameField = new JTextField(20);
        phoneField = new JTextField(15);
        emailField = new JTextField(20);

        // Buttons
        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
    }

    private void initLayout() {
        setLayout(new BorderLayout());

        // center: table
        JScrollPane scrollPane = new JScrollPane(contactTable);
        add(scrollPane, BorderLayout.CENTER);

        // bottom: form + buttons
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // row 0: name
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Name:"), gbc);

        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        // row 1: phone
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Phone:"), gbc);

        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);

        // row 2: email
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        // row 3: buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.SOUTH);
    }

    private void initListeners() {
        // When a row is selected, load its data into fields
        contactTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = contactTable.getSelectedRow();
                if (row >= 0) {
                    nameField.setText((String) tableModel.getValueAt(row, 1));
                    phoneField.setText((String) tableModel.getValueAt(row, 2));
                    emailField.setText((String) tableModel.getValueAt(row, 3));
                }
            }
        });

        addButton.addActionListener(e -> onAdd());
        updateButton.addActionListener(e -> onUpdate());
        deleteButton.addActionListener(e -> onDelete());
    }

    private void loadContactsIntoTable() {
        tableModel.setRowCount(0); // clear table

        List<Contact> contacts = contactManager.getAllContacts();
        for (Contact c : contacts) {
            tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getPhone(),
                    c.getEmail()
            });
        }
    }

    private void onAdd() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required");
            return;
        }

        contactManager.addContact(name, phone, email);
        clearForm();
        loadContactsIntoTable();
    }

    private void onUpdate() {
        int row = contactTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a contact to update");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required");
            return;
        }

        boolean ok = contactManager.updateContact(id, name, phone, email);
        if (!ok) {
            JOptionPane.showMessageDialog(this, "Update failed (contact not found)");
            return;
        }

        clearForm();
        loadContactsIntoTable();
    }

    private void onDelete() {
        int row = contactTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a contact to delete");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this contact?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            contactManager.deleteContact(id);
            clearForm();
            loadContactsIntoTable();
        }
    }

    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        contactTable.clearSelection();
    }
}
