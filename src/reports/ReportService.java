package reports;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import model.*;
import repository.*;
import proxy.IPermissionChecker;
import java.time.LocalDateTime;
import java.util.*;

public class ReportService {
    private final IShipmentRepository repository;

    public ReportService(IShipmentRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository is required.");
        }
        this.repository = repository;
    }

    public ReportData generateReport() {
        List<Shipment> shipments = repository.findAll();

        Map<CarrierId, CarrierReport> reports = new LinkedHashMap<>();
        Map<CarrierId, CarrierFactory> factories = createFactories();

        for (CarrierId id : CarrierId.values()) {
            CarrierFactory factory = factories.get(id);
            reports.put(id, new CarrierReport(id, factory.getDisplayName()));
        }

        int delivered = 0;
        int onTime = 0;
        int eligible = 0;
        double totalCost = 0.0;

        for (Shipment shipment : shipments) {
            totalCost += shipment.getTotalCost();

            CarrierReport carrierReport = reports.get(shipment.getCarrierId());

            if (carrierReport == null) {
                continue;
            }

            carrierReport.totalShipments++;

            if (shipment.getStatus() == ShipmentStatus.DELIVERED) {
                delivered++;
                carrierReport.delivered++;

                LocalDateTime actualDelivery = getDeliveryTime(shipment);
                LocalDateTime expectedDelivery = getExpectedDelivery(shipment, factories);

                if (actualDelivery != null && expectedDelivery != null) {
                    eligible++;
                    carrierReport.onTimeEligible++;

                    if (!actualDelivery.isAfter(expectedDelivery)) {
                        onTime++;
                        carrierReport.onTime++;
                    }
                }
            }

            if (shipment.getStatus() == ShipmentStatus.EXCEPTION) {
                carrierReport.exceptions++;
            }

            if (shipment.getStatus() == ShipmentStatus.RETURNED) {
                carrierReport.returned++;
            }

            if (shipment.getStatus() == ShipmentStatus.PICKED_UP
                    || shipment.getStatus() == ShipmentStatus.IN_TRANSIT
                    || shipment.getStatus() == ShipmentStatus.OUT_FOR_DELIVERY) {
                carrierReport.inTransit++;
            }

            if (shipment.getStatus() == ShipmentStatus.RESERVED
                    || shipment.getStatus() == ShipmentStatus.CREATED) {
                carrierReport.pending++;
            }

            carrierReport.totalCost += shipment.getTotalCost();
        }

        return new ReportData(
                shipments.size(),
                delivered,
                onTime,
                eligible,
                totalCost,
                new ArrayList<>(reports.values())
        );
    }

    private LocalDateTime getDeliveryTime(Shipment shipment) {
        return shipment.getTrackingHistory().stream()
                .filter(event -> event.getStatus() == ShipmentStatus.DELIVERED)
                .map(TrackingEvent::getTimestamp)
                .min(LocalDateTime::compareTo)
                .orElse(null);
    }

    private LocalDateTime getExpectedDelivery(
            Shipment shipment,
            Map<CarrierId, CarrierFactory> factories) {

        if (shipment.getCarrierId() == null
                || shipment.getServiceTier() == null
                || shipment.getServiceTier().trim().isEmpty()) {
            return null;
        }

        CarrierFactory factory = factories.get(shipment.getCarrierId());

        if (factory == null) {
            return null;
        }

        ServiceRules rules = factory.createServiceRules();

        if (!rules.supportsTier(shipment.getServiceTier())) {
            return null;
        }

        int days = rules.getEstimatedDays(shipment.getServiceTier());

        if (days <= 0) {
            return null;
        }

        LocalDateTime start = shipment.getTrackingHistory().stream()
                .filter(event -> event.getStatus() == ShipmentStatus.RESERVED)
                .map(TrackingEvent::getTimestamp)
                .min(LocalDateTime::compareTo)
                .orElse(shipment.getCreatedAt());

        return start.plusDays(days);
    }

    private Map<CarrierId, CarrierFactory> createFactories() {
        Map<CarrierId, CarrierFactory> factories = new EnumMap<>(CarrierId.class);

        CarrierFactory swiftPost = new SwiftPostFactory();
        CarrierFactory aeroFreight = new AeroFreightFactory();
        CarrierFactory ecoCourier = new EcoCourierFactory();

        factories.put(swiftPost.getCarrierId(), swiftPost);
        factories.put(aeroFreight.getCarrierId(), aeroFreight);
        factories.put(ecoCourier.getCarrierId(), ecoCourier);

        return factories;
    }

    public static class ReportData {
        private final int totalShipments;
        private final int delivered;
        private final int onTime;
        private final int onTimeEligible;
        private final double totalCost;
        private final List<CarrierReport> carrierReports;

        public ReportData(int totalShipments, int delivered, int onTime,
                          int onTimeEligible, double totalCost,
                          List<CarrierReport> carrierReports) {
            this.totalShipments = totalShipments;
            this.delivered = delivered;
            this.onTime = onTime;
            this.onTimeEligible = onTimeEligible;
            this.totalCost = totalCost;
            this.carrierReports = carrierReports;
        }

        public int getTotalShipments() { return totalShipments; }
        public int getDelivered() { return delivered; }
        public int getOnTime() { return onTime; }
        public int getOnTimeEligible() { return onTimeEligible; }
        public double getTotalCost() { return totalCost; }
        public List<CarrierReport> getCarrierReports() { return carrierReports; }

        public double getDeliveryRate() {
            return totalShipments == 0 ? 0.0 : delivered * 100.0 / totalShipments;
        }

        public double getOnTimePercentage() {
            return onTimeEligible == 0 ? 0.0 : onTime * 100.0 / onTimeEligible;
        }
    }

    public static class CarrierReport {
        private final CarrierId carrierId;
        private final String carrierName;
        private int totalShipments;
        private int delivered;
        private int inTransit;
        private int pending;
        private int exceptions;
        private int returned;
        private int onTime;
        private int onTimeEligible;
        private double totalCost;

        public CarrierReport(CarrierId carrierId, String carrierName) {
            this.carrierId = carrierId;
            this.carrierName = carrierName;
        }

        public CarrierId getCarrierId() { return carrierId; }
        public String getCarrierName() { return carrierName; }
        public int getTotalShipments() { return totalShipments; }
        public int getDelivered() { return delivered; }
        public int getInTransit() { return inTransit; }
        public int getPending() { return pending; }
        public int getExceptions() { return exceptions; }
        public int getReturned() { return returned; }
        public int getOnTime() { return onTime; }
        public int getOnTimeEligible() { return onTimeEligible; }
        public double getTotalCost() { return totalCost; }

        public double getDeliveryRate() {
            return totalShipments == 0 ? 0.0 : delivered * 100.0 / totalShipments;
        }

        public double getOnTimeRate() {
            return onTimeEligible == 0 ? 0.0 : onTime * 100.0 / onTimeEligible;
        }
    }
}