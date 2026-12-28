package com.vetclinic.ui;

import com.vetclinic.dao.PetDAO;
import com.vetclinic.dao.TreatmentDAO;
import com.vetclinic.model.Pet;
import com.vetclinic.model.Treatment;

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
 * Swing panel for managing the 'treatments' table (CRUD + status & pet filtering).
 */
public class TreatmentsPanel extends JPanel {

    private static final String[] STATUSES = {"Scheduled", "In Progress", "Completed", "Cancelled"};
    private static final String[] FILTER_STATUSES = {"All Statuses", "Scheduled", "In Progress", "Completed", "Cancelled"};

    private final TreatmentDAO treatmentDAO = new TreatmentDAO();
    private final PetDAO petDAO = new PetDAO();
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JComboBox<String> filterStatusCombo = new JComboBox<>(FILTER_STATUSES);
    private final JComboBox<PetItem> filterPetCombo = new JComboBox<>();

    private final JTextField idField = UITheme.createTextField();
    private final JComboBox<PetItem> petCombo = new JComboBox<>();
    private final JTextField dateField = UITheme.createTextField();
    private final JTextField vetField = UITheme.createTextField();
    private final JTextField diagnosisField = UITheme.createTextField();
    private final JTextField medicationField = UITheme.createTextField();
    private final JTextField costField = UITheme.createTextField();
    private final JTextField followUpField = UITheme.createTextField();
    private final JComboBox<String> statusCombo = new JComboBox<>(STATUSES);
    private final JTextArea descArea = new JTextArea(3, 20);
    private final JLabel countLabel = new JLabel("0 treatments");

    private boolean updatingFilters = false;

