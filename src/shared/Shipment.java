package shared;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Shipment {
    private final String id;
    private final String merchantId;
    private Address sender;
    private Address recipient;
    private CarrierId carrierId;
    private String serviceTier;
    private double totalWeightKg;
    private double totalCost;
    private String labelText;
    private ShipmentStatus status;
    private final LocalDateTime createdAt;
    private final List<TrackingEvent> trackingHistory = new ArrayList<TrackingEvent>();

    public Shipment(String id, String merchantId) {
        this.id = id;
        this.merchantId = merchantId;
        this.status = ShipmentStatus.CREATED;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getMerchantId() { return merchantId; }
    public Address getSender() { return sender; }
    public void setSender(Address sender) { this.sender = sender; }
    public Address getRecipient() { return recipient; }
    public void setRecipient(Address recipient) { this.recipient = recipient; }
    public CarrierId getCarrierId() { return carrierId; }
    public void setCarrierId(CarrierId carrierId) { this.carrierId = carrierId; }
    public String getServiceTier() { return serviceTier; }
    public void setServiceTier(String serviceTier) { this.serviceTier = serviceTier; }
    public double getTotalWeightKg() { return totalWeightKg; }
    public void setTotalWeightKg(double totalWeightKg) { this.totalWeightKg = totalWeightKg; }
    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }
    public String getLabelText() { return labelText; }
    public void setLabelText(String labelText) { this.labelText = labelText; }
    public ShipmentStatus getStatus() { return status; }
    public void setStatus(ShipmentStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<TrackingEvent> getTrackingHistory() { return trackingHistory; }

    public void addTrackingEvent(TrackingEvent event) {
        this.trackingHistory.add(event);
        this.status = event.getStatus();
    }
}