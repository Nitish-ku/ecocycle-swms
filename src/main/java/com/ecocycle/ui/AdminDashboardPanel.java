package com.ecocycle.ui;

import com.ecocycle.dao.BinDAO;
import com.ecocycle.dao.ComplaintDAO;
import com.ecocycle.dao.PickupRequestDAO;
import com.ecocycle.dao.TruckDAO;
import com.ecocycle.util.Session;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Admin shell: a left navigation menu plus a content area (CardLayout)
 * that swaps between the dashboard summary, bin management, truck
 * management, pickup request management, and complaint management.
 */
public class AdminDashboardPanel extends JPanel {

    private static final String CARD_HOME = "HOME";
    private static final String CARD_BINS = "BINS";
    private static final String CARD_TRUCKS = "TRUCKS";
    private static final String CARD_REQUESTS = "REQUESTS";
    private static final String CARD_COMPLAINTS = "COMPLAINTS";

    private final MainFrame mainFrame;
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel content = new JPanel(contentLayout);

    private final BinDAO binDAO = new BinDAO();
    private final TruckDAO truckDAO = new TruckDAO();
    private final PickupRequestDAO pickupRequestDAO = new PickupRequestDAO();
    private final ComplaintDAO complaintDAO = new ComplaintDAO();

    private JLabel pendingCountLabel;
    private JLabel openComplaintsLabel;
    private JLabel binsCountLabel;
    private JLabel trucksCountLabel;

    private AdminBinsPanel binsPanel;
    private AdminTrucksPanel trucksPanel;
    private AdminPickupRequestsPanel requestsPanel;
    private AdminComplaintsPanel complaintsPanel;

    public AdminDashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);

        content.setBackground(UITheme.BACKGROUND);
        content.add(buildHomeCard(), CARD_HOME);

        binsPanel = new AdminBinsPanel();
        content.add(binsPanel, CARD_BINS);

        trucksPanel = new AdminTrucksPanel();
        content.add(trucksPanel, CARD_TRUCKS);

        requestsPanel = new AdminPickupRequestsPanel();
        content.add(requestsPanel, CARD_REQUESTS);

        complaintsPanel = new AdminComplaintsPanel();
        content.add(complaintsPanel, CARD_COMPLAINTS);

        add(content, BorderLayout.CENTER);

        refreshSummary();
    }

    private void showCard(String name) {
        if (name.equals(CARD_HOME)) {
            refreshSummary();
        } else if (name.equals(CARD_BINS)) {
            binsPanel.refresh();
        } else if (name.equals(CARD_TRUCKS)) {
            trucksPanel.refresh();
        } else if (name.equals(CARD_REQUESTS)) {
            requestsPanel.refresh();
        } else if (name.equals(CARD_COMPLAINTS)) {
            complaintsPanel.refresh();
        }
        contentLayout.show(content, name);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("EcoCycle - Admin Portal");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        String name = Session.getCurrentUser() != null ? Session.getCurrentUser().getName() : "";
        JLabel welcome = new JLabel("Welcome, " + name + "  ");
        welcome.setForeground(Color.WHITE);
        welcome.setFont(UITheme.FONT_LABEL);
        header.add(welcome, BorderLayout.EAST);

        return header;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        sidebar.add(navButton("Dashboard", () -> showCard(CARD_HOME)));
        sidebar.add(navButton("Manage Bins", () -> showCard(CARD_BINS)));
        sidebar.add(navButton("Manage Trucks", () -> showCard(CARD_TRUCKS)));
        sidebar.add(navButton("Pickup Requests", () -> showCard(CARD_REQUESTS)));
        sidebar.add(navButton("Complaints", () -> showCard(CARD_COMPLAINTS)));
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(navButton("Logout", this::logout));

        return sidebar;
    }

    private JButton navButton(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(210, 42));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setBackground(UITheme.SIDEBAR);
        b.setForeground(Color.WHITE);
        b.setFont(UITheme.FONT_LABEL);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    private JPanel buildHomeCard() {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.BACKGROUND);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        panel.add(UITheme.heading("Operations Summary"));
        panel.add(Box.createVerticalStrut(20));

        JPanel tiles = new JPanel(new GridLayout(1, 4, 20, 0));
        tiles.setBackground(UITheme.BACKGROUND);
        tiles.setMaximumSize(new Dimension(900, 120));
        tiles.setAlignmentX(Component.LEFT_ALIGNMENT);

        pendingCountLabel = new JLabel("0");
        openComplaintsLabel = new JLabel("0");
        binsCountLabel = new JLabel("0");
        trucksCountLabel = new JLabel("0");

        tiles.add(statTile("Pending Pickups", pendingCountLabel));
        tiles.add(statTile("Open Complaints", openComplaintsLabel));
        tiles.add(statTile("Total Bins", binsCountLabel));
        tiles.add(statTile("Total Trucks", trucksCountLabel));

        panel.add(tiles);

        JButton refreshBtn = UITheme.secondaryButton("Refresh");
        refreshBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        refreshBtn.addActionListener(e -> refreshSummary());
        panel.add(Box.createVerticalStrut(20));
        panel.add(refreshBtn);

        return panel;
    }

    private JPanel statTile(String label, JLabel valueLabel) {
        JPanel tile = new JPanel();
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBackground(Color.WHITE);
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.ACCENT, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        valueLabel.setForeground(UITheme.PRIMARY_DARK);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel captionLabel = new JLabel(label);
        captionLabel.setFont(UITheme.FONT_LABEL);
        captionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        tile.add(valueLabel);
        tile.add(captionLabel);
        return tile;
    }

    private void refreshSummary() {
        try {
            pendingCountLabel.setText(String.valueOf(pickupRequestDAO.countByStatus("PENDING")));
            openComplaintsLabel.setText(String.valueOf(complaintDAO.countByStatus("OPEN")));
            binsCountLabel.setText(String.valueOf(binDAO.countAll()));
            trucksCountLabel.setText(String.valueOf(truckDAO.countAll()));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load dashboard summary.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        Session.logout();
        mainFrame.returnToLogin();
    }
}
