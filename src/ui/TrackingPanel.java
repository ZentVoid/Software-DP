package ui;

import state.ShipmentContext;
import observer.TrackingSubject;
import adapter.*;
import repository.IShipmentRepository;
import model.Shipment;
import model.ShipmentStatus;
import model.TrackingEvent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class TrackingPanel extends JPanel {
    private final IShipmentRepository repository;
    private final DispatchPanel dispatchPanel;
    private final Set<String> guiObserversAttached = new HashSet<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Shipment ID", "Shipment Status", "Latest Location", "Tracking Events"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable shipmentTable = new JTable(tableModel);
    private final JTextArea historyArea = new JTextArea();
    private final JTextArea notificationArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("Ready.");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public TrackingPanel(IShipmentRepository repository, DispatchPanel dispatchPanel) {
        if (repository == null || dispatchPanel == null) {
            throw new IllegalArgumentException("Repository and DispatchPanel are required.");
        }
        this.repository = repository;
        this.dispatchPanel = dispatchPanel;
        initializeUI();
        refreshShipments();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Tracking & Notifications (Adapter + State + Observer)"));

        JButton refreshButton = new JButton("Refresh Shipments");
        JButton carrierAButton = new JButton("Import Carrier A Update");
        JButton carrierBButton = new JButton("Import Carrier B Update");
        JButton carrierCButton = new JButton("Import Carrier C Update");
        JButton importFileButton = new JButton("Import Tracking File");
        JButton deliverButton = new JButton("Mark as Delivered");

        refreshButton.addActionListener(e -> refreshShipments());
        carrierAButton.addActionListener(e -> importCarrierAUpdate());
        carrierBButton.addActionListener(e -> importCarrierBUpdate());
        carrierCButton.addActionListener(e -> importCarrierCUpdate());
        importFileButton.addActionListener(e -> importTrackingFileUpdate());
        deliverButton.addActionListener(e -> deliverSelectedShipment());

        topPanel.add(refreshButton);
        topPanel.add(carrierAButton);
        topPanel.add(carrierBButton);
        topPanel.add(carrierCButton);
        topPanel.add(importFileButton);
        topPanel.add(deliverButton);
        add(topPanel, BorderLayout.NORTH);

        shipmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        shipmentTable.setAutoCreateRowSorter(true);
        shipmentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) refreshSelectedHistory();
        });
        add(new JScrollPane(shipmentTable), BorderLayout.CENTER);

        historyArea.setEditable(false);
        historyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("Tracking History"));
        historyPanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);

        notificationArea.setEditable(false);
        notificationArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel notificationPanel = new JPanel(new BorderLayout());
        notificationPanel.setBorder(BorderFactory.createTitledBorder("Customer & Merchant Notifications"));
        notificationPanel.add(new JScrollPane(notificationArea), BorderLayout.CENTER);

        JSplitPane detailsSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, historyPanel, notificationPanel);
        detailsSplit.setResizeWeight(0.5);
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(detailsSplit, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        bottomPanel.setPreferredSize(new Dimension(1000, 240));
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void refreshShipments() {
        String selectedId = getSelectedShipmentId();
        tableModel.setRowCount(0);
        for (Shipment shipment : repository.findAll()) {
            getOrCreateSubject(shipment);
            String location = "-";
            if (!shipment.getTrackingHistory().isEmpty()) {
                TrackingEvent lastEvent = shipment.getTrackingHistory().get(shipment.getTrackingHistory().size() - 1);
                location = lastEvent.getLocation();
            }
            tableModel.addRow(new Object[]{shipment.getId(), shipment.getStatus(), location, shipment.getTrackingHistory().size()});
        }
        if (selectedId != null) {
            selectShipmentById(selectedId);
        } else if (tableModel.getRowCount() > 0) {
            shipmentTable.setRowSelectionInterval(0, 0);
        }
        refreshSelectedHistory();
        statusLabel.setText("Total Shipments: " + repository.findAll().size());
    }

    private void selectShipmentById(String shipmentId) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String currentId = (String) tableModel.getValueAt(i, 0);
            if (currentId.equals(shipmentId)) {
                int viewRow = shipmentTable.convertRowIndexToView(i);
                if (viewRow >= 0) shipmentTable.setRowSelectionInterval(viewRow, viewRow);
                return;
            }
        }
    }

    private String getSelectedShipmentId() {
        int selectedRow = shipmentTable.getSelectedRow();
        if (selectedRow < 0) return null;
        int modelRow = shipmentTable.convertRowIndexToModel(selectedRow);
        return (String) tableModel.getValueAt(modelRow, 0);
    }

    private Shipment getSelectedShipment() {
        String shipmentId = getSelectedShipmentId();
        if (shipmentId == null) {
            JOptionPane.showMessageDialog(this, "Please select a shipment first.");
            return null;
        }
        return repository.findById(shipmentId).orElse(null);
    }

    private TrackingSubject getOrCreateSubject(Shipment shipment) {
        String shipmentId = shipment.getId();
        TrackingSubject subject = dispatchPanel.getOrCreateTrackingSubject(shipment);
        if (guiObserversAttached.add(shipmentId)) {
            for (TrackingEvent event : shipment.getTrackingHistory()) {
                appendNotification(shipment, event);
            }
            subject.attach(event -> appendNotification(shipment, event));
        }
        return subject;
    }

    private void appendNotification(Shipment shipment, TrackingEvent event) {
        String customerMessage = "[CUSTOMER NOTIFICATION] Recipient of " + shipment.getId()
                + ", status: " + event.getStatus() + ", location: " + event.getLocation() + ". " + event.getMessage();
        String merchantMessage = "[MERCHANT NOTIFICATION] Merchant " + shipment.getMerchantId()
                + ", status: " + event.getStatus() + ", location: " + event.getLocation();
        notificationArea.append(customerMessage + "\n");
        notificationArea.append(merchantMessage + "\n\n");
    }

    private void importCarrierAUpdate() {
        applyCarrierUpdate(new SwiftPostTrackingAdapter(new CarrierAFeed()), ShipmentStatus.IN_TRANSIT, "Carrier A",
                ShipmentStatus.PICKED_UP, ShipmentStatus.EXCEPTION);
    }

    private void importCarrierBUpdate() {
        applyCarrierUpdate(new AeroFreightTrackingAdapter(new CarrierBFeed()), ShipmentStatus.OUT_FOR_DELIVERY, "Carrier B",
                ShipmentStatus.IN_TRANSIT);
    }

    private void importCarrierCUpdate() {
        applyCarrierUpdate(new EcoCourierTrackingAdapter(new CarrierCFeed()), ShipmentStatus.EXCEPTION, "Carrier C (EcoCourier)",
                ShipmentStatus.OUT_FOR_DELIVERY);
    }

    private void importTrackingFileUpdate() {
        JFileChooser fileChooser = new JFileChooser();
        File sampleDir = new File("sample-feeds");
        if (sampleDir.exists() && sampleDir.isDirectory()) {
            fileChooser.setCurrentDirectory(sampleDir);
        }
        fileChooser.setDialogTitle("Select Tracking File");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Tracking Files (*.txt, *.csv)", "txt", "csv"));
        if (fileChooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File selectedFile = fileChooser.getSelectedFile();
        try {
            TrackingFileFeed feed = new TrackingFileFeed(selectedFile.toPath());
            TrackingEvent event = feed.getTrackingEvent();
            ShipmentStatus[] allowedPrevious;
            switch (event.getStatus()) {
                case IN_TRANSIT:
                    allowedPrevious = new ShipmentStatus[]{ShipmentStatus.PICKED_UP, ShipmentStatus.EXCEPTION};
                    break;
                case OUT_FOR_DELIVERY:
                    allowedPrevious = new ShipmentStatus[]{ShipmentStatus.IN_TRANSIT};
                    break;
                case EXCEPTION:
                    allowedPrevious = new ShipmentStatus[]{
                            ShipmentStatus.CREATED, ShipmentStatus.RESERVED, ShipmentStatus.PICKED_UP,
                            ShipmentStatus.IN_TRANSIT, ShipmentStatus.OUT_FOR_DELIVERY
                    };
                    break;
                case DELIVERED:
                    allowedPrevious = new ShipmentStatus[]{ShipmentStatus.OUT_FOR_DELIVERY};
                    break;
                default:
                    throw new IllegalArgumentException("This tracking status is not supported for file import: " + event.getStatus());
            }
            applyCarrierUpdate(feed, event.getStatus(), "Tracking File (" + selectedFile.getName() + ")", allowedPrevious);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "File Import Error", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Tracking file import failed.");
        }
    }

    private void applyCarrierUpdate(CarrierTrackingFeed feed, ShipmentStatus expectedNewStatus,
                                    String carrierName, ShipmentStatus... allowedRequiredStatuses) {
        Shipment shipment = getSelectedShipment();
        if (shipment == null) return;
        try {
            ShipmentContext context = dispatchPanel.getShipmentContext(shipment);
            ShipmentStatus current = context.getCurrentStatus();
            boolean allowed = false;
            for (ShipmentStatus req : allowedRequiredStatuses) {
                if (current == req) {
                    allowed = true;
                    break;
                }
            }
            if (!allowed) {
                throw new IllegalStateException(carrierName + " update requires shipment status in "
                        + Arrays.toString(allowedRequiredStatuses) + ", but current status is " + current);
            }
            TrackingEvent event = feed.getTrackingEvent();
            if (event.getStatus() != expectedNewStatus) {
                throw new IllegalStateException("Unexpected tracking status from " + carrierName + ": " + event.getStatus());
            }
            TrackingSubject subject = getOrCreateSubject(shipment);
            subject.publishValidatedUpdate(event, context);
            statusLabel.setText(carrierName + " tracking update applied successfully.");
            refreshShipments();
            dispatchPanel.refreshShipments();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Tracking Update Error", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Tracking update failed.");
        }
    }

    private void deliverSelectedShipment() {
        Shipment shipment = getSelectedShipment();
        if (shipment == null) return;
        try {
            ShipmentContext context = dispatchPanel.getShipmentContext(shipment);
            if (context.getCurrentStatus() != ShipmentStatus.OUT_FOR_DELIVERY) {
                throw new IllegalStateException("Shipment must be OUT_FOR_DELIVERY before it can be delivered. Current status: " + context.getCurrentStatus());
            }
            // Prepare delivery tracking event
            TrackingEvent event = new TrackingEvent(LocalDateTime.now(), ShipmentStatus.DELIVERED,
                    "Recipient Address", "Shipment delivered successfully.", false);
            TrackingSubject subject = getOrCreateSubject(shipment);
            subject.publishValidatedUpdate(event, context);
            statusLabel.setText("Shipment delivered successfully.");
            refreshShipments();
            dispatchPanel.refreshShipments();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Delivery Error", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Delivery failed.");
        }
    }

    private void refreshSelectedHistory() {
        String shipmentId = getSelectedShipmentId();
        if (shipmentId == null) {
            historyArea.setText("Select a shipment to view its tracking history.");
            return;
        }
        Shipment shipment = repository.findById(shipmentId).orElse(null);
        if (shipment == null) {
            historyArea.setText("Shipment not found.");
            return;
        }
        StringBuilder history = new StringBuilder();
        history.append("Shipment: ").append(shipment.getId()).append("\nCurrent Status: ").append(shipment.getStatus()).append("\n\n");
        for (TrackingEvent event : shipment.getTrackingHistory()) {
            history.append("Time: ").append(event.getTimestamp().format(TIME_FORMAT))
                    .append("\nStatus: ").append(event.getStatus())
                    .append("\nLocation: ").append(event.getLocation())
                    .append("\nMessage: ").append(event.getMessage())
                    .append("\nException: ").append(event.isException())
                    .append("\n--------------------------------\n");
        }
        historyArea.setText(history.toString());
        historyArea.setCaretPosition(0);
    }
}