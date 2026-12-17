package member1;

import member1.accounts.AccountContext;
import member1.ui.AccountAndAddressPanel;
import member1.ui.ParcelBuilderPanel;
import member1.ui.QuoteAndBookingPanel;
import shared.InMemoryShipmentRepository;

import javax.swing.*;
import java.awt.*;

public class Member1TestMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AccountContext context = new AccountContext(new InMemoryShipmentRepository());

            JFrame frame = new JFrame("Member 1 Standalone - Multi-Carrier Shipping");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(950, 680);
            frame.setLocationRelativeTo(null);

            JLabel statusBar = new JLabel();
            Runnable updateHeader = () -> statusBar.setText("  Active User: " + context.getCurrentUser());
            updateHeader.run();

            AccountAndAddressPanel accountPanel = new AccountAndAddressPanel(context, updateHeader);
            ParcelBuilderPanel parcelPanel = new ParcelBuilderPanel(context);
            QuoteAndBookingPanel quotePanel = new QuoteAndBookingPanel(context);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("1. Accounts & Addresses", accountPanel);
            tabs.addTab("2. Parcels & Bundles", parcelPanel);
            tabs.addTab("3. Compare & Book", quotePanel);
            tabs.addChangeListener(e -> {
                parcelPanel.refreshList();
                quotePanel.refreshDropdowns();
            });

            frame.add(statusBar, BorderLayout.NORTH);
            frame.add(tabs, BorderLayout.CENTER);
            frame.setVisible(true);
        });
    }
}