package member2.dispatch;
import shared.Shipment;
import shared.ShipmentStatus;
public class ShipmentStatusValidationHandler extends DispatchValidationHandler {
    @Override
    protected boolean canHandle(PickupRecord pickup) {

        if (pickup == null || pickup.getShipment() == null) {
            System.out.println("Status validation failed: Invalid pickup.");
            return false;
        }
        Shipment shipment = pickup.getShipment();
        ShipmentStatus status = shipment.getStatus();
        if (status == ShipmentStatus.DELIVERED || status == ShipmentStatus.RETURNED) {
            System.out.println("Status validation failed: Shipment cannot be scheduled for pickup.");
            return false;
        }
        System.out.println("Shipment status validation passed.");
        return true;
    }
}
