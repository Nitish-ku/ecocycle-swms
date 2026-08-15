package com.ecocycle.ui;

import com.ecocycle.dao.UserDAO;
import com.ecocycle.model.User;
import com.ecocycle.util.Session;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Login screen. Both citizens and the admin log in here; the role stored
 * on the matched user record decides which dashboard to open.
 */
public class LoginPanel extends JPanel {

    private final MainFrame mainFrame;
    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final UserDAO userDAO = new UserDAO();

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        setBackground(UITheme.BACKGROUND);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.ACCENT, 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));

        JLabel title = new JLabel("EcoCycle");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.PRIMARY_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Smart Waste Management System");
        subtitle.setFont(UITheme.FONT_LABEL);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(2, 0, 20, 0));

        card.add(title);
        card.add(subtitle);

        card.add(formRow("Email", emailField));
        card.add(Box.createVerticalStrut(10));
        card.add(formRow("Password", passwordField));
        card.add(Box.createVerticalStrut(20));

        JButton loginBtn = UITheme.primaryButton("Login");
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());
        card.add(loginBtn);

        card.add(Box.createVerticalStrut(12));

        JButton toRegister = new JButton("New citizen? Create an account");
        toRegister.setAlignmentX(Component.CENTER_ALIGNMENT);
        toRegister.setBorderPainted(false);
        toRegister.setContentAreaFilled(false);
        toRegister.setForeground(UITheme.PRIMARY);
        toRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toRegister.addActionListener(e -> mainFrame.showCard(MainFrame.CARD_REGISTER));
        card.add(toRegister);

        JLabel hint = new JLabel("Admin demo login: admin@ecocycle.com / admin123");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        hint.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        card.add(hint);

        add(card);

        // Allow pressing Enter in the password field to submit the form.
        passwordField.addActionListener(e -> doLogin());
    }

    private JPanel formRow(String labelText, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setBackground(Color.WHITE);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        row.setMaximumSize(new Dimension(280, 55));
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_LABEL);
        row.add(label, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userDAO.authenticate(email, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid email or password.",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Session.login(user);
            passwordField.setText("");
            if (user.isAdmin()) {
                mainFrame.openAdminDashboard();
            } else {
                mainFrame.openCitizenDashboard();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not reach the database. Check that MySQL is running and\n" +
                            "db.properties is configured correctly.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
