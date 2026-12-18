package ui;

import reports.ReportService;
import repository.IShipmentRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReportsPanel extends JPanel {
    private final ReportService reportService;

    private final JLabel totalLabel = new JLabel("Total Shipments: 0");
    private final JLabel deliveredLabel = new JLabel("Delivered: 0");
    private final JLabel deliveryRateLabel = new JLabel("Delivery Rate: 0.0%");
    private final JLabel onTimeLabel = new JLabel("On-Time Delivery: N/A");
    private final JLabel costLabel = new JLabel("Total Shipping Cost: $0.00");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{
                    "Carrier",
                    "Total",
                    "Delivered",
                    "In Transit",
                    "Pending",
                    "Exceptions",
                    "Returned",
                    "Delivery Rate",
                    "On-Time Rate",
                    "Total Cost ($)"
            }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable carrierTable = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel("Ready.");

    public ReportsPanel(IShipmentRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository is required.");
        }

        reportService = new ReportService(repository);
        initializeUI();
        refreshReport();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Shipping Performance Reports");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));

        JButton refreshButton = new JButton("Refresh Reports");
        refreshButton.addActionListener(e -> refreshReport());

        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.add(title, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        JPanel summaryPanel = new JPanel(new GridLayout(0, 2, 12, 12));
        summaryPanel.setBorder(
                BorderFactory.createTitledBorder("Overall Performance"));

        summaryPanel.add(totalLabel);
        summaryPanel.add(deliveredLabel);
        summaryPanel.add(deliveryRateLabel);
        summaryPanel.add(onTimeLabel);
        summaryPanel.add(costLabel);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(summaryPanel, BorderLayout.CENTER);

        carrierTable.setRowHeight(28);
        carrierTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        carrierTable.setFillsViewportHeight(true);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(
                BorderFactory.createTitledBorder("Carrier Comparison"));

        tablePanel.add(new JScrollPane(carrierTable), BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    public void refreshReport() {
        ReportService.ReportData data = reportService.generateReport();

        totalLabel.setText("Total Shipments: " + data.getTotalShipments());
        deliveredLabel.setText("Delivered: " + data.getDelivered());

        deliveryRateLabel.setText(
                String.format("Delivery Rate: %.1f%%", data.getDeliveryRate()));

        if (data.getOnTimeEligible() == 0) {
            onTimeLabel.setText(
                    "On-Time Delivery: N/A (no eligible delivered shipments)");
        } else {
            onTimeLabel.setText(String.format(
                    "On-Time Delivery: %.1f%% (%d/%d)",
                    data.getOnTimePercentage(),
                    data.getOnTime(),
                    data.getOnTimeEligible()));
        }

        costLabel.setText(
                String.format("Total Shipping Cost: $%.2f", data.getTotalCost()));

        tableModel.setRowCount(0);

        for (ReportService.CarrierReport carrier : data.getCarrierReports()) {
            String onTimeRate = carrier.getOnTimeEligible() == 0
                    ? "N/A"
                    : String.format("%.1f%%", carrier.getOnTimeRate());

            tableModel.addRow(new Object[]{
                    carrier.getCarrierName(),
                    carrier.getTotalShipments(),
                    carrier.getDelivered(),
                    carrier.getInTransit(),
                    carrier.getPending(),
                    carrier.getExceptions(),
                    carrier.getReturned(),
                    String.format("%.1f%%", carrier.getDeliveryRate()),
                    onTimeRate,
                    String.format("%.2f", carrier.getTotalCost())
            });
        }

        statusLabel.setText(
                "Report updated. On-Time is calculated only for delivered shipments with valid timestamps and service estimates.");
    }
}