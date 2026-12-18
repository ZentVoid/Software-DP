package command;

import command.*;
import chainofresponsibility.*;
import model.Shipment;
import java.time.LocalDateTime;
public class PickupRecord {
    public enum PickupStatus {
        SCHEDULED,
        CONFIRMED,
        CANCELLED
    }
    private final Shipment shipment;
    private LocalDateTime scheduledTime;
    private PickupStatus status;
    public PickupRecord(Shipment shipment) {
        if (shipment == null) {
            throw new IllegalArgumentException("Shipment cannot be null.");
        }
        this.shipment = shipment;
        this.status = null;
    }
    public Shipment getShipment() {
        return shipment;
    }
    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }
    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }
    public PickupStatus getStatus() {
        return status;
    }
    public void setStatus(PickupStatus status) {
        this.status = status;
    }
    @Override
    public String toString() {
        return "Pickup for Shipment: " + shipment.getId() + " | Time: " + scheduledTime + " | Status: " + status;
    }
}
