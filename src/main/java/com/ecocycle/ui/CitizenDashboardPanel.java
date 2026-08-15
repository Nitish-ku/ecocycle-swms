package com.ecocycle.ui;

import com.ecocycle.model.User;
import com.ecocycle.util.Session;

import javax.swing.*;
import java.awt.*;

/**
 * Citizen shell: a left navigation menu plus a content area (CardLayout)
 * that swaps between the pickup request form, my-pickups table, complaint
 * form, my-complaints table, and a simple profile view.
 */
public class CitizenDashboardPanel extends JPanel {

    private static final String CARD_HOME = "HOME";
    private static final String CARD_NEW_PICKUP = "NEW_PICKUP";
    private static final String CARD_MY_PICKUPS = "MY_PICKUPS";
    private static final String CARD_REPORT_ISSUE = "REPORT_ISSUE";
    private static final String CARD_MY_COMPLAINTS = "MY_COMPLAINTS";
    private static final String CARD_PROFILE = "PROFILE";

    private final MainFrame mainFrame;
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel content = new JPanel(contentLayout);
    private MyPickupsPanel myPickupsPanel;
    private MyComplaintsPanel myComplaintsPanel;

    public CitizenDashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());

        User user = Session.getCurrentUser();

        add(buildHeader(user), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);

        content.setBackground(UITheme.BACKGROUND);
        content.add(buildHomeCard(user), CARD_HOME);

        PickupRequestFormPanel pickupForm = new PickupRequestFormPanel(() -> {
            myPickupsPanel.refresh();
            showCard(CARD_MY_PICKUPS);
        });
        content.add(pickupForm, CARD_NEW_PICKUP);

        myPickupsPanel = new MyPickupsPanel();
        content.add(myPickupsPanel, CARD_MY_PICKUPS);

        ComplaintFormPanel complaintForm = new ComplaintFormPanel(() -> {
            myComplaintsPanel.refresh();
            showCard(CARD_MY_COMPLAINTS);
        });
        content.add(complaintForm, CARD_REPORT_ISSUE);

        myComplaintsPanel = new MyComplaintsPanel();
        content.add(myComplaintsPanel, CARD_MY_COMPLAINTS);

        content.add(buildProfileCard(user), CARD_PROFILE);

        add(content, BorderLayout.CENTER);
    }

    private void showCard(String name) {
        if (name.equals(CARD_MY_PICKUPS)) {
            myPickupsPanel.refresh();
        } else if (name.equals(CARD_MY_COMPLAINTS)) {
            myComplaintsPanel.refresh();
        }
        contentLayout.show(content, name);
    }

    private JPanel buildHeader(User user) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("EcoCycle - Citizen Portal");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JLabel welcome = new JLabel("Welcome, " + (user != null ? user.getName() : "") + "  ");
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

        sidebar.add(navButton("Home", () -> showCard(CARD_HOME)));
        sidebar.add(navButton("Request Pickup", () -> showCard(CARD_NEW_PICKUP)));
        sidebar.add(navButton("My Pickups", () -> showCard(CARD_MY_PICKUPS)));
        sidebar.add(navButton("Report Bin Issue", () -> showCard(CARD_REPORT_ISSUE)));
        sidebar.add(navButton("My Complaints", () -> showCard(CARD_MY_COMPLAINTS)));
        sidebar.add(navButton("My Profile", () -> showCard(CARD_PROFILE)));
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

    private JPanel buildHomeCard(User user) {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.BACKGROUND);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel h = UITheme.heading("Welcome back" + (user != null ? ", " + user.getName() : "") + "!");
        h.setFont(UITheme.FONT_TITLE);
        panel.add(h);
        panel.add(Box.createVerticalStrut(10));

        JLabel p = new JLabel("<html><body style='width:500px'>Use the menu on the left to request a "
                + "waste pickup, report an overflowing or damaged bin, or check the status of your "
                + "previous requests and complaints.</body></html>");
        p.setFont(UITheme.FONT_LABEL);
        panel.add(p);

        return panel;
    }

    private JPanel buildProfileCard(User user) {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.BACKGROUND);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        panel.add(UITheme.heading("My Profile"));
        panel.add(Box.createVerticalStrut(20));

        if (user != null) {
            panel.add(profileRow("Name", user.getName()));
            panel.add(profileRow("Email", user.getEmail()));
            panel.add(profileRow("Phone", user.getPhone()));
            panel.add(profileRow("Address", user.getAddress()));
            panel.add(profileRow("Role", user.getRole()));
        }
        return panel;
    }

    private JPanel profileRow(String label, String value) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        row.setBackground(UITheme.BACKGROUND);
        JLabel l = new JLabel(label + ": ");
        l.setFont(UITheme.FONT_BUTTON);
        JLabel v = new JLabel(value != null ? value : "");
        v.setFont(UITheme.FONT_LABEL);
        row.add(l);
        row.add(v);
        return row;
    }

    private void logout() {
        Session.logout();
        mainFrame.returnToLogin();
    }
}
