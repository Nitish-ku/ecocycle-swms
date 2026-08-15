package com.ecocycle.ui;

import com.ecocycle.dao.BinDAO;
import com.ecocycle.dao.ComplaintDAO;
import com.ecocycle.model.Bin;
import com.ecocycle.model.Complaint;
import com.ecocycle.util.Session;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Citizen form to report a bin issue / complaint (REQ-11, REQ-12).
 */
public class ComplaintFormPanel extends JPanel {

    private final ComplaintDAO complaintDAO = new ComplaintDAO();
    private final BinDAO binDAO = new BinDAO();

    private final JComboBox<BinItem> binBox = new JComboBox<>();
    private final JTextArea descriptionArea = new JTextArea(5, 26);
    private final Runnable onSuccess;

    public ComplaintFormPanel(Runnable onSuccess) {
        this.onSuccess = onSuccess;
        setLayout(new GridBagLayout());
        setBackground(UITheme.BACKGROUND);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.ACCENT, 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(UITheme.heading("Report a Bin Issue"), gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        card.add(new JLabel("Nearby bin (optional)"), gbc);
        gbc.gridx = 1;
        card.add(binBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        card.add(new JLabel("Description"), gbc);
        gbc.gridx = 1;
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        card.add(new JScrollPane(descriptionArea), gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 8, 8, 8);
        JButton submit = UITheme.primaryButton("Submit Complaint");
        submit.addActionListener(e -> submitComplaint());
        card.add(submit, gbc);

        add(card);
        loadBins();
    }

    private void loadBins() {
        binBox.removeAllItems();
        binBox.addItem(new BinItem(null, "-- Not specific to a bin --"));
        try {
            List<Bin> bins = binDAO.findAll();
            for (Bin b : bins) {
                binBox.addItem(new BinItem(b.getBinId(), b.getLocation() + " (" + b.getArea() + ")"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load bin list.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void submitComplaint() {
        String description = descriptionArea.getText().trim();
        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please describe the issue.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (Session.getCurrentUser() == null) {
            JOptionPane.showMessageDialog(this, "Your session has expired. Please log in again.",
                    "Not logged in", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Complaint complaint = new Complaint();
        complaint.setUserId(Session.getCurrentUser().getUserId());
        BinItem selected = (BinItem) binBox.getSelectedItem();
        complaint.setBinId(selected != null ? selected.binId : null);
        complaint.setDescription(description);

        try {
            complaintDAO.create(complaint);
            JOptionPane.showMessageDialog(this, "Complaint submitted successfully.",
                    "Complaint submitted", JOptionPane.INFORMATION_MESSAGE);
            descriptionArea.setText("");
            onSuccess.run();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not submit complaint.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Wraps a bin id + display label for the JComboBox. */
    private static class BinItem {
        final Integer binId;
        final String label;

        BinItem(Integer binId, String label) {
            this.binId = binId;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
