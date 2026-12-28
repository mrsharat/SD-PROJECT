package com.vetclinic.ui;

import com.vetclinic.dao.OwnerDAO;
import com.vetclinic.model.Owner;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Swing panel for managing the 'owners' table (CRUD + search).
 */
public class OwnersPanel extends JPanel {

    private final OwnerDAO ownerDAO = new OwnerDAO();
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField searchField = UITheme.createTextField();
    private final JTextField idField = UITheme.createTextField();
    private final JTextField nameField = UITheme.createTextField();
    private final JTextField phoneField = UITheme.createTextField();
    private final JTextField emailField = UITheme.createTextField();
    private final JTextArea addressArea = new JTextArea(3, 20);
    private final JLabel countLabel = new JLabel("0 owners");

    public OwnersPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_APP);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        // Top toolbar (search)
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(UITheme.BG_CARD);
        toolbar.setBorder(UITheme.createCardBorder());

        JPanel searchLeft = new JPanel(new BorderLayout(8, 0));
        searchLeft.setOpaque(false);
        JLabel searchLbl = UITheme.createFieldLabel("Search Owners:");
        searchField.setPreferredSize(new Dimension(260, 32));
        searchField.addActionListener(e -> performSearch());
        searchLeft.add(searchLbl, BorderLayout.WEST);
        searchLeft.add(searchField, BorderLayout.CENTER);

        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBtns.setOpaque(false);
        JButton searchBtn = UITheme.createPrimaryButton("Search");
        JButton refreshBtn = UITheme.createSecondaryButton("Show All / Refresh");
        searchBtn.addActionListener(e -> performSearch());
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        searchBtns.add(searchBtn);
        searchBtns.add(refreshBtn);

        toolbar.add(searchLeft, BorderLayout.CENTER);
        toolbar.add(searchBtns, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        // Center table
        String[] columns = {"ID", "Full Name", "Phone", "Email", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(190);
        table.getColumnModel().getColumn(4).setPreferredWidth(210);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRow();
            }
        });

        JPanel tableCard = new JPanel(new BorderLayout(0, 8));
        tableCard.setBackground(UITheme.BG_CARD);
        tableCard.setBorder(UITheme.createCardBorder());
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel tblTitle = new JLabel("Registered Owners");
        tblTitle.setFont(UITheme.FONT_SECTION);
        countLabel.setForeground(UITheme.TEXT_MUTED);
        tableHeader.add(tblTitle, BorderLayout.WEST);
        tableHeader.add(countLabel, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        // Right form card
        JPanel formCard = buildFormPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableCard, formCard);
        splitPane.setResizeWeight(0.68);
        splitPane.setBorder(null);
        splitPane.setDividerSize(8);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(UITheme.createCardBorder());
        card.setPreferredSize(new Dimension(320, 0));

        JLabel title = new JLabel("Owner Details");
        title.setFont(UITheme.FONT_SECTION);
        title.setForeground(UITheme.PRIMARY_DARK);
        card.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridx = 0;

        idField.setEditable(false);
        idField.setBackground(UITheme.BG_ROW_ALT);

        addressArea.setFont(UITheme.FONT_BODY);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setBorder(new EmptyBorder(5, 8, 5, 8));
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        int y = 0;
        y = addField(fields, gbc, y, "Owner ID (auto)", idField);
        y = addField(fields, gbc, y, "Full Name *", nameField);
        y = addField(fields, gbc, y, "Phone *", phoneField);
        y = addField(fields, gbc, y, "Email", emailField);
        gbc.gridy = y++;
        fields.add(UITheme.createFieldLabel("Address"), gbc);
        gbc.gridy = y++;
        gbc.weighty = 0.2;
        gbc.fill = GridBagConstraints.BOTH;
        fields.add(addressScroll, gbc);

        gbc.gridy = y;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        fields.add(Box.createVerticalGlue(), gbc);

        card.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        JButton addBtn = UITheme.createPrimaryButton("Add Owner");
        JButton updateBtn = UITheme.createButton("Update", UITheme.ACCENT, Color.WHITE);
        JButton deleteBtn = UITheme.createDangerButton("Delete");
        JButton clearBtn = UITheme.createSecondaryButton("Clear");

        addBtn.addActionListener(e -> addOwner());
        updateBtn.addActionListener(e -> updateOwner());
        deleteBtn.addActionListener(e -> deleteOwner());
        clearBtn.addActionListener(e -> clearForm());

        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);
        card.add(buttons, BorderLayout.SOUTH);

        return card;
    }

    private int addField(JPanel panel, GridBagConstraints gbc, int y, String label, JComponent field) {
        gbc.gridy = y++;
        gbc.insets = new Insets(8, 0, 2, 0);
        panel.add(UITheme.createFieldLabel(label), gbc);
        gbc.gridy = y++;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(field, gbc);
        return y;
    }

    public void refreshData() {
        try {
            loadRows(ownerDAO.getAllOwners());
        } catch (SQLException e) {
            UITheme.showError(this, "Database Error", "Could not load owners:\n" + e.getMessage());
        }
    }

    private void performSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            refreshData();
            return;
        }
        try {
            loadRows(ownerDAO.searchOwners(keyword));
        } catch (SQLException e) {
            UITheme.showError(this, "Search Error", "Could not search owners:\n" + e.getMessage());
        }
    }

    private void loadRows(List<Owner> owners) {
        tableModel.setRowCount(0);
        for (Owner o : owners) {
            tableModel.addRow(new Object[]{
                    o.getOwnerId(),
                    o.getFullName(),
                    o.getPhone(),
                    o.getEmail() == null ? "" : o.getEmail(),
                    o.getAddress() == null ? "" : o.getAddress()
            });
        }
        countLabel.setText(owners.size() + (owners.size() == 1 ? " owner" : " owners"));
    }

    private void loadSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        idField.setText(String.valueOf(tableModel.getValueAt(modelRow, 0)));
        nameField.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
        phoneField.setText(String.valueOf(tableModel.getValueAt(modelRow, 2)));
        emailField.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
        addressArea.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
    }

    private void addOwner() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        if (name.isEmpty() || phone.isEmpty()) {
            UITheme.showError(this, "Validation", "Full Name and Phone are required.");
            return;
        }
        Owner owner = new Owner(
                name,
                phone,
                emptyToNull(emailField.getText()),
                emptyToNull(addressArea.getText())
        );
        try {
            int id = ownerDAO.addOwner(owner);
            UITheme.showInfo(this, "Success", "Owner added with ID: " + id);
            clearForm();
            refreshData();
            notifyChanged();
        } catch (SQLException e) {
            UITheme.showError(this, "Add Owner Failed", e.getMessage());
        }
    }

    private void updateOwner() {
        if (idField.getText().isBlank()) {
            UITheme.showError(this, "Selection Required", "Select an owner from the table to update.");
            return;
        }
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        if (name.isEmpty() || phone.isEmpty()) {
            UITheme.showError(this, "Validation", "Full Name and Phone are required.");
            return;
        }
        Owner owner = new Owner(
                Integer.parseInt(idField.getText().trim()),
                name,
                phone,
                emptyToNull(emailField.getText()),
                emptyToNull(addressArea.getText()),
                null
        );
        try {
            if (ownerDAO.updateOwner(owner)) {
                UITheme.showInfo(this, "Success", "Owner updated successfully.");
                refreshData();
                notifyChanged();
            }
        } catch (SQLException e) {
            UITheme.showError(this, "Update Failed", e.getMessage());
        }
    }

    private void deleteOwner() {
        if (idField.getText().isBlank()) {
            UITheme.showError(this, "Selection Required", "Select an owner from the table to delete.");
            return;
        }
        int id = Integer.parseInt(idField.getText().trim());
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete owner #" + id + " (" + nameField.getText().trim() + ")?\n"
                        + "WARNING: All associated pets and treatments will also be deleted.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (ownerDAO.deleteOwner(id)) {
                UITheme.showInfo(this, "Deleted", "Owner deleted successfully.");
                clearForm();
                refreshData();
                notifyChanged();
            }
        } catch (SQLException e) {
            UITheme.showError(this, "Delete Failed", e.getMessage());
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressArea.setText("");
        table.clearSelection();
    }

    private String emptyToNull(String text) {
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void notifyChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
