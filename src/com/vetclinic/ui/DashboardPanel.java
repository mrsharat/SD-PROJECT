package com.vetclinic.ui;

import com.vetclinic.dao.OwnerDAO;
import com.vetclinic.dao.PetDAO;
import com.vetclinic.dao.TreatmentDAO;
import com.vetclinic.model.Treatment;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Swing dashboard displaying KPI metrics, treatment breakdown by status, and upcoming follow-ups.
 */
public class DashboardPanel extends JPanel {

    private final OwnerDAO ownerDAO = new OwnerDAO();
    private final PetDAO petDAO = new PetDAO();
    private final TreatmentDAO treatmentDAO = new TreatmentDAO();

    private final JLabel ownersCountLabel = new JLabel("0");
    private final JLabel petsCountLabel = new JLabel("0");
    private final JLabel treatmentsCountLabel = new JLabel("0");
    private final JLabel revenueLabel = new JLabel("0.00");

    private final DefaultTableModel statusModel;
    private final DefaultTableModel followUpModel;
    private final JLabel statusMessage = new JLabel("Click Refresh Dashboard to load live data from MySQL.");

    public DashboardPanel(Runnable onConnectionCheck) {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_APP);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        // Top KPI cards
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(createKpiCard("Total Owners", ownersCountLabel, UITheme.PRIMARY));
        kpiGrid.add(createKpiCard("Patients / Pets", petsCountLabel, UITheme.ACCENT));
        kpiGrid.add(createKpiCard("Total Treatments", treatmentsCountLabel, new Color(124, 58, 237)));
        kpiGrid.add(createKpiCard("Completed Revenue", revenueLabel, UITheme.SUCCESS));

        // Center split tables
        statusModel = new DefaultTableModel(new String[]{"Status", "Treatments", "Total Cost"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable statusTable = new JTable(statusModel);
        UITheme.styleTable(statusTable);
        statusTable.getColumnModel().getColumn(0).setCellRenderer(UITheme.createStatusBadgeRenderer());

        JPanel statusCard = new JPanel(new BorderLayout(0, 8));
        statusCard.setBackground(UITheme.BG_CARD);
        statusCard.setBorder(UITheme.createCardBorder());
        JLabel statusTitle = new JLabel("Treatments by Status");
        statusTitle.setFont(UITheme.FONT_SECTION);
        statusCard.add(statusTitle, BorderLayout.NORTH);
        statusCard.add(new JScrollPane(statusTable), BorderLayout.CENTER);

        followUpModel = new DefaultTableModel(
                new String[]{"Follow-up", "Pet", "Owner", "Veterinarian", "Diagnosis", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable followUpTable = new JTable(followUpModel);
        UITheme.styleTable(followUpTable);
        followUpTable.getColumnModel().getColumn(5).setCellRenderer(UITheme.createStatusBadgeRenderer());

        JPanel followUpCard = new JPanel(new BorderLayout(0, 8));
        followUpCard.setBackground(UITheme.BG_CARD);
        followUpCard.setBorder(UITheme.createCardBorder());
        JLabel followTitle = new JLabel("Upcoming Follow-up Appointments");
        followTitle.setFont(UITheme.FONT_SECTION);
        followUpCard.add(followTitle, BorderLayout.NORTH);
        followUpCard.add(new JScrollPane(followUpTable), BorderLayout.CENTER);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, statusCard, followUpCard);
        centerSplit.setResizeWeight(0.36);
        centerSplit.setBorder(null);
        centerSplit.setDividerSize(10);

        // Bottom actions bar
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setBackground(UITheme.BG_CARD);
        footer.setBorder(UITheme.createCardBorder());
        statusMessage.setForeground(UITheme.TEXT_MUTED);
        footer.add(statusMessage, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton testDbBtn = UITheme.createSecondaryButton("Test DB Connection");
        JButton refreshBtn = UITheme.createPrimaryButton("Refresh Dashboard");
        testDbBtn.addActionListener(e -> {
            if (onConnectionCheck != null) {
                onConnectionCheck.run();
            }
        });
        refreshBtn.addActionListener(e -> refreshData());
        btns.add(testDbBtn);
        btns.add(refreshBtn);
        footer.add(btns, BorderLayout.EAST);

        add(kpiGrid, BorderLayout.NORTH);
        add(centerSplit, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
                        new EmptyBorder(14, 16, 14, 16)
                )
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_LABEL);
        titleLbl.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(UITheme.FONT_KPI);
        valueLabel.setForeground(UITheme.TEXT_PRIMARY);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        try {
            int owners = ownerDAO.countOwners();
            int pets = petDAO.countPets();
            int treatments = treatmentDAO.countTreatments();
            BigDecimal revenue = treatmentDAO.getTotalRevenueCompleted();

            ownersCountLabel.setText(String.valueOf(owners));
            petsCountLabel.setText(String.valueOf(pets));
            treatmentsCountLabel.setText(String.valueOf(treatments));
            revenueLabel.setText(String.format("%.2f", revenue));

            statusModel.setRowCount(0);
            Map<String, Object[]> summary = treatmentDAO.getSummaryByStatus();
            for (Map.Entry<String, Object[]> entry : summary.entrySet()) {
                int cnt = (Integer) entry.getValue()[0];
                BigDecimal total = (BigDecimal) entry.getValue()[1];
                statusModel.addRow(new Object[]{entry.getKey(), cnt, String.format("%.2f", total)});
            }

            followUpModel.setRowCount(0);
            List<Treatment> followUps = treatmentDAO.getUpcomingFollowUps();
            for (Treatment t : followUps) {
                followUpModel.addRow(new Object[]{
                        t.getFollowUpDate().toString(),
                        t.getPetName(),
                        t.getOwnerName(),
                        t.getVetName(),
                        t.getDiagnosis(),
                        t.getStatus()
                });
            }

            statusMessage.setText("Dashboard updated • " + followUps.size() + " upcoming follow-up(s).");
            statusMessage.setForeground(UITheme.SUCCESS);
        } catch (SQLException e) {
            statusMessage.setText("Database unavailable: " + e.getMessage());
            statusMessage.setForeground(UITheme.DANGER);
        }
    }
}
