package com.ecocycle.ui;

import com.ecocycle.dao.BinDAO;
import com.ecocycle.model.Bin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin screen: full CRUD over the bins master table (REQ-15, REQ-16, REQ-17).
 */
public class AdminBinsPanel extends JPanel {

    private final BinDAO binDAO = new BinDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Location", "Area", "Capacity (L)", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JTextField locationField = new JTextField(18);
    private final JTextField areaField = new JTextField(14);
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(100, 10, 5000, 10));
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"OK", "FULL", "DAMAGED"});

    private Integer editingBinId = null;

    public AdminBinsPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        add(UITheme.heading("Manage Bins"), BorderLayout.NORTH);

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

        form.add(new JLabel("Location:"));
        form.add(locationField);
        form.add(new JLabel("Area:"));
        form.add(areaField);
        form.add(new JLabel("Capacity:"));
        form.add(capacitySpinner);
        form.add(new JLabel("Status:"));
        form.add(statusBox);

        JButton addBtn = UITheme.primaryButton("Add");
        addBtn.addActionListener(e -> addBin());
        JButton updateBtn = UITheme.secondaryButton("Update Selected");
        updateBtn.addActionListener(e -> updateBin());
        JButton deleteBtn = UITheme.dangerButton("Delete Selected");
        deleteBtn.addActionListener(e -> deleteBin());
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
            List<Bin> bins = binDAO.findAll();
            for (Bin b : bins) {
                model.addRow(new Object[]{b.getBinId(), b.getLocation(), b.getArea(),
                        b.getCapacityLiters(), b.getStatus()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load bins.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        editingBinId = (Integer) model.getValueAt(row, 0);
        locationField.setText((String) model.getValueAt(row, 1));
        areaField.setText((String) model.getValueAt(row, 2));
        capacitySpinner.setValue(model.getValueAt(row, 3));
        statusBox.setSelectedItem(model.getValueAt(row, 4));
    }

    private void addBin() {
        if (!validateForm()) {
            return;
        }
        Bin bin = collectForm(0);
        try {
            binDAO.insert(bin);
            refresh();
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not add bin.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBin() {
        if (editingBinId == null) {
            JOptionPane.showMessageDialog(this, "Select a bin from the table first.",
                    "No bin selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) {
            return;
        }
        Bin bin = collectForm(editingBinId);
        try {
            binDAO.update(bin);
            refresh();
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not update bin.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteBin() {
        if (editingBinId == null) {
            JOptionPane.showMessageDialog(this, "Select a bin from the table first.",
                    "No bin selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete bin #" + editingBinId + "? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            binDAO.delete(editingBinId);
            refresh();
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not delete bin.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateForm() {
        if (locationField.getText().trim().isEmpty() || areaField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in location and area.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private Bin collectForm(int id) {
        Bin bin = new Bin();
        bin.setBinId(id);
        bin.setLocation(locationField.getText().trim());
        bin.setArea(areaField.getText().trim());
        bin.setCapacityLiters((Integer) capacitySpinner.getValue());
        bin.setStatus((String) statusBox.getSelectedItem());
        return bin;
    }

    private void clearForm() {
        editingBinId = null;
        locationField.setText("");
        areaField.setText("");
        capacitySpinner.setValue(100);
        statusBox.setSelectedIndex(0);
        table.clearSelection();
    }
}
