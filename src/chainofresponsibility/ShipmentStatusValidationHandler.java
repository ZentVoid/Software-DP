package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
import model.Shipment;
import model.ShipmentStatus;

public class ShipmentStatusValidationHandler extends DispatchValidationHandler {
    @Override
    protected boolean canHandle(PickupRecord pickup) {
        if (pickup == null || pickup.getShipment() == null) {
            return fail("Status validation failed: Invalid pickup.");
        }
        Shipment shipment = pickup.getShipment();
        ShipmentStatus status = shipment.getStatus();
        if (status == ShipmentStatus.PICKED_UP
                || status == ShipmentStatus.IN_TRANSIT
                || status == ShipmentStatus.OUT_FOR_DELIVERY
                || status == ShipmentStatus.DELIVERED
                || status == ShipmentStatus.RETURNED) {
            return fail("Status validation failed: Shipment in status " + status + " cannot be scheduled for pickup.");
        }
        System.out.println("Shipment status validation passed.");
        return true;
    }
}