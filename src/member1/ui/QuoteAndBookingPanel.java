package member1.ui;

import member1.accounts.AccountContext;
import member1.packing.ShippableItem;
import member1.quoting.*;
import shared.Address;
import shared.Shipment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class QuoteAndBookingPanel extends JPanel {
    private final AccountContext context;
    private final JComboBox<Address> senderCombo = new JComboBox<Address>();
    private final JComboBox<Address> recipientCombo = new JComboBox<Address>();
    private final JComboBox<ShippableItem> itemCombo = new JComboBox<ShippableItem>();
    private final JComboBox<String> tierCombo = new JComboBox<String>(new String[]{"Standard", "Express", "Overnight"});
    private final JTextField distanceField = new JTextField("250", 5);
    private final JCheckBox insuranceChk = new JCheckBox("Insurance (+$8.00)");
    private final JCheckBox signatureChk = new JCheckBox("Signature (+$4.50)");
    private final JCheckBox fragileChk = new JCheckBox("Fragile (+$6.00)");

    private final DefaultTableModel quoteModel = new DefaultTableModel(
            new String[]{"Carrier", "Pricing Strategy", "Est. Days", "Total Cost ($)", "Included Services"}, 0);
    private final JTable quoteTable = new JTable(quoteModel);
    private final JTextArea labelArea = new JTextArea(9, 50);

    private final List<CarrierFactory> lastFactories = new ArrayList<CarrierFactory>();
    private final List<Quote> lastQuotes = new ArrayList<Quote>();

    public QuoteAndBookingPanel(AccountContext context) {
        this.context = context;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top controls
        JPanel top = new JPanel(new GridLayout(3, 1, 5, 5));
        top.setBorder(BorderFactory.createTitledBorder("Compare Carriers & Book Shipment (Abstract Factory + Strategy + Decorator + Builder)"));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("From:")); row1.add(senderCombo);
        row1.add(new JLabel("To:")); row1.add(recipientCombo);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Item/Bundle:")); row2.add(itemCombo);
        row2.add(new JLabel("Speed:")); row2.add(tierCombo);
        row2.add(new JLabel("Distance (km):")); row2.add(distanceField);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row3.add(insuranceChk); row3.add(signatureChk); row3.add(fragileChk);
        JButton compareBtn = new JButton("Compare Rates");
        compareBtn.addActionListener(e -> compareQuotes());
        row3.add(compareBtn);

        top.add(row1); top.add(row2); top.add(row3);
        add(top, BorderLayout.NORTH);

        // Center table
        add(new JScrollPane(quoteTable), BorderLayout.CENTER);

        // Bottom: Reserve button + Label preview
        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        JButton reserveBtn = new JButton("Reserve Selected Carrier & Generate Label");
        reserveBtn.addActionListener(e -> bookSelected());
        labelArea.setEditable(false);
        labelArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        bottom.add(reserveBtn, BorderLayout.NORTH);
        bottom.add(new JScrollPane(labelArea), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshDropdowns();
    }

    public void refreshDropdowns() {
        senderCombo.removeAllItems();
        recipientCombo.removeAllItems();
        for (Address a : context.getAddresses()) {
            senderCombo.addItem(a);
            recipientCombo.addItem(a);
        }
        if (recipientCombo.getItemCount() > 1) recipientCombo.setSelectedIndex(1);

        itemCombo.removeAllItems();
        for (ShippableItem item : context.getShippableItems()) {
            itemCombo.addItem(item);
        }
    }

    private void compareQuotes() {
        ShippableItem item = (ShippableItem) itemCombo.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Create or select a parcel/bundle first.");
            return;
        }
        double dist;
        try {
            dist = Double.parseDouble(distanceField.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric distance.");
            return;
        }

        String tier = (String) tierCombo.getSelectedItem();
        quoteModel.setRowCount(0);
        lastFactories.clear();
        lastQuotes.clear();

        for (CarrierFactory factory : context.getCarrierFactories()) {
            ServiceRules rules = factory.createServiceRules();
            if (!rules.supportsTier(tier) || item.getTotalWeightKg() > rules.getMaxWeightKg()) {
                continue;
            }
            PricingStrategy strategy = factory.createPricingStrategy();
            double base = strategy.calculateBaseRate(item, dist, tier);
            Quote quote = new BaseQuote(factory.getCarrierId(), tier, base);

            if (insuranceChk.isSelected()) quote = new InsuranceDecorator(quote, 8.00);
            if (signatureChk.isSelected()) quote = new SignatureDecorator(quote);
            if (fragileChk.isSelected())   quote = new FragileHandlingDecorator(quote);

            lastFactories.add(factory);
            lastQuotes.add(quote);
            quoteModel.addRow(new Object[]{
                    factory.getDisplayName(),
                    strategy.getStrategyName(),
                    rules.getEstimatedDays(tier) + " days",
                    String.format("$%.2f", quote.getCost()),
                    quote.getDescription()
            });
        }
    }

    private void bookSelected() {
        int row = quoteTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Click Compare Rates and select a carrier row first.");
            return;
        }
        try {
            Shipment s = context.getBookingService().bookShipment(
                    context.getCurrentUser(),
                    (Address) senderCombo.getSelectedItem(),
                    (Address) recipientCombo.getSelectedItem(),
                    (ShippableItem) itemCombo.getSelectedItem(),
                    lastFactories.get(row),
                    lastQuotes.get(row)
            );
            labelArea.setText(s.getLabelText() + "\n\nSaved to Repository! Total Shipments: " + context.getRepository().findAll().size());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}