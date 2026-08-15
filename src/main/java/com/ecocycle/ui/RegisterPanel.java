package com.ecocycle.ui;

import com.ecocycle.dao.UserDAO;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Citizen self-registration screen (REQ-1, REQ-2).
 */
public class RegisterPanel extends JPanel {

    private final MainFrame mainFrame;
    private final UserDAO userDAO = new UserDAO();

    private final JTextField nameField = new JTextField(22);
    private final JTextField emailField = new JTextField(22);
    private final JTextField phoneField = new JTextField(22);
    private final JTextField addressField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final JPasswordField confirmField = new JPasswordField(22);

    public RegisterPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        setBackground(UITheme.BACKGROUND);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.ACCENT, 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel title = new JLabel("Create your EcoCycle account");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.PRIMARY_DARK);
        card.add(title, gbc);
        gbc.gridwidth = 1;

        int row = 1;
        row = addRow(card, gbc, row, "Full name", nameField);
        row = addRow(card, gbc, row, "Email", emailField);
        row = addRow(card, gbc, row, "Phone", phoneField);
        row = addRow(card, gbc, row, "Address", addressField);
        row = addRow(card, gbc, row, "Password", passwordField);
        row = addRow(card, gbc, row, "Confirm password", confirmField);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttons.setBackground(Color.WHITE);
        JButton registerBtn = UITheme.primaryButton("Register");
        registerBtn.addActionListener(e -> doRegister());
        JButton backBtn = UITheme.secondaryButton("Back to login");
        backBtn.addActionListener(e -> {
            clearForm();
            mainFrame.showCard(MainFrame.CARD_LOGIN);
        });
        buttons.add(registerBtn);
        buttons.add(backBtn);
        card.add(buttons, gbc);

        add(card);
    }

    private int addRow(JPanel card, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_LABEL);
        card.add(label, gbc);
        gbc.gridx = 1;
        card.add(field, gbc);
        return row + 1;
    }

    private void doRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || address.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.",
                    "Invalid email", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.",
                    "Weak password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Password mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (userDAO.emailExists(email)) {
                JOptionPane.showMessageDialog(this, "An account with this email already exists.",
                        "Email already registered", JOptionPane.WARNING_MESSAGE);
                return;
            }
            userDAO.registerCitizen(name, email, password, phone, address);
            JOptionPane.showMessageDialog(this, "Account created successfully. Please log in.",
                    "Registration complete", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            mainFrame.showCard(MainFrame.CARD_LOGIN);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not reach the database.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        addressField.setText("");
        passwordField.setText("");
        confirmField.setText("");
    }
}
