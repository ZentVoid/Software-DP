package tests;

import abstractfactory.*;
import adapter.*;
import builder.*;
import chainofresponsibility.*;
import command.*;
import composite.*;
import decorator.*;
import model.*;
import observer.*;
import proxy.*;
import reports.*;
import repository.*;
import state.*;
import strategy.*;
import ui.*;
import proxy.AccountContext;
import ui.AccountAndAddressPanel;
import ui.ParcelBuilderPanel;
import ui.QuoteAndBookingPanel;
import repository.InMemoryShipmentRepository;

import javax.swing.*;
import java.awt.*;

public class BookingWorkspaceDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AccountContext context = new AccountContext(new InMemoryShipmentRepository());

            JFrame frame = new JFrame("Member 1 Standalone - Multi-Carrier Shipping");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(950, 680);
            frame.setLocationRelativeTo(null);

            JLabel statusBar = new JLabel();
            Runnable updateHeader = () -> statusBar.setText("  Active User: " + (context.getCurrentUser() == null ? "Not logged in (log in on Tab 1)" : context.getCurrentUser()));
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