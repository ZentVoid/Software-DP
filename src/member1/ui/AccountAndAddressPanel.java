package member1.ui;

import member1.accounts.AccountContext;
import shared.Address;
import shared.Role;
import shared.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AccountAndAddressPanel extends JPanel {
    private final AccountContext context;
    private final Runnable onUserChanged;
    private final JComboBox<User> userCombo = new JComboBox<User>();
    private final DefaultTableModel addressTableModel;

    public AccountAndAddressPanel(AccountContext context, Runnable onUserChanged) {
        this.context = context;
        this.onUserChanged = onUserChanged;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: Active User & Registration
        JPanel userPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        userPanel.setBorder(BorderFactory.createTitledBorder("Accounts & Role Switching (Proxy Pattern)"));

        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        switchRow.add(new JLabel("Active User:"));
        refreshUserCombo();
        userCombo.addActionListener(e -> {
            User selected = (User) userCombo.getSelectedItem();
            if (selected != null) {
                context.setCurrentUser(selected);
                onUserChanged.run();
            }
        });
        switchRow.add(userCombo);

        JPanel createRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField nameField = new JTextField(12);
        JComboBox<Role> roleCombo = new JComboBox<Role>(Role.values());
        JButton addUserBtn = new JButton("Create Account");
        addUserBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a user name.");
                return;
            }
            User u = new User("U" + (context.getUsers().size() + 1), name, (Role) roleCombo.getSelectedItem());
            context.getUsers().add(u);
            context.setCurrentUser(u);
            refreshUserCombo();
            nameField.setText("");
            onUserChanged.run();
        });
        createRow.add(new JLabel("New Name:"));
        createRow.add(nameField);
        createRow.add(new JLabel("Role:"));
        createRow.add(roleCombo);
        createRow.add(addUserBtn);

        userPanel.add(switchRow);
        userPanel.add(createRow);
        add(userPanel, BorderLayout.NORTH);

        // Center: Address Book Table
        addressTableModel = new DefaultTableModel(new String[]{"ID", "Label", "Street", "City", "Postal", "Country"}, 0);
        JTable addressTable = new JTable(addressTableModel);
        refreshAddressTable();
        JScrollPane scroll = new JScrollPane(addressTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Address Book"));
        add(scroll, BorderLayout.CENTER);

        // Bottom: Add / Delete Address
        JPanel addrForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addrForm.setBorder(BorderFactory.createTitledBorder("Add Address"));
        JTextField lblF = new JTextField(8);
        JTextField strF = new JTextField(10);
        JTextField ctyF = new JTextField(8);
        JTextField zipF = new JTextField(6);
        JTextField ctrF = new JTextField("USA", 5);
        JButton addAddrBtn = new JButton("Add Address");
        JButton delAddrBtn = new JButton("Delete Selected");

        addAddrBtn.addActionListener(e -> {
            if (!context.getBookingService().canPerform(context.getCurrentUser(), "MANAGE_ADDRESS")) {
                JOptionPane.showMessageDialog(this, "Access Denied: Your role cannot edit addresses.");
                return;
            }
            if (lblF.getText().trim().isEmpty() || ctyF.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Label and City are required.");
                return;
            }
            Address a = new Address("A" + (context.getAddresses().size() + 1),
                    lblF.getText().trim(), strF.getText().trim(), ctyF.getText().trim(),
                    zipF.getText().trim(), ctrF.getText().trim());
            context.getAddresses().add(a);
            refreshAddressTable();
            lblF.setText(""); strF.setText(""); ctyF.setText(""); zipF.setText("");
        });

        delAddrBtn.addActionListener(e -> {
            int row = addressTable.getSelectedRow();
            if (row >= 0) {
                context.getAddresses().remove(row);
                refreshAddressTable();
            }
        });

        addrForm.add(new JLabel("Label:")); addrForm.add(lblF);
        addrForm.add(new JLabel("Street:")); addrForm.add(strF);
        addrForm.add(new JLabel("City:")); addrForm.add(ctyF);
        addrForm.add(new JLabel("Postal:")); addrForm.add(zipF);
        addrForm.add(new JLabel("Country:")); addrForm.add(ctrF);
        addrForm.add(addAddrBtn);
        addrForm.add(delAddrBtn);
        add(addrForm, BorderLayout.SOUTH);
    }

    private void refreshUserCombo() {
        userCombo.removeAllItems();
        for (User u : context.getUsers()) userCombo.addItem(u);
        userCombo.setSelectedItem(context.getCurrentUser());
    }

    private void refreshAddressTable() {
        addressTableModel.setRowCount(0);
        for (Address a : context.getAddresses()) {
            addressTableModel.addRow(new Object[]{a.getId(), a.getLabel(), a.getStreet(), a.getCity(), a.getPostalCode(), a.getCountry()});
        }
    }
}