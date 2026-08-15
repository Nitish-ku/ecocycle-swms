package com.ecocycle.ui;

import com.ecocycle.dao.TruckDAO;
import com.ecocycle.model.Truck;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin screen: full CRUD over the trucks fleet table (REQ-18, REQ-19).
 */
public class AdminTrucksPanel extends JPanel {

    private final TruckDAO truckDAO = new TruckDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Plate Number", "Driver", "Capacity (kg)", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JTextField plateField = new JTextField(14);
    private final JTextField driverField = new JTextField(16);
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(1000, 100, 20000, 100));
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"AVAILABLE", "ON_ROUTE", "MAINTENANCE"});

    private Integer editingTruckId = null;

    public AdminTrucksPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        add(UITheme.heading("Manage Trucks"), BorderLayout.NORTH);

        UITheme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowIntoForm();
            }
        });

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(UITheme.BACKGROUND);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(buildForm(), BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.ACCENT, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        form.add(new JLabel("Plate No.:"));
        form.add(plateField);
        form.add(new JLabel("Driver:"));
        form.add(driverField);
        form.add(new JLabel("Capacity:"));
        form.add(capacitySpinner);
        form.add(new JLabel("Status:"));
        form.add(statusBox);

        JButton addBtn = UITheme.primaryButton("Add");
        addBtn.addActionListener(e -> addTruck());
        JButton updateBtn = UITheme.secondaryButton("Update Selected");
        updateBtn.addActionListener(e -> updateTruck());
        JButton deleteBtn = UITheme.dangerButton("Delete Selected");
        deleteBtn.addActionListener(e -> deleteTruck());
        JButton clearBtn = UITheme.secondaryButton("Clear");
        clearBtn.addActionListener(e -> clearForm());

        form.add(addBtn);
        form.add(updateBtn);
        form.add(deleteBtn);
        form.add(clearBtn);

        return form;
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            List<Truck> trucks = truckDAO.findAll();
            for (Truck t : trucks) {
                model.addRow(new Object[]{t.getTruckId(), t.getPlateNumber(), t.getDriverName(),
                        t.getCapacityKg(), t.getStatus()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load trucks.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        editingTruckId = (Integer) model.getValueAt(row, 0);
        plateField.setText((String) model.getValueAt(row, 1));
        driverField.setText((String) model.getValueAt(row, 2));
        capacitySpinner.setValue(model.getValueAt(row, 3));
        statusBox.setSelectedItem(model.getValueAt(row, 4));
    }

    private void addTruck() {
        if (!validateForm()) {
            return;
        }
        Truck truck = collectForm(0);
        try {
            truckDAO.insert(truck);
            refresh();
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not add truck.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTruck() {
        if (editingTruckId == null) {
            JOptionPane.showMessageDialog(this, "Select a truck from the table first.",
                    "No truck selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) {
            return;
        }
        Truck truck = collectForm(editingTruckId);
        try {
            truckDAO.update(truck);
            refresh();
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not update truck.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTruck() {
        if (editingTruckId == null) {
            JOptionPane.showMessageDialog(this, "Select a truck from the table first.",
                    "No truck selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete truck #" + editingTruckId + "? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            truckDAO.delete(editingTruckId);
            refresh();
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not delete truck.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateForm() {
        if (plateField.getText().trim().isEmpty() || driverField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in plate number and driver.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private Truck collectForm(int id) {
        Truck truck = new Truck();
        truck.setTruckId(id);
        truck.setPlateNumber(plateField.getText().trim());
        truck.setDriverName(driverField.getText().trim());
        truck.setCapacityKg((Integer) capacitySpinner.getValue());
        truck.setStatus((String) statusBox.getSelectedItem());
        return truck;
    }

    private void clearForm() {
        editingTruckId = null;
        plateField.setText("");
        driverField.setText("");
        capacitySpinner.setValue(1000);
        statusBox.setSelectedIndex(0);
        table.clearSelection();
    }
}
