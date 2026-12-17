package member2.dispatch;
import shared.Shipment;
public class CapacityValidationHandler extends DispatchValidationHandler {
    private final double vanCapacityKg;
    public CapacityValidationHandler(double vanCapacityKg) {
        if (vanCapacityKg <= 0) {
            throw new IllegalArgumentException("Van capacity must be greater than zero.");
        }
        this.vanCapacityKg = vanCapacityKg;//max Capacity ye'dr ywslha
    }
    @Override
    protected boolean canHandle(PickupRecord pickup) {
        if (pickup == null || pickup.getShipment() == null) {
            System.out.println("Capacity validation failed: Invalid pickup.");
            return false;
        }
        Shipment shipment = pickup.getShipment();
        double shipmentWeight = shipment.getTotalWeightKg();
        if (shipmentWeight <= 0) {
            System.out.println("Capacity validation failed: Invalid shipment weight.");
            return false;
        }
        if (shipmentWeight > vanCapacityKg) {
            System.out.println("Capacity validation failed: Shipment exceeds van capacity.");
            return false;
        }
        System.out.println("Capacity validation passed.");
        return true;
    }
}
