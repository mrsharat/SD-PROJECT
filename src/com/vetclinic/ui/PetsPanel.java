package com.vetclinic.ui;

import com.vetclinic.dao.OwnerDAO;
import com.vetclinic.dao.PetDAO;
import com.vetclinic.model.Owner;
import com.vetclinic.model.Pet;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Swing panel for managing the 'patients_pets' table (CRUD + search + owner filter).
 */
public class PetsPanel extends JPanel {

    private static final String[] GENDERS = {"Male", "Female", "Unknown"};

    private final PetDAO petDAO = new PetDAO();
    private final OwnerDAO ownerDAO = new OwnerDAO();
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField searchField = UITheme.createTextField();
    private final JComboBox<OwnerItem> filterOwnerCombo = new JComboBox<>();

    private final JTextField idField = UITheme.createTextField();
    private final JComboBox<OwnerItem> ownerCombo = new JComboBox<>();
    private final JTextField nameField = UITheme.createTextField();
    private final JTextField speciesField = UITheme.createTextField();
    private final JTextField breedField = UITheme.createTextField();
    private final JComboBox<String> genderCombo = new JComboBox<>(GENDERS);
    private final JTextField dobField = UITheme.createTextField();
    private final JTextField weightField = UITheme.createTextField();
    private final JTextArea notesArea = new JTextArea(3, 20);
    private final JLabel countLabel = new JLabel("0 pets");

    private boolean updatingFilters = false;

