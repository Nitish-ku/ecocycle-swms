package com.ecocycle.ui;

import com.ecocycle.dao.PickupRequestDAO;
import com.ecocycle.dao.TruckDAO;
import com.ecocycle.model.PickupRequest;
import com.ecocycle.model.Truck;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin screen: view every pickup request, assign an available truck to a
 * pending one, and mark assigned requests collected (REQ-8, REQ-9, REQ-20,
 * REQ-22).
 */
public class AdminPickupRequestsPanel extends JPanel {

    private final PickupRequestDAO pickupRequestDAO = new PickupRequestDAO();
    private final TruckDAO truckDAO = new TruckDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Citizen", "Address", "Waste Type", "Preferred Date", "Status", "Truck"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public AdminPickupRequestsPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        add(UITheme.heading("Pickup Requests"), BorderLayout.NORTH);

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

        JButton assignBtn = UITheme.primaryButton("Assign Truck to Selected");
        assignBtn.addActionListener(e -> assignTruck());

        JButton collectedBtn = UITheme.secondaryButton("Mark Collected");
        collectedBtn.addActionListener(e -> markCollected());

        JButton cancelBtn = UITheme.dangerButton("Cancel Request");
        cancelBtn.addActionListener(e -> cancelRequest());

        JButton refreshBtn = UITheme.secondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());

        actions.add(assignBtn);
        actions.add(collectedBtn);
        actions.add(cancelBtn);
        actions.add(refreshBtn);
        return actions;
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            List<PickupRequest> requests = pickupRequestDAO.findAll();
            for (PickupRequest r : requests) {
                model.addRow(new Object[]{
                        r.getRequestId(), r.getCitizenName(), r.getAddress(), r.getWasteType(),
                        r.getPreferredDate(), r.getStatus(),
                        r.getTruckPlate() != null ? r.getTruckPlate() : "-"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load pickup requests.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Integer selectedRequestId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a request from the table first.",
                    "No request selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (Integer) model.getValueAt(row, 0);
    }

    private void assignTruck() {
        Integer requestId = selectedRequestId();
        if (requestId == null) {
            return;
        }
        String status = (String) model.getValueAt(table.getSelectedRow(), 5);
        if (!"PENDING".equals(status)) {
            JOptionPane.showMessageDialog(this, "Only PENDING requests can be assigned a truck.",
                    "Not pending", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            List<Truck> available = truckDAO.findAvailable();
            if (available.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No trucks are currently available.",
                        "No trucks available", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Truck chosen = (Truck) JOptionPane.showInputDialog(this,
                    "Choose a truck to assign to request #" + requestId + ":",
                    "Assign Truck", JOptionPane.PLAIN_MESSAGE, null,
                    available.toArray(), available.get(0));
            if (chosen == null) {
                return;
            }
            pickupRequestDAO.assignTruck(requestId, chosen.getTruckId());
            JOptionPane.showMessageDialog(this, "Truck " + chosen.getPlateNumber() + " assigned.",
                    "Truck assigned", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not assign truck.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void markCollected() {
        Integer requestId = selectedRequestId();
        if (requestId == null) {
            return;
        }
        String status = (String) model.getValueAt(table.getSelectedRow(), 5);
        if (!"ASSIGNED".equals(status)) {
            JOptionPane.showMessageDialog(this, "Only ASSIGNED requests can be marked collected.",
                    "Not assigned", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            pickupRequestDAO.markCollected(requestId);
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not update request.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelRequest() {
        Integer requestId = selectedRequestId();
        if (requestId == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel request #" + requestId + "?", "Confirm cancel", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            pickupRequestDAO.cancel(requestId);
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not cancel request.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
