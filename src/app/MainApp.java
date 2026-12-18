package app;

import model.User;
import proxy.AccountContext;
import repository.InMemoryShipmentRepository;
import ui.AccountAndAddressPanel;
import ui.ClaimsPanel;
import ui.DispatchPanel;
import ui.ParcelBuilderPanel;
import ui.QuoteAndBookingPanel;
import ui.ReportsPanel;
import ui.TrackingPanel;

import javax.swing.*;
import java.awt.*;

public class MainApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            AccountContext context = new AccountContext(new InMemoryShipmentRepository());

            JFrame frame = new JFrame("Multi-Carrier Parcel Shipping & Returns Platform");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1150, 800);
            frame.setLocationRelativeTo(null);

            JLabel statusBar = new JLabel();
            statusBar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            statusBar.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

            JTabbedPane tabs = new JTabbedPane();

            Runnable updateHeader = () -> {
                User user = context.getCurrentUser();
                boolean loggedIn = user != null;
                if (loggedIn) {
                    statusBar.setForeground(new Color(22, 101, 52));
                    statusBar.setText("Active User: " + user + "   |   Permissions enforced via Proxy");
                } else {
                    statusBar.setForeground(new Color(185, 28, 28));
                    statusBar.setText("Not logged in   |   Please log in on Tab 1 (demo password: 1234) to unlock workflows");
                    if (tabs.getTabCount() > 0) tabs.setSelectedIndex(0);
                }
                for (int i = 1; i < tabs.getTabCount(); i++) {
                    tabs.setEnabledAt(i, loggedIn);
                }
            };

            AccountAndAddressPanel accountPanel = new AccountAndAddressPanel(context, updateHeader);
            ParcelBuilderPanel parcelPanel = new ParcelBuilderPanel(context);
            QuoteAndBookingPanel quotePanel = new QuoteAndBookingPanel(context);

            DispatchPanel dispatchPanel = new DispatchPanel(
                    context.getRepository(),
                    context.getBookingService(),
                    context::getCurrentUser
            );
            TrackingPanel trackingPanel = new TrackingPanel(context.getRepository(), dispatchPanel);
            ClaimsPanel claimsPanel = new ClaimsPanel(
                    context.getRepository(),
                    dispatchPanel,
                    context.getBookingService(),
                    context::getCurrentUser
            );
            ReportsPanel reportsPanel = new ReportsPanel(context.getRepository());

            tabs.addTab("1. Accounts & Addresses", accountPanel);
            tabs.addTab("2. Parcels & Bundles", parcelPanel);
            tabs.addTab("3. Compare & Book", quotePanel);
            tabs.addTab("4. Pickup & Dispatch", dispatchPanel);
            tabs.addTab("5. Tracking & Notifications", trackingPanel);
            tabs.addTab("6. Claims", claimsPanel);
            tabs.addTab("7. Reports", reportsPanel);

            updateHeader.run();

            tabs.addChangeListener(e -> {
                parcelPanel.refreshList();
                quotePanel.refreshDropdowns();

                if (tabs.getSelectedComponent() == dispatchPanel) dispatchPanel.refreshShipments();
                if (tabs.getSelectedComponent() == trackingPanel) trackingPanel.refreshShipments();
                if (tabs.getSelectedComponent() == claimsPanel) claimsPanel.refreshShipments();
                if (tabs.getSelectedComponent() == reportsPanel) reportsPanel.refreshReport();
            });

            frame.add(statusBar, BorderLayout.NORTH);
            frame.add(tabs, BorderLayout.CENTER);
            frame.setVisible(true);
        });
    }
}