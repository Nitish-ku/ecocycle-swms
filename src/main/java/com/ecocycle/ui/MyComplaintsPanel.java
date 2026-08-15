package com.ecocycle.ui;

import com.ecocycle.dao.ComplaintDAO;
import com.ecocycle.model.Complaint;
import com.ecocycle.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Citizen data-display screen: a table of the logged-in citizen's own
 * complaints and their current status (REQ-14).
 */
public class MyComplaintsPanel extends JPanel {

    private final ComplaintDAO complaintDAO = new ComplaintDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Bin", "Description", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public MyComplaintsPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.BACKGROUND);
        top.add(UITheme.heading("My Complaints"), BorderLayout.WEST);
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
            List<Complaint> complaints = complaintDAO.findByUser(Session.getCurrentUser().getUserId());
            for (Complaint c : complaints) {
                model.addRow(new Object[]{
                        c.getComplaintId(),
                        c.getBinLocation() != null ? c.getBinLocation() : "-",
                        c.getDescription(),
                        c.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load your complaints.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
