package com.ecocycle.ui;

import com.ecocycle.dao.PickupRequestDAO;
import com.ecocycle.model.PickupRequest;
import com.ecocycle.util.Session;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Citizen form to submit a new waste pickup request (REQ-6, REQ-7).
 */
public class PickupRequestFormPanel extends JPanel {

    private final PickupRequestDAO pickupRequestDAO = new PickupRequestDAO();
    private final JTextField addressField = new JTextField(28);
    private final JComboBox<String> wasteTypeBox =
            new JComboBox<>(new String[]{"GENERAL", "RECYCLABLE", "ORGANIC", "HAZARDOUS"});
    private final JSpinner dateSpinner;
    private final Runnable onSuccess;

    public PickupRequestFormPanel(Runnable onSuccess) {
        this.onSuccess = onSuccess;
        setLayout(new GridBagLayout());
        setBackground(UITheme.BACKGROUND);

        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.ACCENT, 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(UITheme.heading("Request a Waste Pickup"), gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        card.add(new JLabel("Pickup address"), gbc);
        gbc.gridx = 1;
        card.add(addressField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        card.add(new JLabel("Waste type"), gbc);
        gbc.gridx = 1;
        card.add(wasteTypeBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        card.add(new JLabel("Preferred date"), gbc);
        gbc.gridx = 1;
        card.add(dateSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 8, 8, 8);
        JButton submit = UITheme.primaryButton("Submit Request");
        submit.addActionListener(e -> submitRequest());
        card.add(submit, gbc);

        add(card);
    }

    private void submitRequest() {
        String address = addressField.getText().trim();
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a pickup address.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (Session.getCurrentUser() == null) {
            JOptionPane.showMessageDialog(this, "Your session has expired. Please log in again.",
                    "Not logged in", JOptionPane.ERROR_MESSAGE);
            return;
        }

        java.util.Date selected = (java.util.Date) dateSpinner.getValue();
        LocalDate localDate = selected.toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate();

        PickupRequest request = new PickupRequest();
        request.setUserId(Session.getCurrentUser().getUserId());
        request.setAddress(address);
        request.setWasteType((String) wasteTypeBox.getSelectedItem());
        request.setPreferredDate(Date.valueOf(localDate));

        try {
            pickupRequestDAO.create(request);
            JOptionPane.showMessageDialog(this, "Pickup request submitted successfully.",
                    "Request submitted", JOptionPane.INFORMATION_MESSAGE);
            addressField.setText("");
            onSuccess.run();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not submit request.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
