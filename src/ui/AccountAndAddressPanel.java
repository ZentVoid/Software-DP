package ui;

import model.Address;
import model.Role;
import model.User;
import proxy.AccountContext;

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

        JPanel userPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        userPanel.setBorder(BorderFactory.createTitledBorder("Accounts, Login & Roles (Proxy Pattern)"));

        // Login / Logout row
        JPanel loginRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPasswordField loginPassword = new JPasswordField(10);
        JButton loginBtn = new JButton("Login");
        JButton logoutBtn = new JButton("Logout");
        loginBtn.setToolTipText("Log in as the selected user with the password");
        refreshUserCombo();
        loginBtn.addActionListener(e -> {
            User selected = (User) userCombo.getSelectedItem();
            String password = new String(loginPassword.getPassword());
            if (selected == null) return;
            if (context.login(selected, password)) {
                loginPassword.setText("");
                onUserChanged.run();
                JOptionPane.showMessageDialog(this, "Logged in as " + selected, "Login", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Wrong password for " + selected.getName() + ".",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        logoutBtn.addActionListener(e -> {
            if (context.getCurrentUser() == null) {
                JOptionPane.showMessageDialog(this, "No user is currently logged in.");
                return;
            }
            context.logout();
            loginPassword.setText("");
            onUserChanged.run();
            JOptionPane.showMessageDialog(this, "Logged out successfully.", "Logout", JOptionPane.INFORMATION_MESSAGE);
        });
        loginPassword.addActionListener(e -> loginBtn.doClick());
        loginRow.add(new JLabel("User:"));
        loginRow.add(userCombo);
        loginRow.add(new JLabel("Password:"));
        loginRow.add(loginPassword);
        loginRow.add(loginBtn);
        loginRow.add(logoutBtn);
        JLabel hint = new JLabel("  (demo accounts: password " + AccountContext.DEMO_PASSWORD + ")");
        hint.setForeground(Color.GRAY);
        loginRow.add(hint);

        // Create account row
        JPanel createRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField nameField = new JTextField(10);
        JPasswordField newPassword = new JPasswordField(8);
        JComboBox<Role> roleCombo = new JComboBox<Role>(Role.values());
        roleCombo.setSelectedItem(Role.CUSTOMER);
        JButton addUserBtn = new JButton("Create Account");
        addUserBtn.setToolTipText("Dispatch and Admin accounts can only be created by an Admin");
        addUserBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String password = new String(newPassword.getPassword());
            Role chosen = (Role) roleCombo.getSelectedItem();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a user name.");
                return;
            }
            if (password.length() < 4) {
                JOptionPane.showMessageDialog(this, "Password must have at least 4 characters.");
                return;
            }
            if (context.usernameExists(name)) {
                JOptionPane.showMessageDialog(this, "This user name already exists.");
                return;
            }
            boolean privileged = chosen == Role.ADMIN || chosen == Role.DISPATCH_STAFF;
            if (privileged && (context.getCurrentUser() == null || context.getCurrentUser().getRole() != Role.ADMIN)) {
                JOptionPane.showMessageDialog(this,
                        "Only an ADMIN can create " + chosen + " accounts.\nLog in as System Admin first.",
                        "Permission Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            User u = new User("U" + (context.getUsers().size() + 1), name, chosen, password);
            context.getUsers().add(u);
            context.setCurrentUser(u);
            refreshUserCombo();
            nameField.setText("");
            newPassword.setText("");
            onUserChanged.run();
        });
        createRow.add(new JLabel("New Name:")); createRow.add(nameField);
        createRow.add(new JLabel("Password:")); createRow.add(newPassword);
        createRow.add(new JLabel("Role:")); createRow.add(roleCombo);
        createRow.add(addUserBtn);

        JLabel currentRow = new JLabel("  You must log in before accessing Parcels, Booking, Dispatch, Tracking, Claims, or Reports.");
        currentRow.setForeground(Color.GRAY);

        userPanel.add(loginRow);
        userPanel.add(createRow);
        userPanel.add(currentRow);
        add(userPanel, BorderLayout.NORTH);

        addressTableModel = new DefaultTableModel(new String[]{"ID", "Label", "Street", "City", "Postal", "Country"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable addressTable = new JTable(addressTableModel);
        addressTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        refreshAddressTable();
        JScrollPane scroll = new JScrollPane(addressTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Address Book"));
        add(scroll, BorderLayout.CENTER);

        JPanel addrForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addrForm.setBorder(BorderFactory.createTitledBorder("Manage Addresses"));
        JTextField lblF = new JTextField(8);
        JTextField strF = new JTextField(10);
        JTextField ctyF = new JTextField(8);
        JTextField zipF = new JTextField(6);
        JTextField ctrF = new JTextField("USA", 5);
        JButton addAddrBtn = new JButton("Add Address");
        JButton editAddrBtn = new JButton("Edit Selected");
        JButton delAddrBtn = new JButton("Delete Selected");

        addAddrBtn.addActionListener(e -> {
            if (!checkAddressPermission()) return;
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

        editAddrBtn.addActionListener(e -> {
            if (!checkAddressPermission()) return;
            int row = addressTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an address row to edit.");
                return;
            }
            Address existing = context.getAddresses().get(row);
            JTextField eLbl = new JTextField(existing.getLabel());
            JTextField eStr = new JTextField(existing.getStreet());
            JTextField eCty = new JTextField(existing.getCity());
            JTextField eZip = new JTextField(existing.getPostalCode());
            JTextField eCtr = new JTextField(existing.getCountry());
            JPanel editPanel = new JPanel(new GridLayout(5, 2, 5, 5));
            editPanel.add(new JLabel("Label:")); editPanel.add(eLbl);
            editPanel.add(new JLabel("Street:")); editPanel.add(eStr);
            editPanel.add(new JLabel("City:")); editPanel.add(eCty);
            editPanel.add(new JLabel("Postal Code:")); editPanel.add(eZip);
            editPanel.add(new JLabel("Country:")); editPanel.add(eCtr);

            int ok = JOptionPane.showConfirmDialog(this, editPanel, "Edit Address " + existing.getId(), JOptionPane.OK_CANCEL_OPTION);
            if (ok == JOptionPane.OK_OPTION) {
                if (eLbl.getText().trim().isEmpty() || eCty.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Label and City are required.");
                    return;
                }
                context.getAddresses().set(row, new Address(
                        existing.getId(), eLbl.getText().trim(), eStr.getText().trim(),
                        eCty.getText().trim(), eZip.getText().trim(), eCtr.getText().trim()
                ));
                refreshAddressTable();
            }
        });

        delAddrBtn.addActionListener(e -> {
            if (!checkAddressPermission()) return;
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
        addrForm.add(editAddrBtn);
        addrForm.add(delAddrBtn);
        add(addrForm, BorderLayout.SOUTH);
    }

    private boolean checkAddressPermission() {
        User current = context.getCurrentUser();
        if (!context.getBookingService().canPerform(current, "MANAGE_ADDRESS")) {
            String who = (current == null) ? "Not logged in" : ("Role " + current.getRole());
            JOptionPane.showMessageDialog(this,
                    "Access Denied: " + who + " cannot edit addresses.\nPlease log in first.",
                    "Permission Denied (Proxy)", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void refreshUserCombo() {
        userCombo.removeAllItems();
        for (User u : context.getUsers()) userCombo.addItem(u);
        if (context.getCurrentUser() != null) {
            userCombo.setSelectedItem(context.getCurrentUser());
        } else if (userCombo.getItemCount() > 0) {
            userCombo.setSelectedIndex(0);
        }
    }

    private void refreshAddressTable() {
        addressTableModel.setRowCount(0);
        for (Address a : context.getAddresses()) {
            addressTableModel.addRow(new Object[]{a.getId(), a.getLabel(), a.getStreet(), a.getCity(), a.getPostalCode(), a.getCountry()});
        }
    }
}