package member2.ui;
import member2.lifecycle.ShipmentContext;
import member2.observer.TrackingSubject;
import member2.tracking.CarrierAFeed;
import member2.tracking.CarrierBFeed;
import member2.tracking.CarrierCFeed;
import member2.tracking.CarrierTrackingFeed;
import member2.tracking.TrackingFeedAdapter;
import member2.tracking.TrackingFileFeed;
import shared.IShipmentRepository;
import shared.Shipment;
import shared.ShipmentStatus;
import shared.TrackingEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;
public class TrackingPanel extends JPanel {
    private final IShipmentRepository repository;
    private final DispatchPanel dispatchPanel;
    // n7afez 3la el shipments elly et3mlha attach lel GUI observer
    private final Set<String> guiObserversAttached = new HashSet<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Shipment ID","Shipment Status","Latest Location","Tracking Events"},0) {
        @Override
        public boolean isCellEditable(int row,int column) {
            return false;
        }
    };
    private final JTable shipmentTable = new JTable(tableModel);
    private final JTextArea historyArea = new JTextArea();
    private final JTextArea notificationArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("Ready.");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public TrackingPanel(IShipmentRepository repository,DispatchPanel dispatchPanel) {
        if(repository == null || dispatchPanel == null) {
            throw new IllegalArgumentException("Repository and DispatchPanel are required.");
        }
        this.repository = repository;
        this.dispatchPanel = dispatchPanel;
        initializeUI();
        refreshShipments();
    }
    private void initializeUI() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        // Top panel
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
        add(topPanel,BorderLayout.NORTH);
        // Shipments table
        shipmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        shipmentTable.setAutoCreateRowSorter(true);
        shipmentTable.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()) {
                refreshSelectedHistory();
            }
        });
        add(new JScrollPane(shipmentTable),BorderLayout.CENTER);
        // Tracking history
        historyArea.setEditable(false);
        historyArea.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("Tracking History"));
        historyPanel.add(new JScrollPane(historyArea),BorderLayout.CENTER);
        // Notifications
        notificationArea.setEditable(false);
        notificationArea.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
        JPanel notificationPanel = new JPanel(new BorderLayout());
        notificationPanel.setBorder(BorderFactory.createTitledBorder("Customer & Merchant Notifications"));
        notificationPanel.add(new JScrollPane(notificationArea),BorderLayout.CENTER);
        // Split history and notifications
        JSplitPane detailsSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,historyPanel,notificationPanel);
        detailsSplit.setResizeWeight(0.5);
        JPanel bottomPanel = new JPanel(new BorderLayout(5,5));
        bottomPanel.add(detailsSplit,BorderLayout.CENTER);
        bottomPanel.add(statusLabel,BorderLayout.SOUTH);
        bottomPanel.setPreferredSize(new Dimension(1000,240));
        add(bottomPanel,BorderLayout.SOUTH);
    }
    // n3rd kol el shipments mn el repository
    public void refreshShipments() {
        String selectedId = getSelectedShipmentId();
        tableModel.setRowCount(0);
        for(Shipment shipment : repository.findAll()) {
            // n3ml attach lel GUI observer mn awel ma el shipment tban
            getOrCreateSubject(shipment);
            String location = "-";
            if(!shipment.getTrackingHistory().isEmpty()) {
                TrackingEvent lastEvent = shipment.getTrackingHistory().get(shipment.getTrackingHistory().size()-1);
                location = lastEvent.getLocation();
            }
            tableModel.addRow(new Object[]{shipment.getId(),shipment.getStatus(),location,shipment.getTrackingHistory().size()});
        }
        // nrg3 el selected shipment b3d refresh
        if(selectedId != null) {
            selectShipmentById(selectedId);
        } else if(tableModel.getRowCount() > 0) {
            shipmentTable.setRowSelectionInterval(0,0);
        }
        refreshSelectedHistory();
        statusLabel.setText("Total Shipments: " + repository.findAll().size());
    }
    // nrg3 el selected shipment b3d refresh
    private void selectShipmentById(String shipmentId) {
        for(int i=0;i<tableModel.getRowCount();i++) {
            String currentId = (String)tableModel.getValueAt(i,0);
            if(currentId.equals(shipmentId)) {
                int viewRow = shipmentTable.convertRowIndexToView(i);
                if(viewRow >= 0) {
                    shipmentTable.setRowSelectionInterval(viewRow,viewRow);
                }
                return;
            }
        }
    }
    // ngeb el shipment ID el selected
    private String getSelectedShipmentId() {
        int selectedRow = shipmentTable.getSelectedRow();
        if(selectedRow < 0) {
            return null;
        }
        int modelRow = shipmentTable.convertRowIndexToModel(selectedRow);
        return (String)tableModel.getValueAt(modelRow,0);
    }
    // ngeb el shipment el selected
    private Shipment getSelectedShipment() {
        String shipmentId = getSelectedShipmentId();
        if(shipmentId == null) {
            JOptionPane.showMessageDialog(this,"Please select a shipment first.");
            return null;
        }
        return repository.findById(shipmentId).orElse(null);
    }
    // nst5dem nafs el TrackingSubject elly DispatchPanel byst5dmo
    private TrackingSubject getOrCreateSubject(Shipment shipment) {
        String shipmentId = shipment.getId();
        TrackingSubject subject = dispatchPanel.getOrCreateTrackingSubject(shipment);
        // n3ml attach lel GUI observer mara wa7da bas
        if(guiObserversAttached.add(shipmentId)) {
            // n3rd el events el adema mn el tracking history
            for(TrackingEvent event : shipment.getTrackingHistory()) {
                appendNotification(shipment,event);
            }
            // nst2bl ay events gedeeda mn el Observer
            subject.attach(event -> appendNotification(shipment,event));
        }
        return subject;
    }
    // n3rd customer w merchant notifications
    private void appendNotification(Shipment shipment,TrackingEvent event) {
        String customerMessage = "[CUSTOMER NOTIFICATION] Recipient of " + shipment.getId() + ", status: " + event.getStatus() + ", location: " + event.getLocation() + ". " + event.getMessage();
        String merchantMessage = "[MERCHANT NOTIFICATION] Merchant " + shipment.getMerchantId() + ", status: " + event.getStatus() + ", location: " + event.getLocation();
        notificationArea.append(customerMessage + "\n");
        notificationArea.append(merchantMessage + "\n\n");
    }
    // 1- Import Carrier A update
    private void importCarrierAUpdate() {
        applyCarrierUpdate(new TrackingFeedAdapter(new CarrierAFeed()),ShipmentStatus.PICKED_UP,ShipmentStatus.IN_TRANSIT,"Carrier A");
    }
    // 2- Import Carrier B update
    private void importCarrierBUpdate() {
        applyCarrierUpdate(new TrackingFeedAdapter(new CarrierBFeed()),ShipmentStatus.IN_TRANSIT,ShipmentStatus.OUT_FOR_DELIVERY,"Carrier B");
    }
    // 3- Import Carrier C update
    private void importCarrierCUpdate() {
        applyCarrierUpdate(new TrackingFeedAdapter(new CarrierCFeed()),ShipmentStatus.OUT_FOR_DELIVERY,ShipmentStatus.EXCEPTION,"Carrier C (EcoCourier)");
    }
    // 4- Import Tracking File
    private void importTrackingFileUpdate() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Tracking File");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Tracking Files (*.txt, *.csv)","txt","csv"));
        int result = fileChooser.showOpenDialog(this);
        if(result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File selectedFile = fileChooser.getSelectedFile();
        try {
            TrackingFileFeed feed = new TrackingFileFeed(selectedFile.toPath());
            TrackingEvent event = feed.getTrackingEvent();
            ShipmentStatus requiredStatus;
            switch(event.getStatus()) {
                case IN_TRANSIT:
                    requiredStatus = ShipmentStatus.PICKED_UP;
                    break;
                case OUT_FOR_DELIVERY:
                    requiredStatus = ShipmentStatus.IN_TRANSIT;
                    break;
                case EXCEPTION:
                case DELIVERED:
                    requiredStatus = ShipmentStatus.OUT_FOR_DELIVERY;
                    break;
                default:
                    throw new IllegalArgumentException("This tracking status is not supported for file import: " + event.getStatus());
            }
            applyCarrierUpdate(feed,requiredStatus,event.getStatus(),"Tracking File (" + selectedFile.getName() + ")");
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,ex.getMessage(),"File Import Error",JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Tracking file import failed.");
        }
    }
    // n3ml adapt lel feed, validate el state, w nnotify el observers
    private void applyCarrierUpdate(CarrierTrackingFeed feed,ShipmentStatus requiredStatus,ShipmentStatus expectedNewStatus,String carrierName) {
        Shipment shipment = getSelectedShipment();
        if(shipment == null) {
            return;
        }
        try {
            // nst5dem nafs el context elly DispatchPanel byst5demha
            ShipmentContext context = dispatchPanel.getShipmentContext(shipment);
            if(context.getCurrentStatus() != requiredStatus) {
                throw new IllegalStateException(carrierName + " update requires shipment status " + requiredStatus + ", but current status is " + context.getCurrentStatus());
            }
            // Adapter by7awel carrier data le TrackingEvent
            TrackingEvent event = feed.getTrackingEvent();
            if(event.getStatus() != expectedNewStatus) {
                throw new IllegalStateException("Unexpected tracking status from " + carrierName + ": " + event.getStatus());
            }
            // Observer bypublish el update b3d ma el State yvalidate el transition
            TrackingSubject subject = getOrCreateSubject(shipment);
            subject.publishValidatedUpdate(event,context);
            statusLabel.setText(carrierName + " tracking update applied successfully.");
            // n3ml refresh lel panels b3d taghyeer el status
            refreshShipments();
            dispatchPanel.refreshShipments();
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Tracking Update Error",JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Tracking update failed.");
        }
    }
    // n7awel el shipment le DELIVERED
    private void deliverSelectedShipment() {
        Shipment shipment = getSelectedShipment();
        if(shipment == null) {
            return;
        }
        try {
            // nst5dem nafs el context elly DispatchPanel byst5demha
            ShipmentContext context = dispatchPanel.getShipmentContext(shipment);
            // nt2aked en el shipment 5arga lel delivery
            if(context.getCurrentStatus() != ShipmentStatus.OUT_FOR_DELIVERY) {
                throw new IllegalStateException("Shipment must be OUT_FOR_DELIVERY before it can be delivered. " + "Current status: " + context.getCurrentStatus());
            }
            // nجهز TrackingEvent bta3 el delivery
            TrackingEvent event = new TrackingEvent(LocalDateTime.now(),ShipmentStatus.DELIVERED,"Recipient Address","Shipment delivered successfully.",false);
            // n3ml publish lel event, wel State by2aked el transition abl notifications
            TrackingSubject subject = getOrCreateSubject(shipment);
            subject.publishValidatedUpdate(event,context);
            statusLabel.setText("Shipment delivered successfully.");
            // n3ml refresh lel tracking wel dispatch
            refreshShipments();
            dispatchPanel.refreshShipments();
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Delivery Error",JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Delivery failed.");
        }
    }
    // n3rd tracking history bta3 el shipment el selected
    private void refreshSelectedHistory() {
        String shipmentId = getSelectedShipmentId();
        if(shipmentId == null) {
            historyArea.setText("Select a shipment to view its tracking history.");
            return;
        }
        Shipment shipment = repository.findById(shipmentId).orElse(null);
        if(shipment == null) {
            historyArea.setText("Shipment not found.");
            return;
        }
        StringBuilder history = new StringBuilder();
        history.append("Shipment: ").append(shipment.getId()).append("\nCurrent Status: ").append(shipment.getStatus()).append("\n\n");
        for(TrackingEvent event : shipment.getTrackingHistory()) {
            history.append("Time: ").append(event.getTimestamp().format(TIME_FORMAT))
                    .append("\nStatus: ").append(event.getStatus())
                    .append("\nLocation: ").append(event.getLocation())
                    .append("\nMessage: ").append(event.getMessage())
                    .append("\nException: ").append(event.isException())
                    .append("\n").append("--------------------------------\n");
        }
        historyArea.setText(history.toString());
        historyArea.setCaretPosition(0);
    }
}