    public PetsPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_APP);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(UITheme.BG_CARD);
        toolbar.setBorder(UITheme.createCardBorder());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(UITheme.createFieldLabel("Search:"));
        searchField.setPreferredSize(new Dimension(190, 32));
        searchField.addActionListener(e -> performSearch());
        left.add(searchField);
        left.add(UITheme.createFieldLabel("Owner:"));
        filterOwnerCombo.setPreferredSize(new Dimension(190, 30));
        filterOwnerCombo.addActionListener(e -> {
            if (!updatingFilters) {
                filterByOwner();
            }
        });
        left.add(filterOwnerCombo);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        JButton searchBtn = UITheme.createPrimaryButton("Search");
        JButton refreshBtn = UITheme.createSecondaryButton("Show All / Refresh");
        searchBtn.addActionListener(e -> performSearch());
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        right.add(searchBtn);
        right.add(refreshBtn);

        toolbar.add(left, BorderLayout.CENTER);
        toolbar.add(right, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Owner ID", "Pet Name", "Species", "Breed", "Gender", "DOB", "Weight (kg)", "Owner", "Medical Notes"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex == 0 || columnIndex == 1) ? Integer.class : String.class;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        // Hide internal Owner ID column cleanly while keeping it in model
        table.getColumnModel().getColumn(1).setMinWidth(0);
        table.getColumnModel().getColumn(1).setMaxWidth(0);
        table.getColumnModel().getColumn(1).setPreferredWidth(0);

        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(70);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);
        table.getColumnModel().getColumn(7).setPreferredWidth(78);
        table.getColumnModel().getColumn(8).setPreferredWidth(125);
        table.getColumnModel().getColumn(9).setPreferredWidth(160);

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
        JLabel tblTitle = new JLabel("Registered Patients / Pets");
        tblTitle.setFont(UITheme.FONT_SECTION);
        countLabel.setForeground(UITheme.TEXT_MUTED);
        tableHeader.add(tblTitle, BorderLayout.WEST);
        tableHeader.add(countLabel, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel formCard = buildFormPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableCard, formCard);
        splitPane.setResizeWeight(0.69);
        splitPane.setBorder(null);
        splitPane.setDividerSize(8);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(UITheme.createCardBorder());
        card.setPreferredSize(new Dimension(330, 0));

        JLabel title = new JLabel("Patient / Pet Details");
        title.setFont(UITheme.FONT_SECTION);
        title.setForeground(UITheme.PRIMARY_DARK);
        card.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        idField.setEditable(false);
        idField.setBackground(UITheme.BG_ROW_ALT);
        dobField.setToolTipText("Format: YYYY-MM-DD (e.g. 2023-08-10)");
        weightField.setToolTipText("Weight in kilograms (e.g. 12.50)");

        notesArea.setFont(UITheme.FONT_BODY);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(new EmptyBorder(5, 8, 5, 8));
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        int y = 0;
        y = addField(fields, gbc, y, "Pet ID (auto)", idField);
        y = addField(fields, gbc, y, "Owner *", ownerCombo);
        y = addField(fields, gbc, y, "Pet Name *", nameField);
        y = addField(fields, gbc, y, "Species * (Dog, Cat, etc.)", speciesField);
        y = addField(fields, gbc, y, "Breed", breedField);
        y = addField(fields, gbc, y, "Gender", genderCombo);
        y = addField(fields, gbc, y, "Date of Birth (YYYY-MM-DD)", dobField);
        y = addField(fields, gbc, y, "Weight (kg)", weightField);
        gbc.gridy = y++;
        gbc.insets = new Insets(6, 0, 2, 0);
        fields.add(UITheme.createFieldLabel("Medical Notes"), gbc);
        gbc.gridy = y;
        gbc.insets = new Insets(0, 0, 4, 0);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        fields.add(notesScroll, gbc);

        JScrollPane formScroll = new JScrollPane(fields);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(UITheme.BG_CARD);
        card.add(formScroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        JButton addBtn = UITheme.createPrimaryButton("Register Pet");
        JButton updateBtn = UITheme.createButton("Update", UITheme.ACCENT, Color.WHITE);
        JButton deleteBtn = UITheme.createDangerButton("Delete");
        JButton clearBtn = UITheme.createSecondaryButton("Clear");

        addBtn.addActionListener(e -> addPet());
        updateBtn.addActionListener(e -> updatePet());
        deleteBtn.addActionListener(e -> deletePet());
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
        gbc.insets = new Insets(6, 0, 2, 0);
        panel.add(UITheme.createFieldLabel(label), gbc);
        gbc.gridy = y++;
        gbc.insets = new Insets(0, 0, 2, 0);
        panel.add(field, gbc);
        return y;
    }

    public void refreshData() {
        try {
            loadOwnersCombo();
            loadRows(petDAO.getAllPets());
        } catch (SQLException e) {
            UITheme.showError(this, "Database Error", "Could not load pets:\n" + e.getMessage());
        }
    }

    private void loadOwnersCombo() throws SQLException {
        List<Owner> owners = ownerDAO.getAllOwners();
        OwnerItem previousSelected = (OwnerItem) ownerCombo.getSelectedItem();

        updatingFilters = true;
        try {
            filterOwnerCombo.removeAllItems();
            filterOwnerCombo.addItem(new OwnerItem(0, "All Owners"));
            ownerCombo.removeAllItems();
            for (Owner o : owners) {
                OwnerItem item = new OwnerItem(o.getOwnerId(), o.getFullName());
                filterOwnerCombo.addItem(item);
                ownerCombo.addItem(item);
                if (previousSelected != null && previousSelected.id == o.getOwnerId()) {
                    ownerCombo.setSelectedItem(item);
                }
            }
        } finally {
            updatingFilters = false;
        }
    }

    private void filterByOwner() {
        OwnerItem selected = (OwnerItem) filterOwnerCombo.getSelectedItem();
        if (selected == null || selected.id == 0) {
            try {
                loadRows(petDAO.getAllPets());
            } catch (SQLException e) {
                UITheme.showError(this, "Database Error", e.getMessage());
            }
            return;
        }
        try {
            loadRows(petDAO.getPetsByOwner(selected.id));
        } catch (SQLException e) {
            UITheme.showError(this, "Filter Error", e.getMessage());
        }
    }

    private void performSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            filterByOwner();
            return;
        }
        try {
            loadRows(petDAO.searchPets(keyword));
        } catch (SQLException e) {
            UITheme.showError(this, "Search Error", e.getMessage());
        }
    }

    private void loadRows(List<Pet> pets) {
        tableModel.setRowCount(0);
        for (Pet p : pets) {
            tableModel.addRow(new Object[]{
                    p.getPetId(),
                    p.getOwnerId(),
                    p.getPetName(),
                    p.getSpecies(),
                    p.getBreed() == null ? "" : p.getBreed(),
                    p.getGender(),
                    p.getDateOfBirth() == null ? "" : p.getDateOfBirth().toString(),
                    p.getWeightKg() == null ? "" : p.getWeightKg().toPlainString(),
                    p.getOwnerName(),
                    p.getMedicalNotes() == null ? "" : p.getMedicalNotes()
            });
        }
        countLabel.setText(pets.size() + (pets.size() == 1 ? " pet" : " pets"));
    }

    private void loadSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        int ownerId = (Integer) tableModel.getValueAt(row, 1);
        selectOwnerInCombo(ownerId);
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        speciesField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        breedField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        genderCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 5)));
        dobField.setText(String.valueOf(tableModel.getValueAt(row, 6)));
        weightField.setText(String.valueOf(tableModel.getValueAt(row, 7)));
        notesArea.setText(String.valueOf(tableModel.getValueAt(row, 9)));
    }

    private void selectOwnerInCombo(int ownerId) {
        for (int i = 0; i < ownerCombo.getItemCount(); i++) {
            OwnerItem item = ownerCombo.getItemAt(i);
            if (item.id == ownerId) {
                ownerCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private Pet buildPetFromForm() {
        OwnerItem owner = (OwnerItem) ownerCombo.getSelectedItem();
        if (owner == null) {
            UITheme.showError(this, "Validation", "Please add and select an owner first.");
            return null;
        }
        String petName = nameField.getText().trim();
        String species = speciesField.getText().trim();
        if (petName.isEmpty() || species.isEmpty()) {
            UITheme.showError(this, "Validation", "Pet Name and Species are required.");
            return null;
        }

        Date dob = null;
        String dobStr = dobField.getText().trim();
        if (!dobStr.isEmpty()) {
            try {
                dob = Date.valueOf(LocalDate.parse(dobStr));
            } catch (DateTimeParseException e) {
                UITheme.showError(this, "Validation", "Date of Birth must be in YYYY-MM-DD format.");
                return null;
            }
        }

        BigDecimal weight = null;
        String weightStr = weightField.getText().trim();
        if (!weightStr.isEmpty()) {
            try {
                weight = new BigDecimal(weightStr);
                if (weight.compareTo(BigDecimal.ZERO) < 0) {
                    UITheme.showError(this, "Validation", "Weight cannot be negative.");
                    return null;
                }
            } catch (NumberFormatException e) {
                UITheme.showError(this, "Validation", "Weight must be a valid number (e.g. 12.50).");
                return null;
            }
        }

        String breed = breedField.getText().trim();
        String notes = notesArea.getText().trim();
        return new Pet(
                owner.id,
                petName,
                species,
                breed.isEmpty() ? null : breed,
                (String) genderCombo.getSelectedItem(),
                dob,
                weight,
                notes.isEmpty() ? null : notes
        );
    }

    private void addPet() {
        Pet pet = buildPetFromForm();
        if (pet == null) {
            return;
        }
        try {
            int id = petDAO.addPet(pet);
            UITheme.showInfo(this, "Success", "Pet registered with ID: " + id);
            clearForm();
            refreshData();
            notifyChanged();
        } catch (SQLException e) {
            UITheme.showError(this, "Register Failed", e.getMessage());
        }
    }

    private void updatePet() {
        if (idField.getText().isBlank()) {
            UITheme.showError(this, "Selection Required", "Select a pet from the table to update.");
            return;
        }
        Pet pet = buildPetFromForm();
        if (pet == null) {
            return;
        }
        pet.setPetId(Integer.parseInt(idField.getText().trim()));
        try {
            if (petDAO.updatePet(pet)) {
                UITheme.showInfo(this, "Success", "Pet updated successfully.");
                refreshData();
                notifyChanged();
            }
        } catch (SQLException e) {
            UITheme.showError(this, "Update Failed", e.getMessage());
        }
    }

    private void deletePet() {
        if (idField.getText().isBlank()) {
            UITheme.showError(this, "Selection Required", "Select a pet from the table to delete.");
            return;
        }
        int id = Integer.parseInt(idField.getText().trim());
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete pet #" + id + " (" + nameField.getText().trim() + ")?\n"
                        + "WARNING: All associated treatment records will also be deleted.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (petDAO.deletePet(id)) {
                UITheme.showInfo(this, "Deleted", "Pet deleted successfully.");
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
        speciesField.setText("");
        breedField.setText("");
        genderCombo.setSelectedIndex(0);
        dobField.setText("");
        weightField.setText("");
        notesArea.setText("");
        table.clearSelection();
    }

    private void notifyChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    private static class OwnerItem {
        final int id;
        final String name;

        OwnerItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return id == 0 ? name : "#" + id + " - " + name;
        }
    }
}
