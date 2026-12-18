package ui;

import proxy.AccountContext;
import composite.Parcel;
import composite.ParcelBundle;
import composite.ShippableItem;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ParcelBuilderPanel extends JPanel {
    private final AccountContext context;
    private final DefaultListModel<ShippableItem> listModel = new DefaultListModel<ShippableItem>();
    private final JList<ShippableItem> itemList = new JList<ShippableItem>(listModel);
    private final JLabel summaryLabel = new JLabel("Select items to inspect weight/volume.");

    public ParcelBuilderPanel(AccountContext context) {
        this.context = context;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Create Individual Parcel"));
        JTextField nameF = new JTextField(10);
        JTextField contentsF = new JTextField(10);
        JTextField weightF = new JTextField("2.0", 4);
        JTextField lF = new JTextField("30", 3);
        JTextField wF = new JTextField("20", 3);
        JTextField hF = new JTextField("15", 3);
        JButton addBtn = new JButton("Add Parcel");

        addBtn.addActionListener(e -> {
            if (!checkParcelPermission()) return;
            try {
                Parcel p = new Parcel(
                        nameF.getText().trim().isEmpty() ? "Parcel" : nameF.getText().trim(),
                        contentsF.getText().trim().isEmpty() ? "General Goods" : contentsF.getText().trim(),
                        Double.parseDouble(weightF.getText()),
                        Double.parseDouble(lF.getText()),
                        Double.parseDouble(wF.getText()),
                        Double.parseDouble(hF.getText())
                );
                context.getShippableItems().add(p);
                refreshList();
                nameF.setText(""); contentsF.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric weight and dimensions.");
            }
        });

        form.add(new JLabel("Name:")); form.add(nameF);
        form.add(new JLabel("Contents:")); form.add(contentsF);
        form.add(new JLabel("Kg:")); form.add(weightF);
        form.add(new JLabel("L/W/H (cm):")); form.add(lF); form.add(wF); form.add(hF);
        form.add(addBtn);
        add(form, BorderLayout.NORTH);

        itemList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        itemList.addListSelectionListener(e -> {
            ShippableItem sel = itemList.getSelectedValue();
            if (sel != null) {
                summaryLabel.setText(String.format("Selected: %s | Weight: %.2f kg | Volume: %.0f cm3",
                        sel.getContentsSummary(), sel.getTotalWeightKg(), sel.getTotalVolumeCm3()));
            }
        });
        refreshList();
        JScrollPane scroll = new JScrollPane(itemList);
        scroll.setBorder(BorderFactory.createTitledBorder("Parcels & Consolidated Bundles (Ctrl+Click to select multiple for bundling)"));
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField bundleNameF = new JTextField("Consolidated Shipment", 15);
        JButton bundleBtn = new JButton("Bundle Selected Items (Composite)");
        bundleBtn.addActionListener(e -> {
            if (!checkParcelPermission()) return;
            List<ShippableItem> selected = itemList.getSelectedValuesList();
            if (selected.size() < 2) {
                JOptionPane.showMessageDialog(this, "Hold Ctrl and select at least 2 items to create a bundle.");
                return;
            }
            ParcelBundle bundle = new ParcelBundle(bundleNameF.getText().trim().isEmpty() ? "Bundle" : bundleNameF.getText().trim());
            for (ShippableItem s : selected) bundle.addItem(s);
            context.getShippableItems().add(bundle);
            refreshList();
        });
        btnPanel.add(new JLabel("Bundle Name:"));
        btnPanel.add(bundleNameF);
        btnPanel.add(bundleBtn);
        bottom.add(btnPanel, BorderLayout.NORTH);
        bottom.add(summaryLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
    }

    private boolean checkParcelPermission() {
        if (!context.getBookingService().canPerform(context.getCurrentUser(), "CREATE_PARCEL")) {
            String who = context.getCurrentUser() == null
                    ? "Not logged in"
                    : "Role " + context.getCurrentUser().getRole();
            JOptionPane.showMessageDialog(this,
                    "Access Denied: " + who + " cannot create parcels or bundles.\nLog in as MERCHANT or ADMIN in Tab 1.",
                    "Permission Denied (Proxy)", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    public void refreshList() {
        listModel.clear();
        for (ShippableItem item : context.getShippableItems()) {
            listModel.addElement(item);
        }
    }
}