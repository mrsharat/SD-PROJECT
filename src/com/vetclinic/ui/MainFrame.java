package com.vetclinic.ui;

import com.vetclinic.config.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;

/**
 * Main Swing JFrame for the Veterinary Clinic Management System.
 */
public class MainFrame extends JFrame {

    private final JLabel dbBadge = new JLabel("  Checking DB...  ");
    private final DashboardPanel dashboardPanel;
    private final OwnersPanel ownersPanel;
    private final PetsPanel petsPanel;
    private final TreatmentsPanel treatmentsPanel;
    private final JTabbedPane tabbedPane = new JTabbedPane();

    private boolean dbConnected = false;

    public MainFrame() {
        super("Veterinary Clinic Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 740);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_APP);
        setContentPane(root);

        // Header bar
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Veterinary Clinic Management System");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Domain: Community and Services  •  Java Swing (javax)  •  JDBC  •  MySQL");
        subtitle.setFont(UITheme.FONT_SUBTITLE);
        subtitle.setForeground(new Color(204, 251, 241));
        titleBox.add(title);
        titleBox.add(subtitle);

        dbBadge.setFont(UITheme.FONT_BADGE);
        dbBadge.setOpaque(true);
        dbBadge.setBackground(new Color(254, 243, 199));
        dbBadge.setForeground(new Color(146, 64, 14));
        dbBadge.setBorder(new EmptyBorder(6, 12, 6, 12));
        dbBadge.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dbBadge.setToolTipText("Click to re-test MySQL connection");
        dbBadge.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                checkDatabaseConnectionAsync(true);
            }
        });

        JPanel badgeWrapper = new JPanel(new GridBagLayout());
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(dbBadge);

        header.add(titleBox, BorderLayout.CENTER);
        header.add(badgeWrapper, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Panels (wired to refresh dashboard stats whenever records change)
        dashboardPanel = new DashboardPanel(() -> checkDatabaseConnectionAsync(true));
        ownersPanel = new OwnersPanel(dashboardPanel::refreshData);
        petsPanel = new PetsPanel(dashboardPanel::refreshData);
        treatmentsPanel = new TreatmentsPanel(dashboardPanel::refreshData);

        tabbedPane.setBackground(UITheme.BG_APP);
        tabbedPane.addTab("  Dashboard  ", dashboardPanel);
        tabbedPane.addTab("  Owners  ", ownersPanel);
        tabbedPane.addTab("  Patients / Pets  ", petsPanel);
        tabbedPane.addTab("  Treatments  ", treatmentsPanel);

        // Auto-refresh active tab when user switches tabs (only if DB is connected)
        tabbedPane.addChangeListener(e -> {
            if (dbConnected) {
                refreshTab(tabbedPane.getSelectedIndex());
            }
        });

        root.add(tabbedPane, BorderLayout.CENTER);

        // Initial non-blocking database check after window initializes
        SwingUtilities.invokeLater(() -> checkDatabaseConnectionAsync(false));
    }

    private void refreshTab(int index) {
        switch (index) {
            case 0 -> dashboardPanel.refreshData();
            case 1 -> ownersPanel.refreshData();
            case 2 -> petsPanel.refreshData();
            case 3 -> treatmentsPanel.refreshData();
            default -> {
            }
        }
    }

    private void checkDatabaseConnectionAsync(boolean showDialog) {
        dbBadge.setText("  Checking DB...  ");
        dbBadge.setBackground(new Color(254, 243, 199));
        dbBadge.setForeground(new Color(146, 64, 14));

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                try (Connection conn = DBConnection.getConnection()) {
                    return (conn != null && conn.isValid(5)) ? null : "Connection returned invalid state.";
                } catch (Exception e) {
                    return e.getMessage();
                }
            }

            @Override
            protected void done() {
                try {
                    String error = get();
                    if (error == null) {
                        dbConnected = true;
                        dbBadge.setText("  ● MySQL Connected  ");
                        dbBadge.setBackground(new Color(220, 252, 231));
                        dbBadge.setForeground(new Color(22, 101, 52));
                        dashboardPanel.refreshData();
                        if (showDialog) {
                            UITheme.showInfo(MainFrame.this, "Connection Successful",
                                    "Connected to MySQL:\n" + DBConnection.getUrl());
                        }
                        refreshTab(tabbedPane.getSelectedIndex());
                    } else {
                        dbConnected = false;
                        dbBadge.setText("  ● DB Disconnected  ");
                        dbBadge.setBackground(new Color(254, 226, 226));
                        dbBadge.setForeground(new Color(153, 27, 27));
                        if (showDialog) {
                            UITheme.showError(MainFrame.this, "Connection Failed",
                                    error + "\n\nCheck config/db.properties, ensure MySQL is running,\n"
                                            + "and place mysql-connector-j-*.jar inside lib/.");
                        }
                    }
                } catch (Exception ignored) {
                    dbConnected = false;
                }
            }
        }.execute();
    }
}
