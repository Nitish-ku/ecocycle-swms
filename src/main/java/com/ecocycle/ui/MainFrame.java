package com.ecocycle.ui;

import javax.swing.*;
import java.awt.*;

/**
 * The single application window. Uses a CardLayout to swap between the
 * top-level screens: Login, Register, Citizen Dashboard, Admin Dashboard.
 */
public class MainFrame extends JFrame {

    public static final String CARD_LOGIN = "LOGIN";
    public static final String CARD_REGISTER = "REGISTER";
    public static final String CARD_CITIZEN = "CITIZEN";
    public static final String CARD_ADMIN = "ADMIN";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    private CitizenDashboardPanel citizenDashboardPanel;
    private AdminDashboardPanel adminDashboardPanel;

    public MainFrame() {
        super("EcoCycle - Smart Waste Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        LoginPanel loginPanel = new LoginPanel(this);
        RegisterPanel registerPanel = new RegisterPanel(this);

        cards.add(loginPanel, CARD_LOGIN);
        cards.add(registerPanel, CARD_REGISTER);
        // Citizen and Admin dashboards are (re)built fresh on each login so
        // their data always reflects the newly logged-in user.

        add(cards);
        showCard(CARD_LOGIN);
    }

    public void showCard(String name) {
        cardLayout.show(cards, name);
    }

    /** Called by LoginPanel after a successful citizen login. */
    public void openCitizenDashboard() {
        citizenDashboardPanel = new CitizenDashboardPanel(this);
        cards.add(citizenDashboardPanel, CARD_CITIZEN);
        showCard(CARD_CITIZEN);
    }

    /** Called by LoginPanel after a successful admin login. */
    public void openAdminDashboard() {
        adminDashboardPanel = new AdminDashboardPanel(this);
        cards.add(adminDashboardPanel, CARD_ADMIN);
        showCard(CARD_ADMIN);
    }

    /** Called by dashboards on logout. */
    public void returnToLogin() {
        if (citizenDashboardPanel != null) {
            cards.remove(citizenDashboardPanel);
            citizenDashboardPanel = null;
        }
        if (adminDashboardPanel != null) {
            cards.remove(adminDashboardPanel);
            adminDashboardPanel = null;
        }
        showCard(CARD_LOGIN);
    }
}