    public TreatmentsPanel(Runnable onDataChanged) {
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
        left.add(UITheme.createFieldLabel("Filter Status:"));
        filterStatusCombo.setPreferredSize(new Dimension(140, 30));
        filterStatusCombo.addActionListener(e -> {
            if (!updatingFilters) {
                applyFilters();
            }
        });
        left.add(filterStatusCombo);

        left.add(UITheme.createFieldLabel("Pet:"));
        filterPetCombo.setPreferredSize(new Dimension(210, 30));
        filterPetCombo.addActionListener(e -> {
            if (!updatingFilters) {
                applyFilters();
            }
        });
        left.add(filterPetCombo);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        JButton refreshBtn = UITheme.createSecondaryButton("Show All / Refresh");
        refreshBtn.addActionListener(e -> {
            updatingFilters = true;
            filterStatusCombo.setSelectedIndex(0);
            if (filterPetCombo.getItemCount() > 0) {
                filterPetCombo.setSelectedIndex(0);
            }
            updatingFilters = false;
            refreshData();
        });
        right.add(refreshBtn);

        toolbar.add(left, BorderLayout.CENTER);
        toolbar.add(right, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {
                "ID", "Pet ID", "Date", "Pet", "Owner", "Veterinarian",
                "Diagnosis", "Medication", "Cost", "Follow-up", "Status", "Description"
        };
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
        // Hide internal Pet ID column
        table.getColumnModel().getColumn(1).setMinWidth(0);
        table.getColumnModel().getColumn(1).setMaxWidth(0);
        table.getColumnModel().getColumn(1).setPreferredWidth(0);

        table.getColumnModel().getColumn(0).setPreferredWidth(42);
        table.getColumnModel().getColumn(2).setPreferredWidth(88);
        table.getColumnModel().getColumn(3).setPreferredWidth(85);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(115);
        table.getColumnModel().getColumn(6).setPreferredWidth(135);
        table.getColumnModel().getColumn(7).setPreferredWidth(120);
        table.getColumnModel().getColumn(8).setPreferredWidth(72);
        table.getColumnModel().getColumn(9).setPreferredWidth(88);
        table.getColumnModel().getColumn(10).setPreferredWidth(92);
        table.getColumnModel().getColumn(11).setPreferredWidth(140);

        table.getColumnModel().getColumn(10).setCellRenderer(UITheme.createStatusBadgeRenderer());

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
        JLabel tblTitle = new JLabel("Treatment Records");
        tblTitle.setFont(UITheme.FONT_SECTION);
        countLabel.setForeground(UITheme.TEXT_MUTED);
        tableHeader.add(tblTitle, BorderLayout.WEST);
        tableHeader.add(countLabel, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel formCard = buildFormPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableCard, formCard);
        splitPane.setResizeWeight(0.70);
        splitPane.setBorder(null);
        splitPane.setDividerSize(8);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(UITheme.createCardBorder());
        card.setPreferredSize(new Dimension(340, 0));

        JLabel title = new JLabel("Treatment Details");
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
        dateField.setText(LocalDate.now().toString());
        dateField.setToolTipText("Format: YYYY-MM-DD");
        followUpField.setToolTipText("Optional, format: YYYY-MM-DD");

        descArea.setFont(UITheme.FONT_BODY);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(new EmptyBorder(5, 8, 5, 8));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        int y = 0;
        y = addField(fields, gbc, y, "Treatment ID (auto)", idField);
        y = addField(fields, gbc, y, "Patient / Pet *", petCombo);
        y = addField(fields, gbc, y, "Treatment Date * (YYYY-MM-DD)", dateField);
        y = addField(fields, gbc, y, "Veterinarian Name *", vetField);
        y = addField(fields, gbc, y, "Diagnosis *", diagnosisField);
        y = addField(fields, gbc, y, "Medication", medicationField);
        y = addField(fields, gbc, y, "Cost *", costField);
        y = addField(fields, gbc, y, "Follow-up Date (YYYY-MM-DD)", followUpField);
        y = addField(fields, gbc, y, "Status", statusCombo);
        gbc.gridy = y++;
        gbc.insets = new Insets(6, 0, 2, 0);
        fields.add(UITheme.createFieldLabel("Treatment Description"), gbc);
        gbc.gridy = y;
        gbc.insets = new Insets(0, 0, 4, 0);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        fields.add(descScroll, gbc);

        JScrollPane formScroll = new JScrollPane(fields);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(UITheme.BG_CARD);
        card.add(formScroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        JButton addBtn = UITheme.createPrimaryButton("Add Treatment");
        JButton updateBtn = UITheme.createButton("Update", UITheme.ACCENT, Color.WHITE);
        JButton deleteBtn = UITheme.createDangerButton("Delete");
        JButton clearBtn = UITheme.createSecondaryButton("Clear");

        addBtn.addActionListener(e -> addTreatment());
        updateBtn.addActionListener(e -> updateTreatment());
        deleteBtn.addActionListener(e -> deleteTreatment());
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
        gbc.insets = new Insets(5, 0, 2, 0);
        panel.add(UITheme.createFieldLabel(label), gbc);
        gbc.gridy = y++;
        gbc.insets = new Insets(0, 0, 2, 0);
        panel.add(field, gbc);
        return y;
    }

    public void refreshData() {
        try {
            loadPetsCombo();
            applyFilters();
        } catch (SQLException e) {
            UITheme.showError(this, "Database Error", "Could not load treatments:\n" + e.getMessage());
        }
    }

    private void loadPetsCombo() throws SQLException {
        List<Pet> pets = petDAO.getAllPets();
        PetItem previousForm = (PetItem) petCombo.getSelectedItem();
        PetItem previousFilter = (PetItem) filterPetCombo.getSelectedItem();

        updatingFilters = true;
        try {
            filterPetCombo.removeAllItems();
            filterPetCombo.addItem(new PetItem(0, "All Pets", ""));
            petCombo.removeAllItems();
            for (Pet p : pets) {
                PetItem item = new PetItem(p.getPetId(), p.getPetName(), p.getOwnerName());
                filterPetCombo.addItem(item);
                petCombo.addItem(item);
                if (previousForm != null && previousForm.id == p.getPetId()) {
                    petCombo.setSelectedItem(item);
                }
                if (previousFilter != null && previousFilter.id == p.getPetId()) {
                    filterPetCombo.setSelectedItem(item);
                }
            }
        } finally {
            updatingFilters = false;
        }
    }

    private void applyFilters() {
        try {
            String status = (String) filterStatusCombo.getSelectedItem();
            PetItem petFilter = (PetItem) filterPetCombo.getSelectedItem();
            List<Treatment> list;

            if (petFilter != null && petFilter.id > 0) {
                list = treatmentDAO.getTreatmentsByPet(petFilter.id);
                if (status != null && !status.equals("All Statuses")) {
                    list.removeIf(t -> !status.equalsIgnoreCase(t.getStatus()));
                }
            } else if (status != null && !status.equals("All Statuses")) {
                list = treatmentDAO.getTreatmentsByStatus(status);
            } else {
                list = treatmentDAO.getAllTreatments();
            }
            loadRows(list);
        } catch (SQLException e) {
            UITheme.showError(this, "Filter Error", e.getMessage());
        }
    }

    private void loadRows(List<Treatment> list) {
        tableModel.setRowCount(0);
        for (Treatment t : list) {
            tableModel.addRow(new Object[]{
                    t.getTreatmentId(),
                    t.getPetId(),
                    t.getTreatmentDate().toString(),
                    t.getPetName(),
                    t.getOwnerName(),
                    t.getVetName(),
                    t.getDiagnosis(),
                    t.getMedication() == null ? "" : t.getMedication(),
                    t.getCost() == null ? "0.00" : String.format("%.2f", t.getCost()),
                    t.getFollowUpDate() == null ? "" : t.getFollowUpDate().toString(),
                    t.getStatus(),
                    t.getTreatmentDescription() == null ? "" : t.getTreatmentDescription()
            });
        }
        countLabel.setText(list.size() + (list.size() == 1 ? " treatment" : " treatments"));
    }

    private void loadSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        selectPetInCombo((Integer) tableModel.getValueAt(row, 1));
        dateField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        vetField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
        diagnosisField.setText(String.valueOf(tableModel.getValueAt(row, 6)));
        medicationField.setText(String.valueOf(tableModel.getValueAt(row, 7)));
        costField.setText(String.valueOf(tableModel.getValueAt(row, 8)));
        followUpField.setText(String.valueOf(tableModel.getValueAt(row, 9)));
        statusCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 10)));
        descArea.setText(String.valueOf(tableModel.getValueAt(row, 11)));
    }

    private void selectPetInCombo(int petId) {
        for (int i = 0; i < petCombo.getItemCount(); i++) {
            if (petCombo.getItemAt(i).id == petId) {
                petCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private Treatment buildTreatmentFromForm() {
        PetItem pet = (PetItem) petCombo.getSelectedItem();
        if (pet == null) {
            UITheme.showError(this, "Validation", "Please register and select a pet first.");
            return null;
        }

        Date treatmentDate;
        try {
            treatmentDate = Date.valueOf(LocalDate.parse(dateField.getText().trim()));
        } catch (DateTimeParseException e) {
            UITheme.showError(this, "Validation", "Treatment Date must be in YYYY-MM-DD format.");
            return null;
        }

        String vet = vetField.getText().trim();
        String diagnosis = diagnosisField.getText().trim();
        if (vet.isEmpty() || diagnosis.isEmpty()) {
            UITheme.showError(this, "Validation", "Veterinarian Name and Diagnosis are required.");
            return null;
        }

        BigDecimal cost;
        try {
            cost = new BigDecimal(costField.getText().trim());
            if (cost.compareTo(BigDecimal.ZERO) < 0) {
                UITheme.showError(this, "Validation", "Cost cannot be negative.");
                return null;
            }
        } catch (NumberFormatException e) {
            UITheme.showError(this, "Validation", "Cost must be a valid number (e.g. 750.00).");
            return null;
        }

        Date followUp = null;
        String followUpStr = followUpField.getText().trim();
        if (!followUpStr.isEmpty()) {
            try {
                followUp = Date.valueOf(LocalDate.parse(followUpStr));
            } catch (DateTimeParseException e) {
                UITheme.showError(this, "Validation", "Follow-up Date must be in YYYY-MM-DD format.");
                return null;
            }
        }

        String desc = descArea.getText().trim();
        String med = medicationField.getText().trim();
        return new Treatment(
                pet.id,
                treatmentDate,
                vet,
                diagnosis,
                desc.isEmpty() ? null : desc,
                med.isEmpty() ? null : med,
                cost,
                followUp,
                (String) statusCombo.getSelectedItem()
        );
    }

    private void addTreatment() {
        Treatment t = buildTreatmentFromForm();
        if (t == null) {
            return;
        }
        try {
            int id = treatmentDAO.addTreatment(t);
            UITheme.showInfo(this, "Success", "Treatment recorded with ID: " + id);
            clearForm();
            refreshData();
            notifyChanged();
        } catch (SQLException e) {
            UITheme.showError(this, "Add Failed", e.getMessage());
        }
    }

    private void updateTreatment() {
        if (idField.getText().isBlank()) {
            UITheme.showError(this, "Selection Required", "Select a treatment from the table to update.");
            return;
        }
        Treatment t = buildTreatmentFromForm();
        if (t == null) {
            return;
        }
        t.setTreatmentId(Integer.parseInt(idField.getText().trim()));
        try {
            if (treatmentDAO.updateTreatment(t)) {
                UITheme.showInfo(this, "Success", "Treatment updated successfully.");
                refreshData();
                notifyChanged();
            }
        } catch (SQLException e) {
            UITheme.showError(this, "Update Failed", e.getMessage());
        }
    }

    private void deleteTreatment() {
        if (idField.getText().isBlank()) {
            UITheme.showError(this, "Selection Required", "Select a treatment from the table to delete.");
            return;
        }
        int id = Integer.parseInt(idField.getText().trim());
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete treatment record #" + id + " (" + diagnosisField.getText().trim() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (treatmentDAO.deleteTreatment(id)) {
                UITheme.showInfo(this, "Deleted", "Treatment deleted successfully.");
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
        dateField.setText(LocalDate.now().toString());
        vetField.setText("");
        diagnosisField.setText("");
        medicationField.setText("");
        costField.setText("");
        followUpField.setText("");
        statusCombo.setSelectedIndex(0);
        descArea.setText("");
        table.clearSelection();
    }

    private void notifyChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    private static class PetItem {
        final int id;
        final String petName;
        final String ownerName;

        PetItem(int id, String petName, String ownerName) {
            this.id = id;
            this.petName = petName;
            this.ownerName = ownerName;
        }

        @Override
        public String toString() {
            return id == 0 ? petName : "#" + id + " - " + petName + " (" + ownerName + ")";
        }
    }
}
