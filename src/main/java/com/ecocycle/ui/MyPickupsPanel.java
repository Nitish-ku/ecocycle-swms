package com.ecocycle.ui;

import com.ecocycle.dao.PickupRequestDAO;
import com.ecocycle.model.PickupRequest;
import com.ecocycle.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Citizen data-display screen: a table of the logged-in citizen's own
 * pickup requests and their current status (REQ-10).
 */
public class MyPickupsPanel extends JPanel {

    private final PickupRequestDAO pickupRequestDAO = new PickupRequestDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Address", "Waste Type", "Preferred Date", "Status", "Truck"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public MyPickupsPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.BACKGROUND);
        top.add(UITheme.heading("My Pickup Requests"), BorderLayout.WEST);
        JButton refresh = UITheme.secondaryButton("Refresh");
        refresh.addActionListener(e -> refresh());
        top.add(refresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        UITheme.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void refresh() {
        model.setRowCount(0);
        if (Session.getCurrentUser() == null) {
            return;
        }
        try {
            List<PickupRequest> requests = pickupRequestDAO.findByUser(Session.getCurrentUser().getUserId());
            for (PickupRequest r : requests) {
                model.addRow(new Object[]{
                        r.getRequestId(),
                        r.getAddress(),
                        r.getWasteType(),
                        r.getPreferredDate(),
                        r.getStatus(),
                        r.getTruckPlate() != null ? r.getTruckPlate() : "-"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load your pickup requests.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
