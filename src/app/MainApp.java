package app;

import member1.accounts.AccountContext;
import member1.ui.AccountAndAddressPanel;
import member1.ui.ParcelBuilderPanel;
import member1.ui.QuoteAndBookingPanel;
import member2.ui.DispatchPanel;
import member2.ui.TrackingPanel;
import member2.ui.ClaimsPanel;
import member2.ui.ReportsPanel;
import shared.InMemoryShipmentRepository;

import javax.swing.*;
import java.awt.*;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AccountContext context =
                    new AccountContext(new InMemoryShipmentRepository());

            JFrame frame = new JFrame(
                    "Multi-Carrier Parcel Shipping & Returns Platform");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1150, 800);
            frame.setLocationRelativeTo(null);

            JLabel statusBar = new JLabel();
            Runnable updateHeader = () ->
                    statusBar.setText("  Active User: " + context.getCurrentUser());

            updateHeader.run();

            // Member 1 panels - unchanged
            AccountAndAddressPanel accountPanel =
                    new AccountAndAddressPanel(context, updateHeader);

            ParcelBuilderPanel parcelPanel =
                    new ParcelBuilderPanel(context);

            QuoteAndBookingPanel quotePanel =
                    new QuoteAndBookingPanel(context);

            // Member 2 panels
            DispatchPanel dispatchPanel =
                    new DispatchPanel(context.getRepository());

            TrackingPanel trackingPanel =
                    new TrackingPanel(context.getRepository(), dispatchPanel);

            ClaimsPanel claimsPanel =
                    new ClaimsPanel(context.getRepository(), dispatchPanel);

            ReportsPanel reportsPanel =
                    new ReportsPanel(context.getRepository());

            JTabbedPane tabs = new JTabbedPane();

            tabs.addTab("1. Accounts & Addresses", accountPanel);
            tabs.addTab("2. Parcels & Bundles", parcelPanel);
            tabs.addTab("3. Compare & Book", quotePanel);
            tabs.addTab("4. Pickup & Dispatch", dispatchPanel);
            tabs.addTab("5. Tracking & Notifications", trackingPanel);
            tabs.addTab("6. Claims", claimsPanel);
            tabs.addTab("7. Reports", reportsPanel);

            tabs.addChangeListener(e -> {
                parcelPanel.refreshList();
                quotePanel.refreshDropdowns();

                if (tabs.getSelectedComponent() == dispatchPanel) {
                    dispatchPanel.refreshShipments();
                }

                if (tabs.getSelectedComponent() == trackingPanel) {
                    trackingPanel.refreshShipments();
                }

                if (tabs.getSelectedComponent() == claimsPanel) {
                    claimsPanel.refreshShipments();
                }

                if (tabs.getSelectedComponent() == reportsPanel) {
                    reportsPanel.refreshReport();
                }
            });

            frame.add(statusBar, BorderLayout.NORTH);
            frame.add(tabs, BorderLayout.CENTER);
            frame.setVisible(true);
        });
    }
}
