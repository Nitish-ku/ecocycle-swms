package com.ecocycle.ui;

import com.ecocycle.dao.ComplaintDAO;
import com.ecocycle.model.Complaint;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin screen: view every complaint and update its status
 * (REQ-13, REQ-22).
 */
public class AdminComplaintsPanel extends JPanel {

    private final ComplaintDAO complaintDAO = new ComplaintDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Citizen", "Bin", "Description", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public AdminComplaintsPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        add(UITheme.heading("Complaints"), BorderLayout.NORTH);

        UITheme.styleTable(table);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(UITheme.BACKGROUND);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(buildActions(), BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setBackground(UITheme.BACKGROUND);

        JButton inProgressBtn = UITheme.secondaryButton("Mark In Progress");
        inProgressBtn.addActionListener(e -> updateStatus("IN_PROGRESS"));

        JButton resolvedBtn = UITheme.primaryButton("Mark Resolved");
        resolvedBtn.addActionListener(e -> updateStatus("RESOLVED"));

        JButton refreshBtn = UITheme.secondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());

        actions.add(inProgressBtn);
        actions.add(resolvedBtn);
        actions.add(refreshBtn);
        return actions;
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            List<Complaint> complaints = complaintDAO.findAll();
            for (Complaint c : complaints) {
                model.addRow(new Object[]{
                        c.getComplaintId(), c.getCitizenName(),
                        c.getBinLocation() != null ? c.getBinLocation() : "-",
                        c.getDescription(), c.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load complaints.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatus(String newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a complaint from the table first.",
                    "No complaint selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int complaintId = (Integer) model.getValueAt(row, 0);
        try {
            complaintDAO.updateStatus(complaintId, newStatus);
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not update complaint.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
