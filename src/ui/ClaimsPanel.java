package ui;

import chainofresponsibility.*;
import state.ShipmentContext;
import model.*;
import repository.*;
import proxy.IPermissionChecker;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

public class ClaimsPanel extends JPanel {
    private final IShipmentRepository repository;
    private final DispatchPanel dispatchPanel;
    private final IPermissionChecker permissionChecker;
    private final Supplier<User> activeUserSupplier;

    private final JComboBox<Shipment> shipmentCombo = new JComboBox<>();
    private final JComboBox<ClaimType> claimTypeCombo = new JComboBox<>(ClaimType.values());
    private final JTextField amountField = new JTextField(12);
    private final JCheckBox evidenceCheck = new JCheckBox("Evidence Provided");
    private final JTextArea resultArea = new JTextArea(10, 45);
    private final JLabel statusLabel = new JLabel("Ready.");
    private static final DateTimeFormatter LABEL_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ClaimsPanel(IShipmentRepository repository, DispatchPanel dispatchPanel) {
        this(repository, dispatchPanel, (user, action) -> true, () -> null);
    }

    public ClaimsPanel(IShipmentRepository repository, DispatchPanel dispatchPanel,
                       IPermissionChecker permissionChecker, Supplier<User> activeUserSupplier) {
        if (repository == null || dispatchPanel == null) {
            throw new IllegalArgumentException("Repository and DispatchPanel are required.");
        }
        this.repository = repository;
        this.dispatchPanel = dispatchPanel;
        this.permissionChecker = permissionChecker;
        this.activeUserSupplier = activeUserSupplier;
        initializeUI();
        refreshShipments();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Submit Claim / Return"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Select Shipment:"), gbc);
        gbc.gridx = 1; formPanel.add(shipmentCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Claim Type:"), gbc);
        gbc.gridx = 1; formPanel.add(claimTypeCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Claim Amount ($):"), gbc);
        gbc.gridx = 1; formPanel.add(amountField, gbc);
        gbc.gridx = 1; gbc.gridy = 3; formPanel.add(evidenceCheck, gbc);

        JButton refreshButton = new JButton("Refresh Shipments");
        refreshButton.addActionListener(e -> refreshShipments());
        JButton submitButton = new JButton("Submit Claim");
        submitButton.addActionListener(e -> submitClaim());
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonsPanel.add(submitButton);
        buttonsPanel.add(refreshButton);
        gbc.gridx = 1; gbc.gridy = 4; formPanel.add(buttonsPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        resultArea.setEditable(false);
        resultArea.setLineWrap(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Claim Result / Return Label Preview"));
        resultPanel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        add(resultPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        shipmentCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Shipment) {
                    Shipment shipment = (Shipment) value;
                    setText(shipment.getId() + " - " + shipment.getStatus());
                }
                return this;
            }
        });
    }

    public void refreshShipments() {
        String selectedId = null;
        Shipment selected = (Shipment) shipmentCombo.getSelectedItem();
        if (selected != null) selectedId = selected.getId();

        shipmentCombo.removeAllItems();
        for (Shipment shipment : repository.findAll()) {
            shipmentCombo.addItem(shipment);
        }
        if (selectedId != null) {
            for (int i = 0; i < shipmentCombo.getItemCount(); i++) {
                if (shipmentCombo.getItemAt(i).getId().equals(selectedId)) {
                    shipmentCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        statusLabel.setText("Available Shipments: " + shipmentCombo.getItemCount());
    }

    private void submitClaim() {
        if (permissionChecker != null && activeUserSupplier != null && activeUserSupplier.get() != null) {
            User user = activeUserSupplier.get();
            if (!permissionChecker.canPerform(user, "FILE_RETURN")) {
                showError("Access Denied: Role " + user.getRole() + " cannot submit claims/returns.\nSwitch to CUSTOMER, MERCHANT, or ADMIN in Tab 1.");
                return;
            }
        }

        Shipment shipment = (Shipment) shipmentCombo.getSelectedItem();
        if (shipment == null) {
            showError("Please select a shipment.");
            return;
        }
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            if (!Double.isFinite(amount) || amount < 0) {
                throw new IllegalArgumentException("Claim amount must be a valid non-negative number.");
            }
            ClaimType type = (ClaimType) claimTypeCombo.getSelectedItem();
            boolean evidenceProvided = evidenceCheck.isSelected();
            ClaimRequest request = new ClaimRequest(shipment, type, amount, evidenceProvided, LocalDateTime.now());
            ShipmentContext context = dispatchPanel.getShipmentContext(shipment);

            ClaimHandler returnWindow = new ReturnWindowHandler();
            ClaimHandler eligibility = new EligibilityStateHandler();
            ClaimHandler evidence = new EvidenceCheckHandler();
            ClaimHandler settlement = new StateAwareClaimSettlementHandler(context);
            returnWindow.setNext(eligibility).setNext(evidence).setNext(settlement);

            resultArea.setText("");
            boolean approved = returnWindow.handle(request);
            if (approved) {
                String result = "CLAIM APPROVED\n\n"
                        + "Shipment ID: " + shipment.getId()
                        + "\nClaim Type: " + type
                        + "\nRequested Amount: $" + amount
                        + "\nEvidence Provided: " + evidenceProvided
                        + "\nFinal Shipment Status: " + shipment.getStatus();
                if (type == ClaimType.RETURN) {
                    result += "\n\n" + generateReturnLabel(shipment);
                    statusLabel.setText("Return claim approved. Return label generated.");
                } else {
                    statusLabel.setText("Claim approved successfully.");
                }
                resultArea.setText(result);
            } else {
                String reason = returnWindow.getLastFailureReason();
                if (reason == null || reason.isEmpty()) {
                    reason = "Please check the validation requirements.";
                }
                resultArea.setText("CLAIM REJECTED\n\n"
                        + "Shipment ID: " + shipment.getId()
                        + "\nClaim Type: " + type
                        + "\nRequested Amount: $" + amount
                        + "\nReason: " + reason);
                statusLabel.setText("Claim rejected: " + reason);
            }
            refreshShipments();
            dispatchPanel.refreshShipments();
        } catch (NumberFormatException ex) {
            showError("Please enter a valid claim amount.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private String generateReturnLabel(Shipment shipment) {
        StringBuilder label = new StringBuilder();
        label.append("\n==============================================\n");
        label.append("          SIMULATED RETURN SHIPPING LABEL\n");
        label.append("              PREVIEW ONLY\n");
        label.append("==============================================\n");
        label.append("Return Reference : RETURN-").append(shipment.getId()).append("\n");
        label.append("Original Shipment: ").append(shipment.getId()).append("\n");
        label.append("Generated At     : ").append(LocalDateTime.now().format(LABEL_TIME_FORMAT)).append("\n");
        label.append("----------------------------------------------\n");
        label.append("CARRIER INFORMATION\n");
        label.append("Carrier          : ").append(shipment.getCarrierId() == null ? "Not specified" : shipment.getCarrierId()).append("\n");
        label.append("Service Tier     : ").append(shipment.getServiceTier() == null ? "Not specified" : shipment.getServiceTier()).append("\n");
        label.append("Package Weight   : ").append(shipment.getTotalWeightKg()).append(" kg\n");
        label.append("----------------------------------------------\n");
        label.append("FROM - CUSTOMER RETURN ADDRESS\n");
        label.append(formatAddress(shipment.getRecipient())).append("\n");
        label.append("----------------------------------------------\n");
        label.append("TO - MERCHANT RETURN ADDRESS\n");
        label.append(formatAddress(shipment.getSender())).append("\n");
        label.append("----------------------------------------------\n");
        label.append("Shipment Status  : ").append(shipment.getStatus()).append("\n");
        label.append("==============================================\n");
        label.append("This is a simulated return label for project demonstration.\n");
        label.append("==============================================");
        return label.toString();
    }

    private String formatAddress(Address address) {
        if (address == null) return "Address information is not available.\n";
        return "Name/Label       : " + address.getLabel()
                + "\nStreet           : " + address.getStreet()
                + "\nCity             : " + address.getCity()
                + "\nPostal Code      : " + address.getPostalCode()
                + "\nCountry          : " + address.getCountry() + "\n";
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Claims Error", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("Operation failed.");
    }
}