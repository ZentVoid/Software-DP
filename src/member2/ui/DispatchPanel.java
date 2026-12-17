package member2.ui;
import member2.dispatch.*;
import member2.lifecycle.ShipmentContext;
import member2.observer.CustomerNotificationObserver;
import member2.observer.MerchantNotificationObserver;
import member2.observer.TrackingSubject;
import shared.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class DispatchPanel extends JPanel {
    private final IShipmentRepository repository;
    private final DispatchInvoker invoker;
    private final ValidatedDispatchService dispatchService;

    private final Map<String, PickupRecord> pickupRecords = new LinkedHashMap<>();
    private final Map<String, ShipmentContext> shipmentContexts = new LinkedHashMap<>();
    private final Map<String, TrackingSubject> trackingSubjects = new LinkedHashMap<>();

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JTextField timeField = new JTextField(16);
    private final JLabel statusLabel = new JLabel("Ready.");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "Shipment ID",
                            "Merchant ID",
                            "Weight (KG)",
                            "Shipment Status",
                            "Pickup Status",
                            "Scheduled Time"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable shipmentTable = new JTable(tableModel);
    private final JTextArea auditArea = new JTextArea(8, 50);

    public DispatchPanel(IShipmentRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Shipment repository cannot be null.");
        }

        this.repository = repository;

        // n3ml Dispatch Invoker
        invoker = new DispatchInvoker();

        // n3ml Chain of Responsibility
        DispatchValidationHandler addressHandler = new AddressValidationHandler();
        DispatchValidationHandler capacityHandler = new CapacityValidationHandler(100);
        DispatchValidationHandler statusHandler = new ShipmentStatusValidationHandler();

        addressHandler.setNext(capacityHandler).setNext(statusHandler);

        // ngrb el validation chain b el Command Pattern
        dispatchService = new ValidatedDispatchService(invoker, addressHandler);

        initializeUI();
        refreshShipments();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: pickup time
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Pickup Management"));

        timeField.setText(LocalDateTime.now().plusDays(1).format(TIME_FORMAT));

        JButton refreshButton = new JButton("Refresh Shipments");
        refreshButton.addActionListener(e -> refreshShipments());

        topPanel.add(new JLabel("Scheduled Time:"));
        topPanel.add(timeField);
        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);

        // Center: shipments table
        shipmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        shipmentTable.setAutoCreateRowSorter(true);

        add(new JScrollPane(shipmentTable), BorderLayout.CENTER);

        // Bottom: action buttons and audit log
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton scheduleButton = new JButton("Schedule Pickup");
        JButton confirmButton = new JButton("Confirm Pickup");
        JButton completeButton = new JButton("Complete Pickup");
        JButton rescheduleButton = new JButton("Reschedule");
        JButton cancelButton = new JButton("Cancel Pickup");
        JButton undoButton = new JButton("Undo Last Command");

        scheduleButton.addActionListener(e -> scheduleSelectedPickup());
        confirmButton.addActionListener(e -> confirmSelectedPickup());
        completeButton.addActionListener(e -> completeSelectedPickup());
        rescheduleButton.addActionListener(e -> rescheduleSelectedPickup());
        cancelButton.addActionListener(e -> cancelSelectedPickup());
        undoButton.addActionListener(e -> undoLastCommand());

        buttonsPanel.add(scheduleButton);
        buttonsPanel.add(confirmButton);
        buttonsPanel.add(completeButton);
        buttonsPanel.add(rescheduleButton);
        buttonsPanel.add(cancelButton);
        buttonsPanel.add(undoButton);

        bottomPanel.add(buttonsPanel, BorderLayout.NORTH);

        // Audit Log
        auditArea.setEditable(false);
        auditArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));

        JPanel auditPanel = new JPanel(new BorderLayout());
        auditPanel.setBorder(BorderFactory.createTitledBorder("Dispatch Audit Log"));
        auditPanel.add(new JScrollPane(auditArea), BorderLayout.CENTER);

        bottomPanel.add(auditPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // n3rd kol el shipments mn el repository
    public void refreshShipments() {
        tableModel.setRowCount(0);

        for (Shipment shipment : repository.findAll()) {
            String shipmentId = shipment.getId();

            PickupRecord pickup = getOrCreatePickup(shipment);
            ShipmentContext context = getOrCreateContext(shipment);

            tableModel.addRow(new Object[]{
                    shipmentId,
                    shipment.getMerchantId(),
                    shipment.getTotalWeightKg(),
                    context.getCurrentStatus(),
                    pickup.getStatus() == null ? "-" : pickup.getStatus(),
                    pickup.getScheduledTime() == null
                            ? "-"
                            : pickup.getScheduledTime().format(TIME_FORMAT)
            });
        }

        refreshAuditLog();

        statusLabel.setText(
                "Total Shipments: " + repository.findAll().size()
        );
    }

    // ngeb el pickup record bta3 el shipment
    private PickupRecord getOrCreatePickup(Shipment shipment) {
        return pickupRecords.computeIfAbsent(
                shipment.getId(),
                id -> new PickupRecord(shipment)
        );
    }

    // ngeb el State Context bta3 el shipment
    private ShipmentContext getOrCreateContext(Shipment shipment) {
        return shipmentContexts.computeIfAbsent(
                shipment.getId(),
                id -> new ShipmentContext(shipment)
        );
    }

    // n3ml access lel nafs ShipmentContext mn TrackingPanel
    public ShipmentContext getShipmentContext(Shipment shipment) {
        if (shipment == null) {
            throw new IllegalArgumentException("Shipment cannot be null.");
        }

        return getOrCreateContext(shipment);
    }

    // n3ml nafs TrackingSubject le kol shipment w nregister el observers mara wa7da
    public TrackingSubject getOrCreateTrackingSubject(Shipment shipment) {
        if (shipment == null) {
            throw new IllegalArgumentException("Shipment cannot be null.");
        }

        return trackingSubjects.computeIfAbsent(shipment.getId(), id -> {
            TrackingSubject subject = new TrackingSubject(shipment);

            subject.attach(
                    new CustomerNotificationObserver("Recipient of " + id)
            );

            subject.attach(
                    new MerchantNotificationObserver(shipment.getMerchantId())
            );

            return subject;
        });
    }

    // n7aded el shipment el selected
    private Shipment getSelectedShipment() {
        int selectedRow = shipmentTable.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a shipment first."
            );
            return null;
        }

        int modelRow = shipmentTable.convertRowIndexToModel(selectedRow);
        String shipmentId = (String) tableModel.getValueAt(modelRow, 0);

        return repository.findById(shipmentId).orElse(null);
    }

    // n7awel el time mn String le LocalDateTime
    private LocalDateTime getSelectedTime() {
        try {
            LocalDateTime time = LocalDateTime.parse(
                    timeField.getText().trim(),
                    TIME_FORMAT
            );

            if (!time.isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException(
                        "Pickup time must be in the future."
                );
            }

            return time;

        } catch (Exception ex) {
            throw new IllegalArgumentException(
                    "Enter time in format yyyy-MM-dd HH:mm "
                            + "and make sure it is in the future."
            );
        }
    }

    // 1- Schedule Pickup
    private void scheduleSelectedPickup() {
        Shipment shipment = getSelectedShipment();

        if (shipment == null) {
            return;
        }

        try {
            PickupRecord pickup = getOrCreatePickup(shipment);
            LocalDateTime scheduledTime = getSelectedTime();

            boolean result = dispatchService.schedulePickup(
                    pickup,
                    scheduledTime
            );

            if (result) {
                statusLabel.setText("Pickup scheduled successfully.");

                JOptionPane.showMessageDialog(
                        this,
                        "Pickup scheduled successfully."
                );

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Pickup rejected. Validation failed.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {
            showError(ex);
        }

        refreshShipments();
    }

    // 2- Confirm Pickup
    private void confirmSelectedPickup() {
        Shipment shipment = getSelectedShipment();

        if (shipment == null) {
            return;
        }

        try {
            PickupRecord pickup = getOrCreatePickup(shipment);

            invoker.executeCommand(
                    new ConfirmPickupCmd(pickup)
            );

            statusLabel.setText("Pickup confirmed successfully.");

            JOptionPane.showMessageDialog(
                    this,
                    "Pickup confirmed successfully."
            );

        } catch (Exception ex) {
            showError(ex);
        }

        refreshShipments();
    }

    // 3- Complete Pickup
    private void completeSelectedPickup() {
        Shipment shipment = getSelectedShipment();

        if (shipment == null) {
            return;
        }

        try {
            PickupRecord pickup = getOrCreatePickup(shipment);
            ShipmentContext context = getOrCreateContext(shipment);

            // nst5dem nafs el TrackingSubject elly TrackingPanel byst5dmo
            TrackingSubject subject = getOrCreateTrackingSubject(shipment);

            invoker.executeCommand(
                    new CompletePickupCmd(pickup, context, subject)
            );

            statusLabel.setText("Shipment picked up successfully.");

            JOptionPane.showMessageDialog(
                    this,
                    "Shipment picked up successfully."
            );

        } catch (Exception ex) {
            showError(ex);
        }

        refreshShipments();
    }

    // 4- Reschedule Pickup
    private void rescheduleSelectedPickup() {
        Shipment shipment = getSelectedShipment();

        if (shipment == null) {
            return;
        }

        try {
            PickupRecord pickup = getOrCreatePickup(shipment);
            LocalDateTime newTime = getSelectedTime();

            invoker.executeCommand(
                    new ReschedulePickupCmd(pickup, newTime)
            );

            statusLabel.setText("Pickup rescheduled successfully.");

            JOptionPane.showMessageDialog(
                    this,
                    "Pickup rescheduled successfully."
            );

        } catch (Exception ex) {
            showError(ex);
        }

        refreshShipments();
    }

    // 5- Cancel Pickup
    private void cancelSelectedPickup() {
        Shipment shipment = getSelectedShipment();

        if (shipment == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel this pickup?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            PickupRecord pickup = getOrCreatePickup(shipment);

            invoker.executeCommand(
                    new CancelPickupCmd(pickup)
            );

            statusLabel.setText("Pickup cancelled successfully.");

            JOptionPane.showMessageDialog(
                    this,
                    "Pickup cancelled successfully."
            );

        } catch (Exception ex) {
            showError(ex);
        }

        refreshShipments();
    }

    // 6- Undo Last Command
    private void undoLastCommand() {
        try {
            if (invoker.getUndoCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "There are no commands to undo."
                );
                return;
            }

            invoker.undoLastCommand();

            statusLabel.setText("Last command undone successfully.");

        } catch (Exception ex) {
            showError(ex);
        }

        refreshShipments();
    }

    private void refreshAuditLog() {
        StringBuilder log = new StringBuilder();

        for (String entry : invoker.getAuditLog()) {
            log.append(entry).append("\n");
        }

        auditArea.setText(log.toString());
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Dispatch Error",
                JOptionPane.ERROR_MESSAGE
        );

        statusLabel.setText("Operation failed.");
    }
}
